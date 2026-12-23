@file:OptIn(ExperimentalTestApi::class)

package io.github.isaquefontinele.recipes.ui.recipelist

import android.os.Build
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.isaquefontinele.recipes.data.remote.AssetRecipeApi
import io.github.isaquefontinele.recipes.data.repository.DefaultRecipeRepository
import io.github.isaquefontinele.recipes.data.repository.LocalFavoritesRepository
import io.github.isaquefontinele.recipes.domain.search.RuleBasedQueryInterpreter
import io.github.isaquefontinele.recipes.ui.theme.RecipesTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.serialization.json.Json
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import java.io.File
import kotlin.time.Duration

/** Runs the real screen, ViewModel and bundled recipes together, without the network. */
@RunWith(AndroidJUnit4::class)
class RecipeListUiTest {

    @get:Rule
    val compose = createComposeRule()

    @get:Rule
    val folder = TemporaryFolder()

    @Before
    fun openRecipeList() {
        // Every action also checks labels and touch targets. Needs Android 14.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) compose.enableAccessibilityChecks()
        val api = AssetRecipeApi(
            assets = InstrumentationRegistry.getInstrumentation().targetContext.assets,
            json = Json { ignoreUnknownKeys = true },
            ioDispatcher = Dispatchers.IO,
            latency = Duration.ZERO,
        )
        val favorites = PreferenceDataStoreFactory.create { File(folder.root, "favorites.preferences_pb") }
        val viewModel = RecipeListViewModel(
            repository = DefaultRecipeRepository(api),
            queryInterpreter = RuleBasedQueryInterpreter(),
            favoritesRepository = LocalFavoritesRepository(favorites),
        )
        compose.setContent {
            RecipesTheme {
                RecipeListRoute(onRecipeClick = {}, viewModel = viewModel)
            }
        }
        waitForText("Greek Salad")
    }

    @Test
    fun typingADishNarrowsTheListUntilTheSearchIsCleared() {
        compose.onNode(hasSetTextAction()).performTextInput("soup")

        waitForTextToDisappear("Greek Salad")
        compose.onNodeWithText("Red Lentil Soup").assertIsDisplayed()

        compose.onNodeWithContentDescription("Clear search").performClick()
        waitForText("Greek Salad")
    }

    @Test
    fun dietFilterAppliesAndCanBeRemovedFromItsChip() {
        compose.onNodeWithContentDescription("Filters").performClick()
        compose.onNode(chip("Vegan")).performClick()
        waitForText("Show 6 recipes")
        compose.onNodeWithText("Show 6 recipes").performClick()
        waitForTextToDisappear("Show 6 recipes")

        compose.onNodeWithText("Greek Salad").assertDoesNotExist()
        compose.onNodeWithText("Red Lentil Soup").assertIsDisplayed()

        compose.onNode(chip("Vegan")).performClick()
        waitForText("Greek Salad")
    }

    @Test
    fun resultCountIsReadOutWhileSearching() {
        val title = compose.onNode(hasText("Recipes") and SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion))
        title.assertContentDescriptionEquals("Recipes, 20 shown")

        compose.onNode(hasSetTextAction()).performTextInput("soup")
        waitForTextToDisappear("Greek Salad")

        title.assertContentDescriptionEquals("Recipes, 1 shown")
    }

    @Test
    fun searchWithoutMatchesExplainsWhy() {
        compose.onNode(hasSetTextAction()).performTextInput("sushi")

        waitForText("No recipes found")
        compose.onNodeWithText("Nothing matches “sushi”. Try a different word.").assertIsDisplayed()
    }

    @Test
    fun smartSearchTurnsASentenceIntoFilters() {
        compose.onNodeWithContentDescription("Smart search").performClick()
        compose.onNodeWithText("Vegetarian for four, no mushrooms").performClick()
        compose.onNodeWithText("Find recipes").performClick()

        waitForTextToDisappear("Greek Salad")
        listOf("Vegetarian", "3–4 servings", "No mushrooms").forEach { label ->
            compose.onNode(chip(label)).assertIsDisplayed()
        }
        compose.onNodeWithText("Margherita Pizza").assertIsDisplayed()
    }

    @Test
    fun savedRecipesCanBeShownOnTheirOwn() {
        compose.onNodeWithContentDescription("Favourite: Greek Salad").performClick()
        compose.onNodeWithContentDescription("Show favourites only").performClick()

        waitForTextToDisappear("Creamy Pumpkin Risotto")
        compose.onNodeWithText("Greek Salad").assertIsDisplayed()

        compose.onNodeWithContentDescription("Favourite: Greek Salad").performClick()
        waitForText("No favourites yet")

        compose.onNodeWithText("Show all recipes").performClick()
        waitForText("Creamy Pumpkin Risotto")
    }

    private fun waitForText(text: String) =
        compose.waitUntilAtLeastOneExists(hasText(text), TIMEOUT_MILLIS)

    private fun waitForTextToDisappear(text: String) =
        compose.waitUntilDoesNotExist(hasText(text), TIMEOUT_MILLIS)

    // Recipe cards show the same diet names, but only chips can be selected.
    private fun chip(label: String) = hasText(label) and isSelectable()

    private companion object {
        const val TIMEOUT_MILLIS = 5_000L
    }
}
