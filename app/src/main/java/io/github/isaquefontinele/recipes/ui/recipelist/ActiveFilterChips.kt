package io.github.isaquefontinele.recipes.ui.recipelist

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.isaquefontinele.recipes.R
import io.github.isaquefontinele.recipes.domain.model.DietaryAttribute
import io.github.isaquefontinele.recipes.domain.model.RecipeQuery
import io.github.isaquefontinele.recipes.ui.components.label
import io.github.isaquefontinele.recipes.ui.theme.RecipesTheme

@Composable
fun ActiveFilterChips(
    query: RecipeQuery,
    onQueryChange: (RecipeQuery) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(items = query.activeFilters(), key = { it.key }) { filter ->
            InputChip(
                selected = true,
                onClick = { onQueryChange(filter.queryWithoutIt) },
                label = { Text(text = filter.label()) },
                modifier = Modifier.animateItem(),
                trailingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.filter_remove),
                        modifier = Modifier.size(InputChipDefaults.IconSize),
                    )
                },
            )
        }
    }
}

private class ActiveFilter(
    val key: String,
    val queryWithoutIt: RecipeQuery,
    val label: @Composable () -> String,
)

private fun RecipeQuery.activeFilters(): List<ActiveFilter> = buildList {
    dietaryAttributes.sorted().forEach { attribute ->
        add(ActiveFilter("diet:$attribute", toggling(attribute)) { stringResource(attribute.label) })
    }
    servings?.let { range ->
        add(ActiveFilter("servings", copy(servings = null)) { servingsLabel(range) })
    }
    includedIngredients.forEach { name ->
        add(
            ActiveFilter("include:$name", copy(includedIngredients = includedIngredients - name)) {
                stringResource(R.string.filter_chip_include, name)
            },
        )
    }
    excludedIngredients.forEach { name ->
        add(
            ActiveFilter("exclude:$name", copy(excludedIngredients = excludedIngredients - name)) {
                stringResource(R.string.filter_chip_exclude, name)
            },
        )
    }
    if (instructionsText.isNotBlank()) {
        add(
            ActiveFilter("instructions", copy(instructionsText = "")) {
                stringResource(R.string.filter_chip_instructions, instructionsText)
            },
        )
    }
}

@Composable
private fun servingsLabel(range: IntRange): String {
    val amount = when (range.last) {
        range.first -> "${range.first}"
        Int.MAX_VALUE -> "${range.first}+"
        else -> "${range.first}–${range.last}"
    }
    return pluralStringResource(R.plurals.filter_chip_servings, range.last, amount)
}

@Preview(name = "Light", widthDp = 720)
@Preview(name = "Dark", widthDp = 720, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ActiveFilterChipsPreview() {
    RecipesTheme {
        Surface {
            ActiveFilterChips(
                query = RecipeQuery(
                    dietaryAttributes = setOf(DietaryAttribute.VEGETARIAN),
                    servings = 3..4,
                    includedIngredients = setOf("tomato"),
                    excludedIngredients = setOf("mushrooms"),
                    instructionsText = "oven",
                ),
                onQueryChange = {},
            )
        }
    }
}
