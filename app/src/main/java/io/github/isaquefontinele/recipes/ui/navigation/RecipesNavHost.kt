package io.github.isaquefontinele.recipes.ui.navigation

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import io.github.isaquefontinele.recipes.ui.components.LocalSharedPhotoScope
import io.github.isaquefontinele.recipes.ui.components.SharedPhotoScope
import io.github.isaquefontinele.recipes.ui.recipedetail.RecipeDetailRoute
import io.github.isaquefontinele.recipes.ui.recipelist.RecipeListRoute
import kotlinx.serialization.Serializable

@Serializable
data object RecipeList

@Serializable
data class RecipeDetail(val recipeId: String)

@Composable
fun RecipesNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    SharedTransitionLayout(modifier = modifier) {
        NavHost(
            navController = navController,
            startDestination = RecipeList,
            enterTransition = { fadeIn(tween(TRANSITION_MILLIS)) },
            exitTransition = { fadeOut(tween(TRANSITION_MILLIS)) },
            // The default for the back gesture shrinks the details like a card, away from the moving photo.
            predictivePopEnterTransition = { fadeIn(tween(TRANSITION_MILLIS)) },
            predictivePopExitTransition = { fadeOut(tween(TRANSITION_MILLIS)) },
        ) {
            composable<RecipeList> {
                ShareRecipePhotos(visibilityScope = this) {
                    RecipeListRoute(
                        onRecipeClick = { recipeId ->
                            navController.navigate(RecipeDetail(recipeId)) { launchSingleTop = true }
                        },
                    )
                }
            }
            composable<RecipeDetail> { entry ->
                ShareRecipePhotos(visibilityScope = this) {
                    RecipeDetailRoute(
                        recipeId = entry.toRoute<RecipeDetail>().recipeId,
                        onBack = dropUnlessResumed { navController.popBackStack() },
                    )
                }
            }
        }
    }
}

@Composable
private fun SharedTransitionScope.ShareRecipePhotos(
    visibilityScope: AnimatedVisibilityScope,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalSharedPhotoScope provides SharedPhotoScope(this, visibilityScope),
        content = content,
    )
}

private const val TRANSITION_MILLIS = 350
