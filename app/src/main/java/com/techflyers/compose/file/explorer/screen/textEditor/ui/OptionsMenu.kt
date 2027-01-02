package com.techflyers.compose.file.explorer.screen.textEditor.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.FormatAlignLeft
import androidx.compose.material.icons.automirrored.rounded.FormatIndentIncrease
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.WrapText
import androidx.compose.material.icons.rounded.AirlineStops
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SpaceBar
import androidx.compose.material.icons.rounded.TextRotationNone
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.techflyers.compose.file.explorer.App.Companion.globalClass
import com.techflyers.compose.file.explorer.R
import com.techflyers.compose.file.explorer.common.ui.SegmentedDropdownMenu
import com.techflyers.compose.file.explorer.common.ui.SegmentedDropdownMenuItem
import io.github.rosemoe.sora.widget.CodeEditor
import io.github.rosemoe.sora.widget.component.Magnifier

private enum class TextEditorMenuPage { ROOT, THEME, PREFERENCES }

@Composable
fun OptionsMenu(expanded: Boolean, codeEditor: CodeEditor, onDismissRequest: () -> Unit) {
    val textEditorManager = globalClass.textEditorManager
    val preferences = globalClass.preferencesManager
    var page by remember(expanded) { mutableStateOf(TextEditorMenuPage.ROOT) }

    SegmentedDropdownMenu(
        expanded = expanded,
        onDismissRequest = { onDismissRequest() },
        modifier = Modifier.widthIn(min = 240.dp)
    ) {
        when (page) {
            TextEditorMenuPage.ROOT -> {
                val mainItems = listOfNotNull<@Composable (Int, Int) -> Unit>(
                    { i, c ->
                        SegmentedDropdownMenuItem(
                            text = { Text(text = stringResource(id = R.string.search)) },
                            index = i, count = c,
                            onClick = {
                                textEditorManager.toggleSearchPanel(codeEditor = codeEditor)
                                onDismissRequest()
                            },
                            leadingIcon = { Icon(Icons.Rounded.Search, null) }
                        )
                    },
                    if (textEditorManager.canFormatFile) {
                        { i, c ->
                            SegmentedDropdownMenuItem(
                                text = { Text(text = stringResource(id = R.string.format)) },
                                index = i, count = c,
                                onClick = {
                                    executePrettyPrintOrPrompt(
                                        codeEditor = codeEditor,
                                        isReadOnly = preferences.readOnly,
                                        onPromptUnlock = { textEditorManager.showPrettyPrintUnlockDialog = true },
                                        onDismissMenu = onDismissRequest
                                    )
                                },
                                leadingIcon = { Icon(Icons.AutoMirrored.Rounded.FormatAlignLeft, null) }
                            )
                        }
                    } else null,
                    { i, c ->
                        SegmentedDropdownMenuItem(
                            text = { Text(text = stringResource(id = R.string.auto_detect_language)) },
                            index = i, count = c,
                            onClick = {
                                textEditorManager.autoDetectLanguageForEditor(codeEditor)
                                onDismissRequest()
                            },
                            leadingIcon = { Icon(Icons.Rounded.AutoFixHigh, null) }
                        )
                    },
                    { i, c ->
                        SegmentedDropdownMenuItem(
                            text = { Text(text = stringResource(id = R.string.select_language)) },
                            index = i, count = c,
                            onClick = {
                                textEditorManager.showLanguageSelectorDialog = true
                                onDismissRequest()
                            },
                            leadingIcon = { Icon(Icons.Rounded.Code, null) }
                        )
                    },
                    { i, c ->
                        SegmentedDropdownMenuItem(
                            text = { Text(text = stringResource(id = R.string.word_wrap)) },
                            index = i, count = c,
                            onClick = {
                                preferences.wordWrap = (!preferences.wordWrap).also { newValue ->
                                    codeEditor.isWordwrap = newValue
                                    onDismissRequest()
                                }
                            },
                            leadingIcon = { Icon(Icons.AutoMirrored.Rounded.WrapText, null) },
                            trailingIcon = {
                                Checkbox(preferences.wordWrap, {
                                    preferences.wordWrap = (!preferences.wordWrap).also { newValue ->
                                        codeEditor.isWordwrap = newValue
                                        onDismissRequest()
                                    }
                                })
                            }
                        )
                    },
                    { i, c ->
                        SegmentedDropdownMenuItem(
                            text = { Text(text = stringResource(id = R.string.read_only)) },
                            index = i, count = c,
                            onClick = {
                                preferences.readOnly = (!preferences.readOnly).also { newValue ->
                                    codeEditor.editable = !newValue
                                    onDismissRequest()
                                }
                            },
                            leadingIcon = { Icon(Icons.Rounded.RemoveRedEye, null) },
                            trailingIcon = {
                                Checkbox(preferences.readOnly, {
                                    preferences.readOnly = (!preferences.readOnly).also { newValue ->
                                        codeEditor.editable = !newValue
                                        onDismissRequest()
                                    }
                                })
                            }
                        )
                    },
                    { i, c ->
                        SegmentedDropdownMenuItem(
                            text = { Text(text = stringResource(id = R.string.always_open_read_only)) },
                            index = i, count = c,
                            onClick = {
                                preferences.openReadOnlyByDefault = !preferences.openReadOnlyByDefault
                                onDismissRequest()
                            },
                            leadingIcon = { Icon(Icons.Rounded.Lock, null) },
                            trailingIcon = {
                                Checkbox(preferences.openReadOnlyByDefault, {
                                    preferences.openReadOnlyByDefault = it
                                    onDismissRequest()
                                })
                            }
                        )
                    },
                    { i, c ->
                        SegmentedDropdownMenuItem(
                            text = { Text(text = stringResource(id = R.string.jump_to_line)) },
                            index = i, count = c,
                            onClick = {
                                textEditorManager.showJumpToPositionDialog = true
                                onDismissRequest()
                            },
                            leadingIcon = { Icon(Icons.Rounded.AirlineStops, null) }
                        )
                    },
                )
                mainItems.forEachIndexed { idx, render -> render(idx, mainItems.size) }
                Spacer(modifier = Modifier.height(6.dp))
                SegmentedDropdownMenuItem(
                    text = { Text(text = stringResource(R.string.editor_theme)) },
                    index = 0, count = 2,
                    leadingIcon = { Icon(Icons.Rounded.Palette, null) },
                    trailingIcon = { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null) },
                    onClick = { page = TextEditorMenuPage.THEME }
                )
                SegmentedDropdownMenuItem(
                    text = { Text(text = stringResource(R.string.preferences)) },
                    index = 1, count = 2,
                    leadingIcon = { Icon(Icons.Rounded.Settings, null) },
                    trailingIcon = { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null) },
                    onClick = { page = TextEditorMenuPage.PREFERENCES }
                )
            }

            TextEditorMenuPage.THEME -> {
                SegmentedDropdownMenuItem(
                    text = { Text(text = stringResource(R.string.editor_theme)) },
                    index = 0, count = 1,
                    leadingIcon = { Icon(Icons.AutoMirrored.Rounded.ArrowBack, null) },
                    onClick = { page = TextEditorMenuPage.ROOT }
                )
                Spacer(modifier = Modifier.height(6.dp))
                val themeKeys = listOf(
                    "auto" to R.string.theme_auto,
                    "darcula" to R.string.theme_darcula,
                    "quietlight" to R.string.theme_quietlight,
                    "dark" to R.string.theme_vscode_dark,
                    "light" to R.string.theme_textmate_light,
                    "black_darcula" to R.string.theme_amoled_black
                )
                themeKeys.forEachIndexed { idx, (key, strRes) ->
                    SegmentedDropdownMenuItem(
                        text = { Text(text = stringResource(strRes)) },
                        index = idx, count = themeKeys.size,
                        selected = preferences.textEditorTheme == key,
                        onClick = {
                            preferences.textEditorTheme = key
                            textEditorManager.resetColorScheme(codeEditor, true)
                            onDismissRequest()
                        }
                    )
                }
            }

            TextEditorMenuPage.PREFERENCES -> {
                SegmentedDropdownMenuItem(
                    text = { Text(text = stringResource(R.string.preferences)) },
                    index = 0, count = 1,
                    leadingIcon = { Icon(Icons.AutoMirrored.Rounded.ArrowBack, null) },
                    onClick = { page = TextEditorMenuPage.ROOT }
                )
                Spacer(modifier = Modifier.height(6.dp))
                SegmentedDropdownMenuItem(
                    text = { Text(text = stringResource(R.string.use_icu_selection)) },
                    index = 0, count = 7,
                    onClick = {
                        preferences.useICULibToSelectWords =
                            (!preferences.useICULibToSelectWords).also { newValue ->
                                codeEditor.props.useICULibToSelectWords = newValue
                            }
                    },
                    leadingIcon = { Icon(Icons.Rounded.TextRotationNone, null) },
                    trailingIcon = {
                        Checkbox(
                            checked = preferences.useICULibToSelectWords,
                            onCheckedChange = {
                                preferences.useICULibToSelectWords =
                                    !preferences.useICULibToSelectWords.also { newValue ->
                                        codeEditor.props.useICULibToSelectWords = newValue
                                    }
                            }
                        )
                    }
                )
                SegmentedDropdownMenuItem(
                    text = { Text(text = stringResource(R.string.pin_numbers_line)) },
                    index = 1, count = 7,
                    onClick = {
                        preferences.pinLineNumber =
                            (!preferences.pinLineNumber).also { newValue ->
                                codeEditor.setPinLineNumber(newValue)
                            }
                    },
                    leadingIcon = { Icon(Icons.Rounded.Numbers, null) },
                    trailingIcon = {
                        Checkbox(
                            checked = preferences.pinLineNumber,
                            onCheckedChange = {
                                preferences.pinLineNumber =
                                    (!preferences.pinLineNumber).also { newValue ->
                                        codeEditor.setPinLineNumber(newValue)
                                    }
                            }
                        )
                    }
                )
                SegmentedDropdownMenuItem(
                    text = { Text(text = stringResource(R.string.auto_symbol_pair)) },
                    index = 2, count = 7,
                    onClick = {
                        preferences.symbolPairAutoCompletion =
                            (!preferences.symbolPairAutoCompletion).also { newValue ->
                                codeEditor.props.symbolPairAutoCompletion = newValue
                            }
                    },
                    leadingIcon = { Icon(Icons.Rounded.Code, null) },
                    trailingIcon = {
                        Checkbox(
                            checked = preferences.symbolPairAutoCompletion,
                            onCheckedChange = {
                                preferences.symbolPairAutoCompletion =
                                    (!preferences.symbolPairAutoCompletion).also { newValue ->
                                        codeEditor.props.symbolPairAutoCompletion = newValue
                                    }
                            }
                        )
                    }
                )
                SegmentedDropdownMenuItem(
                    text = { Text(text = stringResource(R.string.delete_empty_lines)) },
                    index = 3, count = 7,
                    onClick = {
                        preferences.deleteEmptyLineFast =
                            (!preferences.deleteEmptyLineFast).also { newValue ->
                                codeEditor.props.deleteEmptyLineFast = newValue
                            }
                    },
                    leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Backspace, null) },
                    trailingIcon = {
                        Checkbox(
                            checked = preferences.deleteEmptyLineFast,
                            onCheckedChange = {
                                preferences.deleteEmptyLineFast =
                                    (!preferences.deleteEmptyLineFast).also { newValue ->
                                        codeEditor.props.deleteEmptyLineFast = newValue
                                    }
                            }
                        )
                    }
                )
                SegmentedDropdownMenuItem(
                    text = { Text(text = stringResource(R.string.delete_tabs)) },
                    index = 4, count = 7,
                    onClick = {
                        preferences.deleteMultiSpaces =
                            (!preferences.deleteMultiSpaces).also { newValue ->
                                codeEditor.props.deleteMultiSpaces = if (newValue) -1 else 1
                            }
                    },
                    leadingIcon = { Icon(Icons.Rounded.SpaceBar, null) },
                    trailingIcon = {
                        Checkbox(
                            checked = preferences.deleteMultiSpaces,
                            onCheckedChange = {
                                preferences.deleteMultiSpaces =
                                    (!preferences.deleteMultiSpaces).also { newValue ->
                                        codeEditor.props.deleteMultiSpaces = if (newValue) -1 else 1
                                    }
                            }
                        )
                    }
                )
                SegmentedDropdownMenuItem(
                    text = { Text(text = stringResource(R.string.auto_indentation)) },
                    index = 5, count = 7,
                    onClick = {
                        preferences.autoIndent = (!preferences.autoIndent).also { newValue ->
                            codeEditor.props.autoIndent = newValue
                        }
                    },
                    leadingIcon = { Icon(Icons.AutoMirrored.Rounded.FormatIndentIncrease, null) },
                    trailingIcon = {
                        Checkbox(
                            checked = preferences.autoIndent,
                            onCheckedChange = {
                                preferences.autoIndent =
                                    (!preferences.autoIndent).also { newValue ->
                                        codeEditor.props.autoIndent = newValue
                                    }
                            }
                        )
                    }
                )
                SegmentedDropdownMenuItem(
                    text = { Text(text = stringResource(R.string.magnifier)) },
                    index = 6, count = 7,
                    onClick = {
                        preferences.enableMagnifier =
                            (!preferences.enableMagnifier).also { newValue ->
                                codeEditor.getComponent(Magnifier::class.java).isEnabled =
                                    newValue
                            }
                    },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    trailingIcon = {
                        Checkbox(
                            checked = preferences.enableMagnifier,
                            onCheckedChange = {
                                preferences.enableMagnifier =
                                    (!preferences.enableMagnifier).also { newValue ->
                                        codeEditor.getComponent(Magnifier::class.java).isEnabled =
                                            newValue
                                    }
                            }
                        )
                    }
                )
            }
        }
    }
}
