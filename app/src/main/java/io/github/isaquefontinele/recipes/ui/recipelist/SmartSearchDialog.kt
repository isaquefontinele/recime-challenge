package io.github.isaquefontinele.recipes.ui.recipelist

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.isaquefontinele.recipes.R
import io.github.isaquefontinele.recipes.ui.theme.RecipesTheme

@Composable
fun SmartSearchDialog(
    uiState: SmartSearchUiState,
    initialText: String,
    onSubmit: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var text by rememberSaveable { mutableStateOf(initialText) }
    val canSubmit = text.isNotBlank() && !uiState.isInterpreting
    val notUnderstoodMessage = stringResource(R.string.smart_search_not_understood)
    val isNotUnderstood = uiState.notUnderstood != null && uiState.notUnderstood == text.trim()
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(painter = painterResource(R.drawable.ic_auto_awesome), contentDescription = null) },
        title = { Text(text = stringResource(R.string.smart_search_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(text = stringResource(R.string.smart_search_message))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { if (isNotUnderstood) error(notUnderstoodMessage) }
                        .onPreviewKeyEvent { event ->
                            val isEnter = event.key == Key.Enter
                            if (isEnter && event.type == KeyEventType.KeyDown && canSubmit) onSubmit(text)
                            isEnter
                        },
                    enabled = !uiState.isInterpreting,
                    label = { Text(text = stringResource(R.string.smart_search_label)) },
                    supportingText = if (isNotUnderstood) {
                        { Text(text = notUnderstoodMessage) }
                    } else {
                        null
                    },
                    isError = isNotUnderstood,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Search,
                    ),
                    keyboardActions = KeyboardActions(onSearch = { if (canSubmit) onSubmit(text) }),
                    maxLines = 4,
                )
                Column {
                    stringArrayResource(R.array.smart_search_examples).forEach { example ->
                        SuggestionChip(
                            onClick = { text = example },
                            label = { Text(text = example) },
                            enabled = !uiState.isInterpreting,
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSubmit(text) }, enabled = canSubmit) {
                if (uiState.isInterpreting) {
                    val description = stringResource(R.string.smart_search_loading)
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(20.dp)
                            .semantics { contentDescription = description },
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(text = stringResource(R.string.smart_search_submit))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.action_cancel))
            }
        },
    )
}

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SmartSearchDialogPreview() {
    SmartSearchPreview(SmartSearchUiState(), text = "")
}

@Preview(name = "Interpreting")
@Composable
private fun SmartSearchInterpretingPreview() {
    SmartSearchPreview(SmartSearchUiState(isInterpreting = true), text = "Vegan curry for four")
}

@Preview(name = "Not understood")
@Composable
private fun SmartSearchNotUnderstoodPreview() {
    SmartSearchPreview(SmartSearchUiState(notUnderstood = "Something nice"), text = "Something nice")
}

@Composable
private fun SmartSearchPreview(uiState: SmartSearchUiState, text: String) {
    RecipesTheme {
        SmartSearchDialog(uiState = uiState, initialText = text, onSubmit = {}, onDismiss = {})
    }
}
