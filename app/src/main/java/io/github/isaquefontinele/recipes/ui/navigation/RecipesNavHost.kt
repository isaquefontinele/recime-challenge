package io.github.isaquefontinele.recipes.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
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
    NavHost(navController = navController, startDestination = RecipeList, modifier = modifier) {
        composable<RecipeList> {
            RecipeListRoute(
                onRecipeClick = { recipeId ->
                    navController.navigate(RecipeDetail(recipeId)) { launchSingleTop = true }
                },
            )
        }
        composable<RecipeDetail> { entry ->
            RecipeDetailRoute(
                recipeId = entry.toRoute<RecipeDetail>().recipeId,
                onBack = dropUnlessResumed { navController.popBackStack() },
            )
        }
    }
}
