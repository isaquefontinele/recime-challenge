package io.github.isaquefontinele.recipes.ui.recipelist

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.isaquefontinele.recipes.R
import io.github.isaquefontinele.recipes.domain.model.Recipe
import io.github.isaquefontinele.recipes.ui.components.RecipeImage
import io.github.isaquefontinele.recipes.ui.preview.previewRecipes
import io.github.isaquefontinele.recipes.ui.theme.RecipesTheme

@Composable
fun RecipeCard(
    recipe: Recipe,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.semantics(mergeDescendants = true) {},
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
                    isVegan = recipe.isVegan,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                )
            }
        }
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = recipe.title,
                style = MaterialTheme.typography.titleMedium,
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

@Composable
private fun RecipeMetadata(recipe: Recipe) {
    val servingsDescription = pluralStringResource(R.plurals.recipe_servings, recipe.servings, recipe.servings)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        IconLabel(
            icon = R.drawable.ic_group,
            text = recipe.servings.toString(),
            modifier = Modifier.clearAndSetSemantics { contentDescription = servingsDescription },
        )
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
    isVegan: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.tertiaryContainer,
    ) {
        IconLabel(
            icon = R.drawable.ic_eco,
            text = stringResource(if (isVegan) R.string.recipe_vegan else R.string.recipe_vegetarian),
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun IconLabel(
    @DrawableRes icon: Int,
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(16.dp),
        )
        Text(text = text, style = MaterialTheme.typography.labelMedium, color = color)
    }
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RecipeCardPreview() {
    RecipesTheme {
        RecipeCard(recipe = previewRecipes.first(), modifier = Modifier.width(180.dp))
    }
}
