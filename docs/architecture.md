# Application Architecture and Data Flow

This guide describes the architecture implemented in the current source tree. It focuses on the offline-first storage model, the MVVM components used for recipe data, background work, recipe import, and the main screen flows.

## 1. Architecture Overview

Annapurna is a native Android application written in Java. Its core cookbook, meal-planning, grocery, and pantry features use local Room/SQLite storage. Network access is used by explicitly requested features such as importing a recipe from a link; the main data store remains on the device.

The application uses MVVM for recipe screens, with a repository between the ViewModel and Room. Other feature screens also use the shared application executor to perform database work away from the main thread. The implementation is therefore best understood as an offline-first app with a shared persistence layer and a mixture of ViewModel/repository and screen-level data access.

```mermaid
flowchart TB
    UI["Activities and UI"] --> VM["ViewModels"]
    VM --> Repo["Repositories"]
    UI -->|feature-specific disk tasks| Exec["AnnapurnaApp disk I/O executor"]
    Repo --> Exec
    Exec --> DAO["Room DAOs"]
    DAO --> DB[("AppDatabase / SQLite")]
    DB --> DAO
    DAO -->|LiveData| VM
    VM -->|observable state| UI
    Import["Recipe link import"] --> Parser["AddRecipeImportHelper / WebRecipeParserUtil"]
    Parser -->|parsed recipe data| UI
    UI -->|save recipe| VM
```

The diagram shows the principal paths, not a requirement that every screen pass through the same ViewModel. For example, the meal planner and grocery screens perform some DAO operations directly on the shared disk executor.

## 2. Application Initialization and Background Execution

`AnnapurnaApp` is the custom Android `Application` class. It creates a shared fixed thread pool with two threads and exposes it through `getDiskIOExecutor()`.

During application startup, tasks submitted to this executor include publishing app shortcuts, scheduling and checking pantry-expiry notifications, and cleaning up orphaned local media. Feature screens and repositories reuse this executor for disk-bound work.

Important thread responsibilities:

- **Main thread:** creates and updates Android views, handles user interaction, and receives UI callbacks.
- **Disk I/O executor:** runs Room reads and writes, file/media operations, and other blocking work away from the UI thread.
- **Room observable queries:** DAO methods that return `LiveData` publish database changes to active observers.
- **Main-thread callbacks:** repository methods that need to report a result use a main-looper `Handler` to deliver the callback to the UI.

`RecipeRepository` uses the application's shared executor when its `Application` is an `AnnapurnaApp`. It has a single-thread executor fallback for other Application instances, such as isolated test setups.

## 3. Database Layer: Room and DAOs

The database is defined in `AppDatabase.java` as a Room `RoomDatabase` with schema version **17** and schema export enabled. A synchronized, volatile singleton is returned by `AppDatabase.getInstance(context)`, using the application context and the database name `annapurna_database`.

### 3.1 Entities

The database registers six entities:

| Entity | Responsibility |
| --- | --- |
| `RecipeEntity` | Saved recipe details, ingredients, instructions, metadata, nutrition, source information, and timestamps. |
| `GroceryItemEntity` | Grocery-list entries and purchase state. |
| `MealPlanEntity` | Recipe assignments to a week, day, and meal slot. |
| `PantryItemEntity` | Pantry inventory, quantities, and expiry information. |
| `RecipeLabelEntity` | User-defined recipe collection labels. |
| `RecipeLabelCrossRef` | Many-to-many associations between recipes and labels. |

Recipe labels are stored in their own table and linked through the cross-reference entity; they are not stored as a simple label field on each recipe.

### 3.2 Data Access Objects

`AppDatabase` exposes five DAOs:

- **`RecipeDao`:** recipe insert, update, delete, lookup, filtering, and observable recipe queries.
- **`MealPlanDao`:** weekly meal-slot queries and updates.
- **`GroceryDao`:** grocery-list queries, purchase-state changes, and bulk operations.
- **`PantryDao`:** pantry inventory, availability, and expiry queries.
- **`RecipeLabelDao`:** label management and recipe-label association queries.

DAOs contain SQL and persistence operations; they do not own screen rendering. Some methods return `LiveData` for observation, while direct/list methods are used from background tasks when a one-time result is needed.

### 3.3 Singleton, relationships, and migrations

The database singleton is built with `Room.databaseBuilder` and registers the migrations in `AppDatabase.ALL_MIGRATIONS`. The current source registers explicit migrations from version 5 through version 17.

Notable schema rules include:

- Recipe-label cross references use foreign keys to recipes and labels, with cascade deletion.
- Meal plans reference recipes and use a unique index for the week/day/meal-type slot.
- Indexes support common recipe, grocery, meal-plan, label, and pantry-expiry lookups.
- `performDatabaseMaintenance()` requests a SQLite full WAL checkpoint.

The migration array is the authoritative list of upgrade steps. Do not infer an upgrade path for versions earlier than the first registered migration from this guide.

## 4. Repository and ViewModel Layer

### 4.1 RecipeRepository

`RecipeRepository` obtains the singleton database and the recipe, meal-plan, and label DAOs. It exposes the recipe data needed by the UI and coordinates multi-step operations.

Examples of repository responsibilities include:

- Exposing observable recipe, chef, and label data from DAO queries.
- Inserting or updating recipes and their label memberships in database transactions.
- Keeping meal-plan recipe names synchronized after a recipe rename.
- Checking for duplicate imported links using canonicalized source URLs.
- Deleting and restoring recipes with the associated meal-plan and media-cleanup work.
- Returning asynchronous results to the main thread where the UI needs a callback.

A repository method that writes to Room is invoked asynchronously on its configured executor rather than doing the write in the Activity's click handler.

### 4.2 RecipeViewModel

`RecipeViewModel` extends `AndroidViewModel` and creates a `RecipeRepository`. It provides the recipe-related observable data and forwards user actions such as insert, update, delete, restore, label management, and duplicate-import checks to the repository.

Activities obtain the ViewModel through `ViewModelProvider`. They observe `LiveData` with the Activity lifecycle, so UI state is refreshed when the underlying Room query changes.

### 4.3 Other feature ViewModels

The project also contains feature-specific ViewModels, including `AddRecipeViewModel`, `RecipeDetailViewModel`, `GroceryListViewModel`, and `MealPlannerViewModel`. The precise path used by an operation should be checked in the corresponding Activity and ViewModel; not every DAO call is routed through `RecipeRepository`.

## 5. Recipe Link Import and Parsing

Recipe import is a network-assisted feature layered on top of the local recipe store. It is not the database layer, and the inspected source does not define a standalone RAG service or RAG module. The relevant implemented flow is recipe URL import and parsing.

The main components are:

- **`AddRecipeActivity`:** accepts a pasted/shared URL, presents import progress, allows the user to review or edit extracted details, and applies the parsed result to the recipe form.
- **`AddRecipeImportHelper`:** resolves and fetches supported URLs, selects source-specific extraction paths, combines available metadata, and handles best-effort translation when enabled.
- **`WebRecipeParserUtil`:** parses structured recipe data and page/video metadata into a `ParsedWebRecipe` model.
- **`LinkParserUtil` and related helpers:** normalize URLs, identify supported sources, and extract source-specific URL information.
- **`ImportQueueStore` and `AnnapurnaApp`:** retain queued links and retry eligible imports when connectivity permits.
- **`RecipeRepository` / `RecipeViewModel`:** persist the user's saved recipe and expose it to the UI.

A simplified import sequence is:

1. The user pastes or shares a supported recipe URL in the add-recipe flow.
2. The app normalizes the URL and detects its source.
3. Fetching and parsing are performed by the import helper away from the UI thread.
4. Source-specific extractors gather available fields such as title, author, ingredients, instructions, image, and nutrition.
5. If translation is enabled, imported metadata may be translated best-effort; original text is retained where the parsed model provides it.
6. The user can review and edit the extracted details before saving.
7. The recipe is saved to the local Room database through the recipe data layer.
8. If the device is offline, a link can be queued and retried later; incomplete or blocked imports can still require manual entry.

Import is best-effort: a page may block automated extraction or omit recipe details. The app can fall back to the data it extracted or allow manual entry; a successful fetch does not guarantee every field is available.

## 6. Main UI Flows

The Activities provide the user-facing entry points. The following descriptions summarize their roles rather than listing every helper used by each screen.

| Activity | Main responsibility | Typical data path |
| --- | --- | --- |
| `MainActivity` | Recipe vault, search, filters, sorting, and navigation. | Observes recipe data through `RecipeViewModel`; launches recipe actions/screens. |
| `AddRecipeActivity` | Create/edit recipes and import recipe links. | Uses recipe and import ViewModels/helpers; saves through the recipe data layer. |
| `RecipeDetailActivity` | Recipe details, serving scaling, cooking mode, and recipe actions. | Observes a recipe and submits updates; uses the disk executor for related database work. |
| `MealPlannerActivity` | Weekly schedule and meal-slot management. | Uses Room meal-plan and recipe queries on the shared disk executor, then updates the UI. |
| `GroceryListActivity` | Grocery list, pantry-aware actions, and purchase state. | Uses grocery/pantry DAOs and repositories for background operations; observes list changes. |

### 6.1 Recipe creation and retrieval

For a normal recipe entry, the add-recipe screen gathers the user's input and asks the recipe ViewModel/repository to persist it. Room stores the recipe locally. The recipe vault observes the relevant query and receives updated data, while the detail screen observes the selected recipe by ID.

### 6.2 Meal planning

The meal planner reads the selected week's meal-plan rows and the referenced recipes. Slot changes are written to Room on the disk executor. The meal-plan table's week/day/meal-type uniqueness rule protects the one-recipe-per-slot model; recipe foreign-key integrity protects references to saved recipes.

### 6.3 Grocery and pantry

The grocery and pantry screens read and update their respective local tables. Operations that combine recipe ingredients with grocery or pantry data run in the background. Observable DAO queries refresh the list UI when the stored data changes.

## 7. End-to-End Data Flow

### Save a manually entered recipe

```mermaid
sequenceDiagram
    actor User
    participant Activity as AddRecipeActivity
    participant VM as RecipeViewModel
    participant Repo as RecipeRepository
    participant DB as Room / RecipeDao
    participant Vault as MainActivity

    User->>Activity: Enter recipe and tap Save
    Activity->>VM: Submit recipe
    VM->>Repo: insert / update recipe
    Repo->>DB: Execute database operation off main thread
    DB-->>Repo: Persisted row
    DB-->>Vault: LiveData query emits change
    Vault->>User: Show updated recipe list
```

### Import a recipe from a link

```mermaid
sequenceDiagram
    actor User
    participant Activity as AddRecipeActivity
    participant Helper as AddRecipeImportHelper
    participant Parser as WebRecipeParserUtil
    participant VM as RecipeViewModel
    participant DB as Room

    User->>Activity: Paste or share URL
    Activity->>Helper: Start background import
    Helper->>Parser: Parse fetched page or source metadata
    Parser-->>Helper: ParsedWebRecipe
    Helper-->>Activity: Extracted fields and status
    Activity->>User: Review and edit fields
    User->>Activity: Save recipe
    Activity->>VM: Submit recipe
    VM->>DB: Persist through recipe data layer
```

## 8. Source Code Reference

The architecture described above is based on these implementation files:

### Application, persistence, and recipe data

- `app/src/main/java/com/example/annapurna/AnnapurnaApp.java`
- `app/src/main/java/com/example/annapurna/AppDatabase.java`
- `app/src/main/java/com/example/annapurna/RecipeEntity.java`
- `app/src/main/java/com/example/annapurna/GroceryItemEntity.java`
- `app/src/main/java/com/example/annapurna/MealPlanEntity.java`
- `app/src/main/java/com/example/annapurna/PantryItemEntity.java`
- `app/src/main/java/com/example/annapurna/RecipeLabelEntity.java`
- `app/src/main/java/com/example/annapurna/RecipeLabelCrossRef.java`
- `app/src/main/java/com/example/annapurna/RecipeDao.java`
- `app/src/main/java/com/example/annapurna/MealPlanDao.java`
- `app/src/main/java/com/example/annapurna/GroceryDao.java`
- `app/src/main/java/com/example/annapurna/PantryDao.java`
- `app/src/main/java/com/example/annapurna/RecipeLabelDao.java`
- `app/src/main/java/com/example/annapurna/RecipeRepository.java`
- `app/src/main/java/com/example/annapurna/RecipeViewModel.java`

### UI and import

- `app/src/main/java/com/example/annapurna/MainActivity.java`
- `app/src/main/java/com/example/annapurna/AddRecipeActivity.java`
- `app/src/main/java/com/example/annapurna/RecipeDetailActivity.java`
- `app/src/main/java/com/example/annapurna/MealPlannerActivity.java`
- `app/src/main/java/com/example/annapurna/GroceryListActivity.java`
- `app/src/main/java/com/example/annapurna/AddRecipeImportHelper.java`
- `app/src/main/java/com/example/annapurna/WebRecipeParserUtil.java`
- `app/src/main/java/com/example/annapurna/LinkParserUtil.java`
- `app/src/main/java/com/example/annapurna/ImportQueueStore.java`
- `app/src/main/java/com/example/annapurna/ImportHistoryStore.java`

For table definitions and DAO method details, see [data_models.md](data_models.md). For local setup and verification commands, see [developer_setup.md](developer_setup.md) and [CONTRIBUTING.md](../CONTRIBUTING.md).

---

*Keep this guide aligned with the source. When database entities, migrations, threading, import behavior, or screen data paths change, update the corresponding section and source references.*
