# Fashion Discovery App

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

# User Stories

Each story is built as its own use case (or group of use cases), owned by one team member.

| # | User story | Use cases | Owner |
|---|---|---|---|
| 1 | As a shopper, I want to scroll through clothing and narrow it down by what I describe, the colours I like, gender and my budget, so I find items I want quickly. | Browse items (`uses.browse`) | Tristan Cao |
| 2 | As a user, I want to sign up and log in so that my saved items follow me to any device. | Sign up (`uses.signup`), Log in (`uses.login`) | Daniel Yang |
| 3 | As a fashionista, I want to group items into collections (e.g. "Summer", "Work") so I can plan outfits. | Add / remove collection, view collections, view a collection's items, choose a product's collections (`uses.addOutfit`, `uses.removeOutfit`, `uses.getOutfits`, `uses.getOutfitProducts`, `uses.getOutfitSelection`, `uses.saveOutfitSelection`) | Luke Le |
| 4 | As a shopper, I want to open an item to see its photos, price, brand and details, and save it from there. | View product (`uses.viewProduct`), Save account (`uses.saveUser`), Log out (`uses.logout`) | Jessy Mclellan-Wang |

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

---

# APIs

| API | What it is used for | Where |
|---|---|---|
| **Azure Cosmos DB (NoSQL)** | Stores the product catalog and user accounts with their collections. Product queries are parameterised and use Cosmos vector search for similarity ranking. | `data.product.CosmosDataBase`, `data.user.CosmosUserDataBase` |
| **Azure AI Foundry embeddings** | Turns the user's search text into a vector, which is compared with each product's stored embedding. | `data.embedding.TextEmbeder` |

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

```
mvn compile exec:java
```

Run the tests with `mvn test`. They use hand-written fakes and need no database or network.

Code style is checked with **Checkstyle** using [`checkstyle.xml`](checkstyle.xml). Run
`mvn checkstyle:check`, or `mvn verify` to run the tests and the style check together; the
build fails on any warning.

---

# Use Cases

## Use case: Browse items

**Primary actor:** User

**Precondition:** The user is logged in and on the browse screen.

**Trigger:** The user opens the browse screen or scrolls to the bottom of the results.

**Success outcome:** The user sees a list of items with their basic details.

**Main success scenario:**

1. The user asks the system to show available items.
2. The system retrieves the first block of items.
3. The system displays the items to the user.
4. The user asks to see more items by scrolling.
5. The system retrieves and displays the next block.

The user repeats steps 4–5 until they find an item of interest or stop browsing.

**Extensions:**

- 2a. No items are found. The system tells the user that no items match.
- 5a. The system cannot retrieve more items because of a connection error. The system tells
  the user and lets them retry.

## Use case: Search for items

**Primary actor:** User

**Precondition:** The user is on the browse screen.

**Trigger:** The user enters search text, picks colours, or sets filters.

**Success outcome:** The system displays the items that match, closest matches first.

**Main success scenario:**

1. The user provides search criteria (text, colours, gender, price range).
2. The system validates the criteria.
3. The system searches the catalog and ranks the matches.
4. The system presents the matching items.

**Extensions:**

- 2a. The criteria are invalid (e.g. a minimum price above the maximum). The system tells the
  user what to fix and the use case returns to step 1.
- 3a. No items match. The system tells the user no results were found.

## Use case: Sign up / Log in

**Primary actor:** User

**Trigger:** The user submits the sign-up or log-in form.

**Main success scenario:** The system checks the username and password, creates or loads the
user's account with their collections, and shows the browse screen with "Signed in as
&lt;name&gt;" in the taskbar.

**Extensions:** The username is taken, does not exist, the password is wrong or the passwords
do not match: the system shows the problem and the user tries again. The database cannot be
reached: the system shows a friendly error.

## Use case: Add collections

**Primary actor:** User

**Precondition:** The user is viewing the outfits

**Trigger:** The user creates a collection

**Main success scenario:** 
1. The user type out the name of the outfit they want to add.
2. The user click the add button.
3. A new empty collection is created and displayed

**Extension:** 

2a. An empty or duplicate collection name, the system tells the user the 
reason and returns to step 1

## Use case: Remove collections

**Primary actor:** User

**Precondition:** The user is viewing the outfits

**Trigger:** The user removes a collection

**Main success scenario:**
1. The user click the remove button next to the collection they want to remove.
2. The collection is removed and the list is updated

**Extensions:** An empty or duplicate collection name, or deleting "Saved": the system
explains why it cannot do it. The product is no longer in the catalog: the system tells the
user.

## Use case: View collections

**Primary actor:** User

**Precondition:** The user is browsing

**Trigger:** The user select the My Outfits tab

**Main success scenario:**
1. The user click the My Outfits button
2. The collections are listed

## Use case: View collection Products

**Primary actor:** User

**Precondition:** The user is viewing the outfits

**Trigger:** The user choose the outfit they want to view

**Main success scenario:**
1. The user click open button
2. That collection's products are listed

## Use case: View product

**Primary actor:** User

**Trigger:** The user clicks a product card.

**Main success scenario:** The system loads the product and shows its photos, prices, brand
and details, with a bookmark showing whether it is saved.

**Extensions:** The product no longer exists or cannot be loaded: the system shows a friendly
message and the user goes back.
