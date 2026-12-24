# Recipes — ReciMe Android Coding Challenge

A native Android app, written in Kotlin with Jetpack Compose, for browsing and searching a collection of cooking recipes. The recipes come from a bundled JSON file, but the code is structured as if they came from a real API.

| Recipes | Filters | Recipe details | Dark theme |
|---|---|---|---|
| ![Grid of recipe cards with photos](docs/screenshots/list.jpg) | ![Filter sheet with diet, servings, ingredients and instructions](docs/screenshots/filters.jpg) | ![Recipe with photo, details and ingredients](docs/screenshots/detail.jpg) | ![Grid of recipe cards in the dark theme](docs/screenshots/dark.jpg) |

**Contents:** [Features](#features) · [Tech stack](#tech-stack) · [Setup](#setup) · [Architecture](#architecture) · [Key design decisions](#key-design-decisions) · [Assumptions and trade-offs](#assumptions-and-trade-offs) · [Known limitations](#known-limitations) · [Testing](#testing) · [Git workflow](#git-workflow) · [Future improvements](#future-improvements) · [Image credits](#image-credits)

## Features

What the challenge asks for:

- Browse recipes in a clean grid and open a recipe to see its details.
- Search with optional filters:
  - vegetarian
  - number of servings
  - ingredients to include or exclude
  - text in the cooking instructions
- Handle loading, empty and error states.

What was **added on purpose**, beyond the request:

- **More diets:** vegan, gluten free and dairy free filters, next to vegetarian.
- **Search by dish or ingredient** in the search bar.
- **AI search:** describe what you want in plain language, for example *"something vegetarian for 4, with tomato and no mushrooms"*. The app turns the sentence into the same filters you can set by hand. Without an API key, a rule-based parser takes over, so the feature degrades gracefully.
- **Favorites:** save recipes on the device and show only those.
- **Motion:** the photo grows from its card into the recipe, cards slide to their new place when the results change, and the list title makes room while you scroll.
- **Accessibility:** support for TalkBack and large text, and enough contrast in both themes.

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

The sentence you type in the smart search is then sent to Anthropic. Without a key, or when a request fails or takes more than 10 seconds, a rule-based interpreter is used instead.

The key is only compiled into debug builds. Anyone can extract a key from an APK, so a production app would call its own backend, which would hold the key and limit usage.

## Architecture

The project is a single `:app` module organized by layer:

```
app/src/main/java/.../recipes
├── domain/        Pure Kotlin: models, RecipeQuery, matching rules, repository interface
├── data/
│   ├── ai/        Claude query interpreter, with a fallback to the rules
│   ├── remote/    RecipeApi (the API boundary), AssetRecipeApi, DTOs
│   ├── mapper/    DTO ↔ domain conversions
│   └── repository/Recipes from the API, favorites from the device
├── di/            Hilt modules
└── ui/            Compose theme, shared components, navigation, recipe list and detail screens
```

Data flows in one direction:

```
recipes.json → AssetRecipeApi → DefaultRecipeRepository → ViewModel → Compose UI
```

- **`RecipeApi`** is the boundary a real HTTP client (Retrofit or Ktor) would implement. `searchRecipes(SearchRecipesRequest)` accepts the same optional parameters a backend endpoint would take.
- **`AssetRecipeApi`** plays the server. It reads `assets/recipes.json` off the main thread, adds a small simulated latency so loading states are visible, and applies the search filters.
- **`DefaultRecipeRepository`** returns `Result` and maps failures to a sealed `RecipeError` (`NotFound`, `Unavailable`, `InvalidData`, `Unknown`). Coroutine cancellation is rethrown, never reported as an error. It also keeps the last search results in memory, so a recipe in the list opens at once.
- **`LocalFavoritesRepository`** keeps the ids of favorite recipes in DataStore. The recipes themselves always come from the API.

## Key design decisions

- **Filtering happens behind the API**, as it would with a real search endpoint. The matching rules are pure Kotlin functions, so they are easy to test and could move to a server.
- **Four diet filters instead of one, on purpose.** The challenge asks for a vegetarian filter. The recipes already list their dietary attributes, so the app also offers vegan, gluten free and dairy free.
- **The API can change without reaching the UI.** Mappers clean the data into separate domain models, and failures become a sealed `RecipeError`.
- **Search as you type.** Typing waits 300 ms, and a new search cancels the previous one, so an old answer can't replace a newer one.
- **AI search only fills in filters.** The model never returns recipes, so it can't invent a dish, and each filter it chose can be removed. If the request fails, a rule-based interpreter answers instead.
- **Motion explains, it doesn't decorate.** It shows where a photo came from, which cards stayed and that a tap was registered. It follows the system setting that turns animations off.
- **One module, because this is a technical challenge.** Packages are enough for two screens. If the app grew a lot, I would move to several Gradle modules or a feature-first structure.

## Assumptions and trade-offs

- **Diet:** a vegan recipe also counts as vegetarian and dairy free. When several diets are selected, a recipe must match all of them.
- **Servings are ranges** (1–2, 3–4, 5+), because with 20 recipes an exact number would often find nothing.
- **Main search** covers the title, description and ingredients. Instructions have their own filter, because common words such as "oven" would add noise.
- **Ingredients match part of the name**, so leaving out "milk" also leaves out "coconut milk". For someone avoiding an ingredient, hiding too much is safer than hiding too little.
- **Missing data never blocks a recipe.** Without a quantity, the app shows "to taste", even though the API may simply not know the amount.
- **Smart search replaces the current filters**, so the result always matches the sentence.

## Known limitations

- **No live answer from Claude was tested inside the app.** The client is tested against a mock server, and the prompt gave the right filters for 12 out of 12 sample sentences outside the app.
- **English only.** This includes the rule-based interpreter, which covers common phrases but not every sentence.
- **Search and filters are lost if Android kills the app in the background.** Favorites are always kept.
- **No paging, offline cache or photos from the web.** The 20 recipes and their photos are bundled in the app.
- **Tested on Android 17 only**, on an emulator and, for the main flows, a Galaxy S25+. Android 8, the oldest supported version, was not tested.

## Testing

- **87 unit tests** cover the matching rules, the search endpoint, error mapping, favorites, both query interpreters, the ViewModels and the text contrast of the two themes.
- **6 UI tests** cover the search screen. On Android 14 and newer they also check labels and touch targets.
- Composables have `@Preview`s for their main states, including dark theme and large text.

## Git workflow

Commit messages follow [Conventional Commits](https://www.conventionalcommits.org), such as `feat(list): ...` or `fix(ai): ...`. All commits are on `main`, without feature branches or pull requests: this is a challenge with a single developer, and the features were built one after another. On a team, I would use short-lived branches and reviewed pull requests.

## Future improvements

None of this is in the app today. It is the list of tasks I would work on next if development continued.

**New features**

- **Food allergies:** save the user's allergies and hide or flag unsafe recipes. This needs reliable allergen data from the API; leaving out an ingredient by name is not enough.
- **Cook with what I have:** suggest recipes from the ingredients the user already has at home, starting with the ones that need the fewest extra items.
- **Shopping list:** create one from a recipe's ingredients.
- **Sharing:** send a recipe to social networks and messaging apps.
- **Adjustable servings:** scale the ingredient quantities to the number of people.
- **More languages:** translate the interface, whose text is already in string resources, and get the recipes in the user's language. The rule-based interpreter and the plural matching would need rules for each language.

**Technical work**

- Restore the search and filters after the app is killed, with `SavedStateHandle`.
- Move the AI request to a backend that holds the key.
- Add paging and an offline cache once there is a real API.
- Run the build and the tests on GitHub Actions.

## Image credits

The recipe photos are free to use and for illustration only: they may not match the actual recipe. They come from Wikimedia Commons, and [IMAGE_CREDITS.md](IMAGE_CREDITS.md) lists each author, source and license. The screenshots above show some of them.

Two recipes, Chickpea Curry and Mushroom and Spinach Omelette, have no photo on purpose. They show how the app handles missing data: a default colored artwork takes the photo's place.
