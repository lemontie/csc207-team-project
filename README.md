# OnlyFashion

**Team:** TUT0401-Group37-BA3175 · **Project:** OnlyFashion

A Java Swing desktop app for discovering clothing. Users browse a large catalog of fashion
items from many brands, search by description or by colour, filter by gender and price, open
a product's details, and save items into named collections that are kept in their account
between sessions.

![OnlyFashion Logo](images/Logo.png)
---

# Team Members

- Luke Le
- Daniel Yang
- Tristan Cao
- Jessy Mclellan-Wang

---

# Project Domain

**Domain:** Fashion / e-commerce (product discovery)

**Specification.** Online clothing is spread over many stores, and keyword search does a poor
job of finding "something like this". Our app puts a single catalog of **products** from many
brands in one place. A **user** scrolls through product cards, and narrows them down by
describing what they want in their own words, by picking **colours**, and by filtering on
gender and a **price** range. The closest matches are shown first. Clicking a card opens the
product's page with its images, brand, prices, materials, key features and a link to the
store that sells it.

A user **signs up** with a username and password and **logs in** to their **account**. Every
account has a "Saved" **collection** (outfit), and the user can create more named
collections such as "Summer" or "Work". From a product's page, the user ticks the collections
the product belongs in. On the My Outfits page they can see, open and remove collections. The
user **saves** their account, and saving also happens when they **log out**, so their
collections are there the next time they log in, on any machine.

The nouns in this specification give the entities `User` (account, collections) and
`Product` (with brand, image, colour, offer and price). The verbs give the use cases below.

---

# User Stories

Each story is built as its own use case (or group of use cases), led by one team member. The
lead of a story leads every use case in it: they wrote most of its interactor, boundaries,
controller, presenter and the UI that triggers it and shows the result.

| # | User story | Use cases | Lead |
|---|---|---|---|
| 1 | As a shopper, I want to scroll through clothing and narrow it down by what I describe, the colours I like, gender and my budget, so I find items I want quickly. | Browse and search items (`uses.browse`)| Tristan Cao |
| 2 | As a user, I want to sign up and log in so that my saved items follow me to any device. | Sign up (`uses.signup`), Log in (`uses.login`), Log out (`uses.logout`) | Daniel Yang/Tristan Cao |
| 3 | As a fashionista, I want to group items into collections (e.g. "Summer", "Work") so I can plan outfits. | Add / remove collection, view collections, view a collection's items, choose a product's collections (`uses.addOutfit`, `uses.removeOutfit`, `uses.getOutfits`, `uses.getOutfitProducts`, `uses.getOutfitSelection`, `uses.saveOutfitSelection`) | Luke Le |
| 4 | As a shopper, I want to open an item to see its photos, price, brand and details, and save it from there. | View product (`uses.viewProduct`), Save account (`uses.saveUser`) | Jessy Mclellan-Wang |

---

# MVP

The minimum viable product is the smallest version that shows the main idea end to end: find
clothing, open it, and keep it in your account. Each team member leads at least one MVP use
case. The other use cases were added after the MVP worked.

| Use case | Lead | MVP? | Status |
|---|---|---|---|
| Browse and search items (text, colour, gender, price) | Tristan Cao | ✅ MVP | Implemented |
| Sign up | Daniel Yang | ✅ MVP | Implemented |
| Log in | Daniel Yang | ✅ MVP | Implemented |
| View product | Jessy Mclellan-Wang | ✅ MVP | Implemented |
| Save account | Jessy Mclellan-Wang | ✅ MVP | Implemented |
| View collections | Luke Le | ✅ MVP | Implemented |
| Add collection | Luke Le | ✅ MVP | Implemented |
| Choose a product's collections | Luke Le | ✅ MVP | Implemented |
| View a collection's products | Luke Le | Post-MVP | Implemented |
| Remove collection | Luke Le | Post-MVP | Implemented |
| Log out | Tristan Cao | Post-MVP | Implemented |

---

# Features

- **Browse:** a scrolling grid of product cards that loads more items as you reach the bottom.
- **Search by description:** type what you want ("black leather boots"); results are ranked by
  meaning, not just matching words, using text embeddings.
- **Search by colour:** pick colours and get the items whose colours are closest.
- **Filters:** gender and a price range, combinable with search.
- **Product page:** photos, price (and sale price), brand, materials, key features and a link
  to the store.
- **Collections:** a "Saved" collection plus any number of named ones. A bookmark on the
  product page lets you tick the collections an item belongs in.
- **Accounts:** sign up, log in, save and log out. Collections are stored in the database and
  are there again the next time you log in, from any machine.

<img src="images/browse.png" alt="Browse" width="500">
<p align="center">
  <img src="images/search.png" alt="Search" width="33%">
  <img src="images/colourSearch.png" alt="Colour Search" width="33%">
  <img src="images/product.png" alt="Product" width="33%">
</p>

## Product Demo

https://drive.google.com/file/d/1T9WVITrWMa2fRZLYdoKLc-cD_93s5i_C/view?usp=sharing

---

# Entities

The entities live in the `entity` package. 
### `User`
A user's account and their collections (called *outfits* in the code).

- **Instance variables:** `username: String`, `password: String`,
  `outfitList: Map<String, LinkedHashMap<String, Product>>` (collection name → products by ID)
- **Constant:** `SAVED = "Saved"`, the collection every user has
- **Methods:**
  - Collections: `getOutfitNames()`, `addOutfit(name)`, `removeOutfit(name)`
  - Products in a collection: `addProductToOutfit(name, product)`,
    `removeProductFromOutfit(name, productId)`, `outfitContainsProduct(name, productId)`,
    `getOutfitProducts(name)`, `getOutfitItemIds(name)`
  - "Saved" shortcuts: `saveProduct(product)`, `unsaveProduct(productId)`,
    `productIsSaved(productId)`, `getSavedProducts()`, `getSavedItemIDs()`
  - `getUsername()`, `getPassword()`
- **Rules:** "Saved" always exists and cannot be removed. Collection names cannot be blank or
  duplicated. A product belongs to a collection by its ID. Getters return copies, so callers
  cannot change a user from outside.

### `UserFactory` (Factory)
- `register(username, password)`: a new user with an empty "Saved" collection
- `reconstitute(username, password, outfits)`: rebuilds a stored user loaded from the database

### `Product`
A clothing item in the catalog. It is built with a Lombok builder, and every field has a getter.

- **Instance variables:** `id`, `title`, `description: String`; `brands: List<Brand>`;
  `images: List<Image>`; `category: Category`; `gender`, `age: String`;
  `materials`, `keyFeatures: List<String>`; `colors: List<Color>`; `offers: List<Offer>`;
  `structuredAttributes: Map<String, List<String>>`; `variants`, `ratings: Object`
- **Not loaded:** each product's text embedding and Oklab colour histogram are stored in
  Cosmos DB, which uses them to rank search results. They are never sent to the app, so
  `Product` has no fields for them.
- **Nested types:**
  - `Brand(id, name)`
  - `Image(url, cleanedUrl, isMainImage, shotType, altText)`
  - `Category(slug, title, path, hasChildren)`, with `CategoryPathItem(slug, title)`
  - `Color(hex, percentage)`
  - `Offer(url, domain, price, availability, condition, maxCommissionRate, dimensions)`
  - `Price(price, compareAtPrice, currency)`
- **Methods:** `Product.builder()` and getters/setters for every field (Lombok `@Data`,
  `@Builder`)

---

# APIs

| API | Documentation | What it is used for | Where | Status |
|---|---|---|---|---|
| **Azure Cosmos DB (NoSQL)** | [Java SDK v4](https://learn.microsoft.com/en-us/azure/cosmos-db/nosql/sdk-java-v4), [vector search](https://learn.microsoft.com/en-us/azure/cosmos-db/nosql/vector-search) | Stores the product catalog and user accounts with their collections. Product queries are parameterised and use Cosmos vector search for similarity ranking. | `data.product.CosmosDataBase`, `data.user.CosmosUserDataBase` | ✅ Called successfully (browse, search, view product, sign up, log in, save) |
| **Azure AI Foundry embeddings** | [Embeddings how-to](https://learn.microsoft.com/en-us/azure/ai-foundry/openai/how-to/embeddings) | Turns the user's search text into a vector, which is compared with each product's stored embedding. | `data.embedding.TextEmbeder` | ✅ Called successfully (search by description) |

Colour search does not call an API: `data.embedding.OklabEmbeder` turns hex colours into an
Oklab colour histogram locally, which Cosmos compares with each product's stored histogram.

Each API sits behind an interface defined by the use case that needs it (for example
`BrowseDataAccessInterface`, `LoginDataAccessInterface`, `Embedder`), so the use cases never
depend on Azure directly.

---

# Software Design & Architecture

The app follows **Clean Architecture**. Dependencies only point inward:

| Package | Layer | Contains |
|---|---|---|
| `entity` | Entities | `Product`, `User` and their rules (e.g. the "Saved" collection cannot be removed) |
| `uses.<feature>` | Use cases | Interactor, input/output boundaries and data, and the data-access interface it needs |
| `adapters.<feature>` | Interface adapters | Controller, Presenter, ViewModel and State |
| `view` | Frameworks & drivers | Swing views |
| `data` | Frameworks & drivers | Cosmos DB access, JSON mapping and embedders |
| `app` | Composition root | `Main` and `AppBuilder`, the only place concrete classes are created and wired |

<img src="images/SOLID.png" alt="SOLID" width="600">

### Design patterns

- **Strategy:** browse filters (`ProductFilter`: `ColorMatchFilter`, `GenderFilter`,
  `PriceRangeFilter`) and result rankings (`ProductRanking`: `VectorSimilarityRanking`) are
  interchangeable. A new filter is added by writing one class and listing it in `AppBuilder`.
- **Decorator:** `CachingEmbedder` wraps any `Embedder` and remembers recent results, so the
  same search text or colours are not embedded twice.
- **Builder:** `ProductQueryBuilder` builds parameterised Cosmos queries; `Product` and its
  nested types use builders.
- **Factory:** `UserFactory` creates new users and rebuilds stored ones.

<img src="images/pattern.png" alt="Pattern" width="500">

---

# Running the App

Requires **Java 11+** and **Maven**. Set these environment variables first (the app shows a
message listing any that are missing):

| Variable | Meaning |
|---|---|
| `COSMOS_ENDPOINT`, `COSMOS_KEY` | Cosmos DB account endpoint and key |
| `COSMOS_DATABASE` | Database name |
| `COSMOS_CONTAINER` | Container holding the product catalog |
| `COSMOS_USER_CONTAINER` | Container holding user accounts (partition key `/id`) |
| `AZURE_FOUNDRY_ENDPOINT`, `AZURE_FOUNDRY_API_KEY` | Azure AI Foundry endpoint and key |
| `AZURE_FOUNDRY_EMBEDDING_DEPLOYMENT` | Name of the text-embedding deployment |

It is imperative that coconut.png remains unharmed. 

```
mvn compile exec:java
```

Run the tests with `mvn test`. They use hand-written fakes and need no database or network.

Code style is checked with **Checkstyle** using [`checkstyle.xml`](checkstyle.xml). Run
`mvn checkstyle:check`, or `mvn verify` to run the tests and the style check together; the
build fails on any warning.

---

# Use Cases

## Use case: Browse and search items

**Lead:** Tristan Cao (MVP)

**Primary actor:** User

**Precondition:** The user is logged in and on the browse screen.

**Trigger:** The user opens the browse screen, changes the search criteria (search text,
colours, gender or price range), or scrolls to the bottom of the results.

**Success outcome:** The user sees the items that match their criteria, closest matches first,
with their basic details. With no criteria, they see the whole catalog.

**Main success scenario:**

1. The user opens the browse screen and, optionally, enters search text, picks colours, or
   sets the gender and price filters.
2. The system validates the criteria.
3. The system retrieves the first block of matching items, ranked by how closely they match
   the search text and colours.
4. The system displays the items to the user.
5. The user scrolls to the bottom to see more items.
6. The system retrieves and displays the next block.

The user repeats steps 5–6 until they find an item of interest or stop browsing. Changing the
criteria starts again from step 2.

**Extensions:**

- 2a. The criteria are invalid (e.g. a minimum price above the maximum). The system tells the
  user what to fix and the use case returns to step 1.
- 3a. No items match. The system tells the user that no items were found.
- 3b/6a. The system cannot retrieve items because of a connection error. The system tells the
  user and lets them retry.

## Use case: Sign up

**Lead:** Daniel Yang (MVP)

**Primary actor:** User

**Precondition:** The user is on the sign-up screen.

**Trigger:** The user submits the sign-up form.

**Success outcome:** A new account is created with an empty "Saved" collection, and the user
is logged in.

**Main success scenario:**

1. The user enters a username, a password and the password again.
2. The system checks the username (letters, numbers, `_` and `-`, up to 20 characters) and the
   password (at least 3 characters, both copies match).
3. The system checks that the username is not taken.
4. The system creates the account and stores it in the database.
5. The system logs the user in and shows the browse screen with "Signed in as &lt;name&gt;"
   in the taskbar.

**Extensions:**

- 2a. The username is empty or has invalid characters, the password is too short, or the
  passwords do not match. The system says what is wrong and the use case returns to step 1.
- 3a. The username is taken. The system says so and the use case returns to step 1.
- 3b/4a. The database cannot be reached. The system shows "Could not sign up. Please try
  again."

## Use case: Log in

**Lead:** Daniel Yang (MVP)

**Primary actor:** User

**Precondition:** The user has an account and is on the log-in screen.

**Trigger:** The user submits the log-in form.

**Success outcome:** The user is logged in with their stored collections.

**Main success scenario:**

1. The user enters their username and password.
2. The system finds the account.
3. The system checks the password.
4. The system loads the user's collections and logs them in.
5. The system shows the browse screen with "Signed in as &lt;name&gt;" in the taskbar.

**Extensions:**

- 2a. The username does not exist. The system says so and the use case returns to step 1.
- 3a. The password is wrong. The system says so and the use case returns to step 1.
- 2b. The database cannot be reached. The system shows "Could not log in. Please try again."

## Use case: View product

**Lead:** Jessy Mclellan-Wang (MVP)

**Primary actor:** User

**Precondition:** The user is browsing, or is viewing a collection's products.

**Trigger:** The user clicks a product card.

**Success outcome:** The product's page is shown.

**Main success scenario:**

1. The user clicks a product card.
2. The system loads the product from the catalog.
3. The system shows its photos, prices (and sale price), brand, materials, key features and a
   link to the store, with a bookmark showing whether it is saved.
4. The user closes the page and returns to where they were.

**Extensions:**

- 2a. The product no longer exists. The system shows "This item is no longer available."
- 2b. The product cannot be loaded because of a connection error. The system shows "Could not
  load this item. Please try again."

## Use case: Choose a product's collections

**Lead:** Luke Le (MVP)

**Primary actor:** User

**Precondition:** The user is logged in and viewing a product's page.

**Trigger:** The user clicks the bookmark on the product page.

**Success outcome:** The product is in exactly the collections the user ticked.

**Main success scenario:**

1. The user clicks the bookmark.
2. The system lists the user's collections, "Saved" first, each ticked if it already holds
   the product.
3. The user ticks and unticks collections (optionally creating a new one).
4. The user confirms.
5. The system adds the product to the ticked collections and removes it from the unticked
   ones, and the bookmark updates.

**Extensions:**

- 3a. The user enters an empty or duplicate name for a new collection. The system explains why
  and the use case returns to step 3.
- 5a. The product is no longer in the catalog. The system shows "This item is no longer
  available."
- 5b. The product cannot be looked up. The system shows "Could not update your collections.
  Please try again."

## Use case: Add collection

**Lead:** Luke Le (MVP)

**Primary actor:** User

**Precondition:** The user is viewing their collections (My Outfits).

**Trigger:** The user creates a collection.

**Success outcome:** A new, empty collection is created and listed.

**Main success scenario:**

1. The user types the name of the new collection.
2. The user clicks the add button.
3. The system creates an empty collection and shows it in the list.

**Extensions:**

- 2a. The name is empty, or a collection with that name already exists. The system tells the
  user why and the use case returns to step 1.

## Use case: Remove collection

**Lead:** Luke Le (Post-MVP)

**Primary actor:** User

**Precondition:** The user is viewing their collections (My Outfits).

**Trigger:** The user removes a collection.

**Success outcome:** The collection and its list of products are deleted.

**Main success scenario:**

1. The user clicks the Remove button next to a collection.
2. The system removes the collection and updates the list.

**Extensions:**

- 1a. The collection is "Saved". The system explains that "Saved" cannot be removed.
- 2a. The collection no longer exists. The system tells the user and refreshes the list.

## Use case: View collections

**Lead:** Luke Le (MVP)

**Primary actor:** User

**Precondition:** The user is logged in and browsing.

**Trigger:** The user selects the My Outfits tab.

**Success outcome:** The user's collections are listed.

**Main success scenario:**

1. The user clicks the My Outfits tab.
2. The system lists the user's collections, with "Saved" first.

## Use case: View a collection's products

**Lead:** Luke Le (Post-MVP)

**Primary actor:** User

**Precondition:** The user is viewing their collections (My Outfits).

**Trigger:** The user opens a collection.

**Success outcome:** The collection's products are shown.

**Main success scenario:**

1. The user clicks the Open button next to a collection.
2. The system shows that collection's products as product cards, in the order they were added.

**Extensions:**

- 2a. The collection is empty. The system shows an empty list.

## Use case: Save account

**Lead:** Jessy Mclellan-Wang (MVP)

**Primary actor:** User

**Precondition:** The user is logged in.

**Trigger:** The user clicks Save in the taskbar.

**Success outcome:** The user's collections are stored in the database, and are loaded again
at the next log in.

**Main success scenario:**

1. The user clicks Save.
2. The system writes the user's account and collections to the database.
3. The system shows "Saved."

**Extensions:**

- 1a. No user is logged in. The system shows "You are not logged in."
- 2a. The database cannot be reached. The system shows "Could not save your collections.
  Please try again." and nothing is lost from the open session.

## Use case: Log out

**Lead:** Tristan Cao (Post-MVP)

**Primary actor:** User

**Precondition:** The user is logged in.

**Trigger:** The user clicks Log out in the taskbar.

**Success outcome:** The user's collections are saved and the user is back at the log-in
screen.

**Main success scenario:**

1. The user clicks Log out.
2. The system saves the user's account and collections to the database.
3. The system logs the user out and shows the log-in screen.

**Extensions:**

- 1a. No user is logged in. The system shows "You are not logged in."
- 2a. Saving fails. The system shows "Could not save your collections, so you are still
  logged in. Please try again." and the user stays logged in, so no changes are lost.
