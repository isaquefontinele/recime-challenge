# Recipes — ReciMe Android Coding Challenge

A native Android app, written in Kotlin with Jetpack Compose, for browsing and searching a collection of cooking recipes. The recipes come from a bundled JSON file, but the code is structured as if they came from a real API.

| Recipes | Filters | Recipe details | Dark theme |
|---|---|---|---|
| ![Grid of recipe cards with photos](docs/screenshots/list.jpg) | ![Filter sheet with diet, servings, ingredients and instructions](docs/screenshots/filters.jpg) | ![Recipe with photo, details and ingredients](docs/screenshots/detail.jpg) | ![Grid of recipe cards in the dark theme](docs/screenshots/dark.jpg) |

**Contents:** [Features](#features) · [Tech stack](#tech-stack) · [Setup](#setup) · [Architecture](#architecture) · [Key design decisions](#key-design-decisions) · [Assumptions and trade-offs](#assumptions-and-trade-offs) · [Known limitations](#known-limitations) · [Testing](#testing) · [Future improvements](#future-improvements) · [Image credits](#image-credits)

## Features

What the challenge asks for:

- Browse recipes in a clean grid and open a recipe to see its details.
- Search with optional filters:
  - vegetarian
  - number of servings
  - ingredients to include or exclude
  - text in the cooking instructions
- Handle loading, empty and error states.

What was added on purpose, beyond the request:

- **More diets:** vegan, gluten free and dairy free filters, next to vegetarian.
- **Search by dish or ingredient** in the search bar.
- **AI search:** describe what you want in plain language, for example *"something vegetarian for 4, with tomato and no mushrooms"*. The app turns the sentence into the same filters you can set by hand. Without an API key, a rule-based parser takes over, so the feature degrades gracefully.
- **Favourites:** save recipes on the device and show only those.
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
- **`DefaultRecipeRepository`** returns `Result` and maps failures to a sealed `RecipeError` (`NotFound`, `Unavailable`, `InvalidData`, `Unknown`). Coroutine cancellation is rethrown, never reported as an error. It also keeps the last search results in memory, so a recipe in the list opens at once.
- **`LocalFavoritesRepository`** keeps the ids of favourite recipes in DataStore. The recipes themselves always come from the API.

## Key design decisions

- **Filtering happens behind the API.** The app sends every filter in the request and shows what comes back, as it would with a real search endpoint. The matching rules are pure Kotlin functions, so they are easy to test and could move to a server.
- **Four diet filters instead of one, on purpose.** The challenge asks for a vegetarian filter. Recipes already carry a list of dietary attributes, so the app covers that request and also offers vegan, gluten free and dairy free. The filters share the same code.
- **Separate API and domain models.** Mappers trim text, drop empty steps and ignore dietary attributes the app doesn't know, so a change in the API doesn't reach the UI.
- **Typed errors.** The UI chooses its message and its action from a sealed `RecipeError`, not from exception text.
- **Search as you type.** Typing waits 300 ms before searching and each new search cancels the previous one, so an old answer can't replace a newer one. The current results stay on screen while the next ones load.
- **The search text is Compose state; everything else is a `StateFlow`.** A text field fed by a Flow can lose characters or move the cursor.
- **AI search only fills in filters.** The model returns structured data, never recipes, so it can't invent a dish. The filters it chose appear as chips that can be removed one by one. If the request fails, the rule-based interpreter answers instead.
- **A listed recipe opens without a second request.** The search already returns complete recipes, and the photo has to be there from the first frame of the transition. Any other recipe, for example after Android restores the app on that screen, comes from the API.
- **Motion explains, it doesn't decorate.** It shows where a photo came from, which cards stayed and that a tap was registered. The search bar never hides, and all animations follow the system setting that turns them off.
- **Favourites store only ids.** The recipe data has a single source, the API, and can't go stale on the device.
- **One module, because this is a technical challenge.** With two screens, packages are enough to separate the layers, and the project stays quick to read and build. If the app were to grow a lot, I would move to several Gradle modules or a feature-first structure, where each feature keeps its own UI, domain and data code.

## Assumptions and trade-offs

- **Diet:** a vegan recipe also counts as vegetarian and dairy free, even if the API doesn't say so. When several diets are selected, a recipe must match all of them.
- **Servings are ranges** (1–2, 3–4, 5+). With 20 recipes, an exact number would often find nothing. In the smart search, "for 4" becomes 3–4.
- **Main search** looks in the title, description and ingredient names, and every word must match. Instructions have their own filter, because common words such as "oven" would add noise to the main search.
- **Ingredients match part of the name**, ignoring case, accents and simple plurals. "Tomato" finds "cherry tomatoes", but leaving out "milk" also leaves out "coconut milk". For someone avoiding an ingredient, hiding too much is safer than hiding too little.
- **Missing quantity:** the app shows "to taste", even though the API may simply not know the amount.
- **Missing optional data**, such as the photo or the cooking time, never blocks a recipe. Malformed JSON shows an error instead of a partial list.
- **Simulated latency:** the mock API waits 600 ms on every request so that loading states can be seen.
- **Smart search replaces the current filters** and shows all recipes again, even if only favourites were showing, so the result always matches the sentence.

## Known limitations

- **The live call to Claude was not tested inside the app.** The client is tested against a mock server, and the prompt and schema gave the right filters for 12 out of 12 sample sentences outside the app. The rule-based interpreter was tested on the emulator.
- **The rule-based interpreter and the plural handling only understand English.** The rules cover common phrases, not every sentence: "at least 6 people", for example, is not read correctly.
- **No filters for cooking time or spiciness.** The smart search ignores those requests.
- **Search and filters are lost if Android kills the app in the background.** They do survive rotation. Favourites are always kept.
- **No paging and no offline cache.** Neither is needed for 20 bundled recipes, but a real API would need both.
- **Photos are bundled in the app.** Loading them from the web needs Coil's network module.
- **Tested on an emulator with Android 17 only**, not on a physical device or on Android 8, the oldest supported version. TalkBack was also checked there.

## Testing

- **87 unit tests** cover the matching rules, the search endpoint, error mapping, favourites, both query interpreters, the ViewModels and the text contrast of the two themes.
- **6 UI tests** cover the search screen. On Android 14 and newer they also check labels and touch targets.
- Composables have `@Preview`s for their main states, including dark theme and large text.

## Future improvements

None of this is in the app today. It is the list of tasks I would work on next if development continued.

**New features**

- **Food allergies:** save the user's allergies and hide or flag unsafe recipes. This needs reliable allergen data from the API; leaving out an ingredient by name is not enough.
- **Cook with what I have:** suggest recipes from the ingredients the user already has at home, starting with the ones that need the fewest extra items.
- **Shopping list:** create one from a recipe's ingredients.
- **Sharing:** send a recipe to social networks and messaging apps.
- **Adjustable servings:** scale the ingredient quantities to the number of people.

**Technical work**

- Restore the search and filters after the app is killed, with `SavedStateHandle`.
- Move the AI request to a backend that holds the key.
- Add paging and an offline cache once there is a real API.
- Run the build and the tests on GitHub Actions.

## Image credits

The recipe photos are free to use and for illustration only: they may not match the actual recipe. They come from Wikimedia Commons, and [IMAGE_CREDITS.md](IMAGE_CREDITS.md) lists each author, source and licence. The screenshots above show some of them.

Two recipes, Chickpea Curry and Mushroom and Spinach Omelette, have no photo on purpose. They show how the app handles missing data: a default coloured artwork takes the photo's place.
