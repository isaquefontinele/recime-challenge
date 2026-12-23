package io.github.isaquefontinele.recipes.ui.recipedetail

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.isaquefontinele.recipes.R
import io.github.isaquefontinele.recipes.domain.model.DietaryAttribute
import io.github.isaquefontinele.recipes.domain.model.Ingredient
import io.github.isaquefontinele.recipes.domain.model.Recipe
import io.github.isaquefontinele.recipes.domain.model.RecipeError
import io.github.isaquefontinele.recipes.ui.components.FavoriteButton
import io.github.isaquefontinele.recipes.ui.components.IconLabel
import io.github.isaquefontinele.recipes.ui.components.RecipeErrorState
import io.github.isaquefontinele.recipes.ui.components.RecipeImage
import io.github.isaquefontinele.recipes.ui.components.label
import io.github.isaquefontinele.recipes.ui.preview.previewRecipes
import io.github.isaquefontinele.recipes.ui.theme.RecipesTheme

@Composable
fun RecipeDetailRoute(
    recipeId: String,
    onBack: () -> Unit,
    viewModel: RecipeDetailViewModel =
        hiltViewModel<RecipeDetailViewModel, RecipeDetailViewModel.Factory> { it.create(recipeId) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    RecipeDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::onRetry,
        onFavoriteToggle = viewModel::onFavoriteToggle,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    uiState: RecipeDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onFavoriteToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val screenTitle = (uiState as? RecipeDetailUiState.Success)?.recipe?.title
    Scaffold(
        modifier = modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .semantics { if (screenTitle != null) paneTitle = screenTitle },
        topBar = {
            TopAppBar(
                title = {},
                modifier = Modifier.semantics {
                    isTraversalGroup = true
                    traversalIndex = -1f
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
                actions = {
                    if (uiState is RecipeDetailUiState.Success) {
                        FavoriteButton(
                            isFavorite = uiState.isFavorite,
                            recipeTitle = uiState.recipe.title,
                            onToggle = onFavoriteToggle,
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        when (uiState) {
            RecipeDetailUiState.Loading -> LoadingState(modifier = Modifier.padding(innerPadding))
            is RecipeDetailUiState.Error -> RecipeErrorState(
                error = uiState.error,
                title = stringResource(R.string.recipe_error_title),
                onRetry = onRetry,
                modifier = Modifier.padding(innerPadding),
            )
            is RecipeDetailUiState.Success -> RecipeContent(
                recipe = uiState.recipe,
                contentPadding = innerPadding,
            )
        }
    }
}

@Composable
private fun LoadingState(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.recipe_loading)
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(modifier = Modifier.semantics { contentDescription = description })
    }
}

@Composable
private fun RecipeContent(recipe: Recipe, contentPadding: PaddingValues) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(bottom = 32.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        if (maxWidth < TWO_PANE_MIN_WIDTH) {
            Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                RecipePhoto(recipe)
                RecipeHeader(recipe, modifier = Modifier.padding(horizontal = 16.dp))
                RecipeSteps(recipe, modifier = Modifier.padding(horizontal = 16.dp))
            }
        } else {
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .widthIn(max = 1000.dp),
                horizontalArrangement = Arrangement.spacedBy(32.dp),
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .semantics { isTraversalGroup = true },
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    RecipeHeader(recipe)
                    RecipePhoto(recipe, modifier = Modifier.clip(MaterialTheme.shapes.large))
                }
                RecipeSteps(
                    recipe = recipe,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { isTraversalGroup = true },
                )
            }
        }
    }
}

@Composable
private fun RecipePhoto(recipe: Recipe, modifier: Modifier = Modifier) {
    RecipeImage(
        recipe = recipe,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(4f / 3f),
    )
}

@Composable
private fun RecipeSteps(recipe: Recipe, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        IngredientsSection(recipe.ingredients)
        InstructionsSection(recipe.instructions)
    }
}

@Composable
private fun RecipeHeader(recipe: Recipe, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = recipe.title,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = recipe.description,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            IconLabel(
                icon = R.drawable.ic_group,
                text = pluralStringResource(R.plurals.recipe_servings, recipe.servings, recipe.servings),
            )
            recipe.totalTimeMinutes?.let { minutes ->
                val description = pluralStringResource(R.plurals.recipe_total_time_description, minutes, minutes)
                IconLabel(
                    icon = R.drawable.ic_schedule,
                    text = stringResource(R.string.recipe_total_time, minutes),
                    modifier = Modifier.clearAndSetSemantics { contentDescription = description },
                )
            }
        }
        if (recipe.dietaryAttributes.isNotEmpty()) {
            DietaryAttributes(recipe.dietaryAttributes)
        }
    }
}

@Composable
private fun DietaryAttributes(attributes: Set<DietaryAttribute>) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        attributes.sorted().forEach { attribute ->
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.tertiaryContainer) {
                Text(
                    text = stringResource(attribute.label),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun IngredientsSection(ingredients: List<Ingredient>) {
    Column {
        SectionTitle(text = stringResource(R.string.recipe_ingredients))
        ingredients.forEachIndexed { index, ingredient ->
            if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = ingredient.name,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = ingredient.formattedAmount() ?: stringResource(R.string.recipe_to_taste),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun InstructionsSection(instructions: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionTitle(text = stringResource(R.string.recipe_instructions))
        instructions.forEachIndexed { index, instruction ->
            Row(
                modifier = Modifier.semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                StepNumber(number = index + 1)
                Text(
                    text = instruction,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun StepNumber(number: Int) {
    val description = stringResource(R.string.recipe_step_number, number)
    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
        Box(modifier = Modifier.sizeIn(minWidth = 32.dp, minHeight = 32.dp), contentAlignment = Alignment.Center) {
            Text(
                text = number.toString(),
                modifier = Modifier.clearAndSetSemantics { contentDescription = description },
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.semantics { heading() },
    )
}

private val TWO_PANE_MIN_WIDTH = 640.dp

@Preview(name = "Phone", heightDp = 1100)
@Preview(name = "Phone, dark", heightDp = 1100, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Tablet", widthDp = 840, heightDp = 1100)
@Composable
private fun RecipeDetailScreenPreview() {
    RecipeDetailPreview(RecipeDetailUiState.Success(previewRecipes.first(), isFavorite = true))
}

@Preview(name = "Loading")
@Composable
private fun RecipeDetailLoadingPreview() {
    RecipeDetailPreview(RecipeDetailUiState.Loading)
}

@Preview(name = "Not found")
@Composable
private fun RecipeDetailNotFoundPreview() {
    RecipeDetailPreview(RecipeDetailUiState.Error(RecipeError.NotFound("r999")))
}

@Composable
private fun RecipeDetailPreview(uiState: RecipeDetailUiState) {
    RecipesTheme {
        RecipeDetailScreen(uiState = uiState, onBack = {}, onRetry = {}, onFavoriteToggle = {})
    }
}
