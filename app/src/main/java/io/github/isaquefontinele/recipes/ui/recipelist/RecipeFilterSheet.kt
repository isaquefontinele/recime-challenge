package io.github.isaquefontinele.recipes.ui.recipelist

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.isaquefontinele.recipes.R
import io.github.isaquefontinele.recipes.domain.model.RecipeQuery
import io.github.isaquefontinele.recipes.ui.theme.RecipesTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeFilterSheet(
    query: RecipeQuery,
    resultCount: Int?,
    onQueryChange: (RecipeQuery) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val scope = rememberCoroutineScope()
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        RecipeFilterContent(
            query = query,
            resultCount = resultCount,
            onQueryChange = onQueryChange,
            onShowResults = {
                scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
            },
        )
    }
}

@Composable
private fun RecipeFilterContent(
    query: RecipeQuery,
    resultCount: Int?,
    onQueryChange: (RecipeQuery) -> Unit,
    onShowResults: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text(
            text = stringResource(R.string.filters_title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() },
        )
        VegetarianFilter(
            checked = query.vegetarianOnly,
            onCheckedChange = { onQueryChange(query.copy(vegetarianOnly = it)) },
        )
        ServingsFilter(
            selected = query.servings,
            onSelect = { onQueryChange(query.copy(servings = it)) },
        )
        Button(
            onClick = onShowResults,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        ) {
            Text(text = showResultsLabel(resultCount))
        }
    }
}

@Composable
private fun VegetarianFilter(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.filter_vegetarian),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.filter_vegetarian_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun ServingsFilter(selected: IntRange?, onSelect: (IntRange?) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(R.string.filter_servings),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        FlowRow(
            modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ServingsOption.entries.forEach { option ->
                FilterChip(
                    selected = option.range == selected,
                    onClick = { onSelect(option.range) },
                    label = { Text(text = stringResource(option.label)) },
                )
            }
        }
    }
}

@Composable
private fun showResultsLabel(resultCount: Int?): String = when (resultCount) {
    null -> stringResource(R.string.filters_show_results)
    0 -> stringResource(R.string.recipes_empty_title)
    else -> pluralStringResource(R.plurals.filters_show_results_count, resultCount, resultCount)
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RecipeFilterContentPreview() {
    RecipesTheme {
        Surface {
            RecipeFilterContent(
                query = RecipeQuery(vegetarianOnly = true, servings = ServingsOption.THREE_TO_FOUR.range),
                resultCount = 7,
                onQueryChange = {},
                onShowResults = {},
                modifier = Modifier.padding(top = 24.dp),
            )
        }
    }
}
