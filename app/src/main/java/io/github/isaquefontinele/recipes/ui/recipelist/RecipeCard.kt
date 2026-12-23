package io.github.isaquefontinele.recipes.ui.recipelist

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.isaquefontinele.recipes.R
import io.github.isaquefontinele.recipes.domain.model.Recipe
import io.github.isaquefontinele.recipes.ui.components.IconLabel
import io.github.isaquefontinele.recipes.ui.components.PhotoFavoriteButton
import io.github.isaquefontinele.recipes.ui.components.RecipeImage
import io.github.isaquefontinele.recipes.ui.preview.previewRecipes
import io.github.isaquefontinele.recipes.ui.theme.RecipesTheme

@Composable
fun RecipeCard(
    recipe: Recipe,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val description = recipe.cardDescription()
    Card(
        onClick = onClick,
        modifier = modifier.semantics { contentDescription = description },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        border = recipeCardBorder(),
    ) {
        Box {
            RecipeImage(
                recipe = recipe,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f),
            )
            if (recipe.isVegetarian) {
                VegetarianBadge(
                    label = stringResource(recipe.vegetarianLabel),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 8.dp, top = 8.dp, end = 32.dp)
                        .semantics { hideFromAccessibility() },
                )
            }
            PhotoFavoriteButton(
                isFavorite = isFavorite,
                recipeTitle = recipe.title,
                onToggle = onFavoriteToggle,
                modifier = Modifier.align(Alignment.TopEnd),
            )
        }
        Column(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .semantics { hideFromAccessibility() },
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = recipe.title,
                style = MaterialTheme.typography.titleMedium.copy(lineHeight = 20.sp),
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            RecipeMetadata(recipe)
        }
    }
}

@Composable
internal fun recipeCardBorder() = BorderStroke(width = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

/** Read as a whole, title first, even when only part of the card is on screen. */
@Composable
private fun Recipe.cardDescription(): String = listOfNotNull(
    title,
    if (isVegetarian) stringResource(vegetarianLabel) else null,
    pluralStringResource(R.plurals.recipe_servings, servings, servings),
    totalTimeMinutes?.let { pluralStringResource(R.plurals.recipe_total_time_description, it, it) },
).joinToString()

@get:StringRes
private val Recipe.vegetarianLabel: Int
    get() = if (isVegan) R.string.recipe_vegan else R.string.recipe_vegetarian

@Composable
private fun RecipeMetadata(recipe: Recipe) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        IconLabel(icon = R.drawable.ic_group, text = recipe.servings.toString())
        recipe.totalTimeMinutes?.let { minutes ->
            IconLabel(
                icon = R.drawable.ic_schedule,
                text = stringResource(R.string.recipe_total_time, minutes),
            )
        }
    }
}

@Composable
private fun VegetarianBadge(
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.tertiaryContainer,
    ) {
        IconLabel(
            icon = R.drawable.ic_eco,
            text = label,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RecipeCardPreview() {
    RecipesTheme {
        RecipeCard(
            recipe = previewRecipes.first(),
            isFavorite = true,
            onClick = {},
            onFavoriteToggle = {},
            modifier = Modifier.width(180.dp),
        )
    }
}
