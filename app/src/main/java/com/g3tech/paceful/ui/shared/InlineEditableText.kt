package com.g3tech.paceful.ui.shared

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.border
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.g3tech.paceful.R
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow

/**
 * Text that turns into an input in place when tapped.
 *
 * Editing is controlled by the caller ([isEditing]) so it can survive configuration changes.
 * While editing, once the draft differs from [value] the field is outlined and cancel/confirm
 * buttons appear beside it; if nothing changed, losing focus simply leaves edit mode. Confirming (button
 * or IME "Done" on single line) calls [onCommit]; cancelling (button or back) discards the draft.
 * Either way [onEditingChange] is called with `false` afterwards.
 */
@Composable
fun InlineEditableText(
    value: String,
    placeholder: String,
    textStyle: TextStyle,
    isEditing: Boolean,
    onEditingChange: (Boolean) -> Unit,
    onCommit: (String) -> Unit,
    modifier: Modifier = Modifier,
    singleLine: Boolean = false,
    isPlaceholderValue: Boolean = value.isBlank(),
    textColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
) {
    if (!isEditing) {
        Text(
            modifier = modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { onEditingChange(true) },
            text = if (isPlaceholderValue) placeholder else value,
            style = textStyle,
            color = if (isPlaceholderValue) MaterialTheme.colorScheme.onSurfaceVariant else textColor,
            overflow = TextOverflow.Ellipsis,
        )
        return
    }

    val focusRequester = remember { FocusRequester() }
    var draft by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(text = value, selection = TextRange(value.length)))
    }

    val hasChanges = draft.text != value
    var hasFocused by remember { mutableStateOf(false) }

    fun confirm() {
        onCommit(draft.text)
        onEditingChange(false)
    }

    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    BackHandler { onEditingChange(false) }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .border(
                    1.dp,
                    if (hasChanges) MaterialTheme.colorScheme.primary else Color.Transparent,
                    MaterialTheme.shapes.medium,
                )
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            BasicTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .onFocusChanged { focus ->
                        if (focus.isFocused) hasFocused = true
                        // Nothing to save or cancel: leave edit mode when the user moves away.
                        else if (hasFocused && !hasChanges) onEditingChange(false)
                    },
                textStyle = textStyle.copy(color = textColor),
                singleLine = singleLine,
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = if (singleLine) ImeAction.Done else ImeAction.Default,
                ),
                keyboardActions = KeyboardActions(onDone = { confirm() }),
            )
        }
        AnimatedVisibility(
            visible = hasChanges,
            enter = fadeIn() + expandHorizontally(),
            exit = fadeOut() + shrinkHorizontally(),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = { onEditingChange(false) }) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.close_24),
                        contentDescription = stringResource(R.string.cancel),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                FilledTonalIconButton(onClick = ::confirm) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.check_24),
                        contentDescription = stringResource(R.string.save),
                    )
                }
            }
        }
    }
}
