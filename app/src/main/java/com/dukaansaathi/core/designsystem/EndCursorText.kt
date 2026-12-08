package com.dukaansaathi.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

/**
 * What a text field shows, with its cursor always after the last letter. The text is held here because
 * a view model answers a frame late, which made the cursor jump about while typing.
 * [clean] trims what was typed to what the field allows.
 */
@Composable
fun rememberEndCursorText(
    initial: String,
    onChange: (String) -> Unit,
    clean: (String) -> String = { it },
): Pair<TextFieldValue, (TextFieldValue) -> Unit> {
    var field by remember { mutableStateOf(TextFieldValue(initial, TextRange(initial.length))) }
    return field to { typed ->
        val text = clean(typed.text)
        val changed = text != field.text
        // The keyboard's half-typed word is kept, or suggestions and Hindi typing would break.
        field = TextFieldValue(text, TextRange(text.length), typed.composition.takeIf { text == typed.text })
        if (changed) onChange(text)
    }
}
