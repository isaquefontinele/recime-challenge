package io.github.isaquefontinele.recipes.ui.recipelist

import android.content.res.Configuration
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.isaquefontinele.recipes.R
import io.github.isaquefontinele.recipes.domain.model.DietaryAttribute
import io.github.isaquefontinele.recipes.domain.model.RecipeQuery
import io.github.isaquefontinele.recipes.ui.components.icon
import io.github.isaquefontinele.recipes.ui.components.label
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
    val focusManager = LocalFocusManager.current
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        RecipeFilterContent(
            query = query,
            resultCount = resultCount,
            onQueryChange = onQueryChange,
            onShowResults = {
                focusManager.clearFocus()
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
    val focusManager = LocalFocusManager.current
    var instructionsText by rememberSaveable { mutableStateOf(query.instructionsText) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .imePadding()
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            FilterHeader(
                canReset = query.activeFilterCount > 0,
                onReset = {
                    focusManager.clearFocus()
                    instructionsText = ""
                    onQueryChange(query.withoutFilters())
                },
                modifier = Modifier.padding(horizontal = SheetPadding),
            )
            DietFilter(
                selected = query.dietaryAttributes,
                onToggle = { onQueryChange(query.toggling(it)) },
            )
            Column(
                modifier = Modifier.padding(horizontal = SheetPadding),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ServingsFilter(
                    selected = query.servings,
                    onSelect = { onQueryChange(query.copy(servings = it)) },
                )
                IngredientFilter(
                    label = stringResource(R.string.filter_include),
                    placeholder = stringResource(R.string.filter_include_hint),
                    ingredients = query.includedIngredients,
                    onAdd = { onQueryChange(query.including(it)) },
                    onRemove = { onQueryChange(query.copy(includedIngredients = query.includedIngredients - it)) },
                )
                IngredientFilter(
                    label = stringResource(R.string.filter_exclude),
                    placeholder = stringResource(R.string.filter_exclude_hint),
                    ingredients = query.excludedIngredients,
                    onAdd = { onQueryChange(query.excluding(it)) },
                    onRemove = { onQueryChange(query.copy(excludedIngredients = query.excludedIngredients - it)) },
                )
                InstructionsFilter(
                    text = instructionsText,
                    onTextChange = {
                        instructionsText = it
                        onQueryChange(query.copy(instructionsText = it.trim()))
                    },
                )
            }
        }
        Button(
            onClick = onShowResults,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SheetPadding)
                .heightIn(min = 48.dp)
                .semantics { if (resultCount != null) liveRegion = LiveRegionMode.Polite },
        ) {
            Text(text = showResultsLabel(resultCount))
        }
    }
}

@Composable
private fun FilterHeader(canReset: Boolean, onReset: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(R.string.filters_title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
        )
        TextButton(onClick = onReset, enabled = canReset) {
            Text(text = stringResource(R.string.filters_reset))
        }
    }
}

@Composable
private fun DietFilter(selected: Set<DietaryAttribute>, onToggle: (DietaryAttribute) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SectionTitle(
            text = stringResource(R.string.filter_diet),
            modifier = Modifier.padding(horizontal = SheetPadding),
        )
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = SheetPadding),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DietaryAttribute.entries.forEach { attribute ->
                FilterChip(
                    selected = attribute in selected,
                    onClick = { onToggle(attribute) },
                    label = { Text(text = stringResource(attribute.label)) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(attribute.icon),
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize),
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun ServingsFilter(selected: IntRange?, onSelect: (IntRange?) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SectionTitle(text = stringResource(R.string.filter_servings))
        FlowRow(
            modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ServingsOption.entries.forEach { option ->
                FilterChip(
                    selected = option.range == selected,
                    onClick = { onSelect(option.range) },
                    label = { Text(text = stringResource(option.label)) },
                    modifier = Modifier.semantics { role = Role.RadioButton },
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = modifier.semantics { heading() },
    )
}

@Composable
private fun InstructionsFilter(text: String, onTextChange: (String) -> Unit) {
    OutlinedTextField(
        value = text,
        onValueChange = onTextChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(text = stringResource(R.string.filter_instructions)) },
        placeholder = { Text(text = stringResource(R.string.filter_instructions_hint)) },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        singleLine = true,
    )
}

@Composable
private fun showResultsLabel(resultCount: Int?): String = when (resultCount) {
    null -> stringResource(R.string.filters_show_results)
    0 -> stringResource(R.string.recipes_empty_title)
    else -> pluralStringResource(R.plurals.filters_show_results_count, resultCount, resultCount)
}

private val SheetPadding = 24.dp

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RecipeFilterContentPreview() {
    RecipesTheme {
        Surface {
            RecipeFilterContent(
                query = RecipeQuery(
                    dietaryAttributes = setOf(DietaryAttribute.VEGETARIAN, DietaryAttribute.GLUTEN_FREE),
                    servings = ServingsOption.THREE_TO_FOUR.range,
                    includedIngredients = setOf("tomato", "basil"),
                    excludedIngredients = setOf("mushroom"),
                ),
                resultCount = 7,
                onQueryChange = {},
                onShowResults = {},
                modifier = Modifier.padding(top = 24.dp),
            )
        }
    }
}
