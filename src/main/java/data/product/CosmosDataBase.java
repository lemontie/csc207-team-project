package data.product;

import data.product.filter.ProductFilter;
import data.product.ranking.ProductRanking;
import data.user.ProductLookup;
import com.azure.cosmos.CosmosClientBuilder;
import com.azure.cosmos.CosmosContainer;
import com.azure.cosmos.models.CosmosQueryRequestOptions;
import com.azure.cosmos.models.FeedResponse;
import com.azure.cosmos.models.SqlQuerySpec;
import com.fasterxml.jackson.databind.JsonNode;
import entity.Product;
import uses.browse.BrowseFilters;
import uses.browse.BrowseDataAccessInterface;
import uses.browse.ProductBlock;
import uses.saveOutfitSelection.SaveOutfitSelectionDataAccessInterface;
import uses.viewProduct.ViewProductDataAccessInterface;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

/**
 * Reads products from an Azure Cosmos DB (NoSQL) container, one page at a time.
 * Raw documents are converted to {@link Product}s by {@link ProductJsonMapper}, and the user's
 * filters are turned into query conditions by the {@link ProductFilter} strategies it is given.
 * Results are ordered by the first {@link ProductRanking} strategy that applies, if any.
 * It also looks up products by ID, to load the products in users' outfits and to open a
 * product's page.
 */
public class CosmosDataBase implements BrowseDataAccessInterface, ProductLookup,
        SaveOutfitSelectionDataAccessInterface,
        ViewProductDataAccessInterface {
    private static final int DEFAULT_PAGE_SIZE = 20;
    /** The most IDs sent in one {@code IN (...)} lookup, to keep each query small. */
    static final int MAX_IDS_PER_QUERY = 100;
    /**
     * The document fields {@link ProductJsonMapper} maps for browsing. The {@code embedding} and
     * {@code oklab} vectors are left out on purpose, and {@code Product} has no fields for them:
     * they are only compared inside Cosmos, and returning them with 200 vector-search results
     * makes the response too large to arrive before the request times out.
     */
    static final List<String> PRODUCT_FIELDS = List.of("id", "title", "description", "brands",
            "images", "category", "gender", "age", "materials", "key_features", "colors",
            "offers", "variants", "structured_attributes", "ratings");

    private final CosmosContainer container;
    private final ProductJsonMapper productMapper;
    private final List<ProductFilter> productFilters;
    private final List<ProductRanking> rankings;

    private PageCursor<FeedResponse<JsonNode>, JsonNode> cursor;
    private int activePageSize;

    /**
     * Connects to the given Cosmos DB container. Don't hardcode the key; read it from an
     * environment variable or an untracked config file.
     * @param endpoint the account endpoint, e.g. {@code https://<account>.documents.azure.com:443/}
     * @param key the account key
     * @param databaseName the database name
     * @param containerName the container holding the products
     * @param productFilters the filters to apply to every query, in order
     * @param rankings the ways to order results, highest priority first
     */
    public CosmosDataBase(String endpoint, String key, String databaseName, String containerName,
                          List<ProductFilter> productFilters, List<ProductRanking> rankings) {
        this(endpoint, key, databaseName, containerName, DEFAULT_PAGE_SIZE, productFilters,
                rankings);
    }

    /**
     * Connects to the given Cosmos DB container with a configurable preferred page size.
     * @param endpoint the account endpoint, e.g. {@code https://<account>.documents.azure.com:443/}
     * @param key the account key
     * @param databaseName the database name
     * @param containerName the container holding the products
     * @param pageSize the preferred number of products per page; must be positive
     * @param productFilters the filters to apply to every query, in order
     * @param rankings the ways to order results, highest priority first
     */
    public CosmosDataBase(String endpoint, String key, String databaseName, String containerName,
                          int pageSize, List<ProductFilter> productFilters,
                          List<ProductRanking> rankings) {
        this(new CosmosClientBuilder().endpoint(endpoint).key(key).buildClient()
                        .getDatabase(databaseName).getContainer(containerName),
                pageSize, productFilters, rankings);
    }

    /**
     * Uses an existing container.
     * @param container the container holding the products
     * @param pageSize the preferred number of products per page; must be positive
     * @param productFilters the filters to apply to every query, in order
     * @param rankings the ways to order results, highest priority first
     */
    public CosmosDataBase(CosmosContainer container, int pageSize,
                          List<ProductFilter> productFilters, List<ProductRanking> rankings) {
        if (pageSize <= 0) {
            throw new IllegalArgumentException("Page size must be positive");
        }
        this.container = container;
        this.productMapper = new ProductJsonMapper();
        this.productFilters = Collections.unmodifiableList(new ArrayList<>(productFilters));
        this.rankings = Collections.unmodifiableList(new ArrayList<>(rankings));
        this.activePageSize = pageSize;
    }

    @Override
    public synchronized ProductBlock loadFirstBlock(int blockSize, BrowseFilters filters) {
        if (blockSize <= 0) {
            throw new IllegalArgumentException("Block size must be positive");
        }
        activePageSize = blockSize;
        SqlQuerySpec query = buildQuery(filters, productFilters, rankings);
        Iterator<FeedResponse<JsonNode>> pages = container
                .queryItems(query, new CosmosQueryRequestOptions(), JsonNode.class)
                .iterableByPage(activePageSize)
                .iterator();
        cursor = new PageCursor<>(pages, FeedResponse::getResults);
        return nextBlock();
    }

    @Override
    public synchronized ProductBlock loadNextBlock() {
        if (cursor == null) {
            throw new IllegalStateException("Call loadFirstBlock(...) first");
        }
        return nextBlock();
    }

    static SqlQuerySpec buildQuery(BrowseFilters filters, List<ProductFilter> productFilters,
                                   List<ProductRanking> rankings) {
        ProductQueryBuilder builder = new ProductQueryBuilder().first().select(PRODUCT_FIELDS);
        for (ProductRanking ranking : rankings) {
            if (ranking.appliesTo(filters)) {
                ranking.apply(filters, builder);
                break;
            }
        }
        for (ProductFilter productFilter : productFilters) {
            productFilter.apply(filters, builder);
        }
        return builder.build();
    }

    @Override
    public List<Product> findProductsByIds(Collection<String> productIds) {
        List<String> ids = new ArrayList<>(productIds);
        List<Product> products = new ArrayList<>();
        for (int start = 0; start < ids.size(); start += MAX_IDS_PER_QUERY) {
            List<String> chunk = ids.subList(start, Math.min(ids.size(), start + MAX_IDS_PER_QUERY));
            for (JsonNode json : container.queryItems(
                    buildIdsQuery(chunk), new CosmosQueryRequestOptions(), JsonNode.class)) {
                Product product = productMapper.apply(json);
                if (product != null) {
                    products.add(product);
                }
            }
        }
        return products;
    }

    @Override
    public Optional<Product> findProductById(String productId) {
        if (productId == null) {
            return Optional.empty();
        }
        List<Product> found = findProductsByIds(List.of(productId));
        return found.isEmpty() ? Optional.empty() : Optional.of(found.get(0));
    }

    static SqlQuerySpec buildIdsQuery(Collection<String> productIds) {
        return new ProductQueryBuilder().first().select(PRODUCT_FIELDS)
                .whereIn("id", productIds).build();
    }

    private ProductBlock nextBlock() {
        List<Product> products = new ArrayList<>();
        for (JsonNode json : cursor.nextPage()) {
            Product product = productMapper.apply(json);
            if (product != null) {
                products.add(product);
            }
        }
        return new ProductBlock(products, cursor.hasMore());
    }
}
