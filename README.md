# Recipes — ReciMe Android Coding Challenge

A native Android app, written in Kotlin with Jetpack Compose, for browsing and searching a collection of cooking recipes. The recipes come from a bundled JSON file, but the code is structured as if they came from a real API.

> **Status:** work in progress. Browsing, search, filters, recipe details, AI search, favourites, tests and accessibility are done; docs are next. See [Roadmap](#roadmap).

## Goals

- Browse recipes in a clean grid and open a recipe to see its details.
- Search with optional filters:
  - diet: vegetarian, vegan, gluten free and dairy free
  - number of servings
  - ingredients to include or exclude
  - text in the cooking instructions
- Save favourite recipes on the device and show only those.
- Handle loading, empty and error states.
- **AI search:** describe what you want in plain language, for example *"something vegetarian for 4, with tomato and no mushrooms"*. The app turns the sentence into the same filters you can set by hand. Without an API key, a rule-based parser takes over, so the feature degrades gracefully.

## Tech stack

| Area | Choice |
|---|---|
| Language | Kotlin 2.4 |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM with unidirectional data flow |
| Dependency injection | Hilt |
| Navigation | Navigation Compose, type-safe routes |
| Images | Coil |
| Local storage | DataStore |
| Serialization | kotlinx.serialization |
| AI | Claude Opus 5.6 through the Anthropic Java SDK |
| Async | Coroutines and Flow |
| Tests | JUnit 4, kotlinx-coroutines-test, MockWebServer |
| Build | Gradle 9.8, AGP 9.5, version catalog |
| SDK | min 26, target 37, compile 37.2 |
| IDE | Android Studio Rabbit 2 (2026.2.2) or newer |

## Setup

Requirements:

- **Android Studio Rabbit 2 (2026.2.2) or newer.** This is the first version that supports AGP 9.5; Rabbit 1 only goes up to AGP 9.4.
- JDK 17 or newer
- Android SDK with the **Android SDK Platform 37.2** installed. Compose 1.13 needs to compile against 37.1 or newer. You can install it from Android Studio's SDK Manager, or run:

  ```bash
  sdkmanager "platforms;android-37.2"
  ```

To build and run:

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

The UI tests need a running emulator or a connected device:

```bash
./gradlew connectedDebugAndroidTest
```

Or open the project in Android Studio and run the `app` configuration.

### Anthropic API key (optional)

The app builds and runs without a key. To let Claude interpret natural-language searches, add a key from the [Claude Console](https://platform.claude.com) to `local.properties`, which git ignores:

```properties
anthropic.apiKey=your-key
```

The sentence you type in the smart search is then sent to Anthropic. Without a key, or when a request fails, a rule-based interpreter is used instead.

The key is only compiled into debug builds. Anyone can extract a key from an APK, so a production app would call its own backend, which would hold the key and limit usage.

## Architecture

The project is a single `:app` module organised by layer:

```
app/src/main/java/.../recipes
├── domain/        Pure Kotlin: models, RecipeQuery, matching rules, repository interface
├── data/
│   ├── ai/        Claude query interpreter, with a fallback to the rules
│   ├── remote/    RecipeApi (the API boundary), AssetRecipeApi, DTOs
│   ├── mapper/    DTO ↔ domain conversions
│   └── repository/Recipes from the API, favourites from the device
├── di/            Hilt modules
└── ui/            Compose theme, shared components, navigation, recipe list and detail screens
```

Data flows in one direction:

```
recipes.json → AssetRecipeApi → DefaultRecipeRepository → ViewModel → Compose UI
```

- **`RecipeApi`** is the boundary a real HTTP client (Retrofit or Ktor) would implement. `searchRecipes(SearchRecipesRequest)` accepts the same optional parameters a backend endpoint would take.
- **`AssetRecipeApi`** plays the server. It reads `assets/recipes.json` off the main thread, adds a small simulated latency so loading states are visible, and applies the search filters.
- **`DefaultRecipeRepository`** returns `Result` and maps failures to a sealed `RecipeError` (`NotFound`, `Unavailable`, `InvalidData`, `Unknown`). Coroutine cancellation is rethrown, never reported as an error.
- **`LocalFavoritesRepository`** keeps the ids of favourite recipes in DataStore. The recipes themselves always come from the API.

## Image credits

The recipe photos are free to use and for illustration only: they may not match the actual recipe. They come from Wikimedia Commons, and [IMAGE_CREDITS.md](IMAGE_CREDITS.md) lists each author, source and licence.

Two recipes, Chickpea Curry and Mushroom and Spinach Omelette, have no photo on purpose. They show how the app handles missing data: a default coloured artwork takes the photo's place.

## Roadmap

Each step is a small, focused commit.

**Phase 0: setup**
- [x] Gradle project, version catalog
- [x] Material 3 theme (light and dark)
- [x] Hilt

**Phase 1: data layer**
- [x] Domain models
- [x] DTOs and a mock API response with 20 recipes
- [x] `RecipeApi` backed by the bundled JSON
- [x] Repository with typed errors
- [x] `RecipeQuery` and matching rules, with unit tests
- [x] Search endpoint with optional filters, with tests

**Phase 2: recipe list**
- [x] List ViewModel and UI state
- [x] Adaptive recipe grid with previews
- [x] Loading, empty and error states
- [x] Recipe photos, with a default artwork when one is missing

**Phase 3: search**
- [x] Search bar with debounce
- [x] Filter bottom sheet: diet and servings
- [x] Include and exclude ingredients, instruction search
- [x] Reset all filters
- [x] Active filter chips

**Phase 4: recipe detail**
- [x] Type-safe navigation and detail screen

**Phase 5: AI search**
- [x] Rule-based query interpreter, used as the offline fallback
- [x] AI-backed query interpreter
- [x] Smart search dialog, opened from the search bar

**Phase 6: quality and docs**
- [x] ViewModel tests
- [x] Compose UI test for search
- [x] Favourites stored locally
- [x] Accessibility pass: TalkBack, large text and contrast
- [ ] Final README: design decisions, assumptions, trade-offs and known limitations

**Stretch goals (if time allows)**
- Scale ingredient quantities by servings
- CI on GitHub Actions
