package org.jellyfin.androidtv.ui.base

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import org.jellyfin.design.Tokens

fun colorScheme(): ColorScheme = ColorScheme(
	background = Color(0xFF10090C),
	onBackground = Color(0xFFFFF3E2),
	button = Color(0xD9362229),
	onButton = Color(0xFFFFF3E2),
	buttonFocused = Color(0xFF9F2637),
	onButtonFocused = Color(0xFFFFF3E2),
	buttonDisabled = Color(0x33362229),
	onButtonDisabled = Color(0xFF887880),
	buttonActive = Color(0xFF641C29),
	onButtonActive = Color(0xFFFFF3E2),
	input = Color(0xFF59404A),
	onInput = Color(0xFFEAD8C4),
	inputFocused = Color(0xFFB8444B),
	onInputFocused = Color(0xFFFFF3E2),
	selectionControl = Color(0xFF59404A),
	onSelectionControl = Color(0xFFFFF3E2),
	selectionControlActive = Color(0xFFD84B4F),
	rangeControlBackground = Color(0xFF59404A),
	rangeControlFill = Color(0xFFD84B4F),
	rangeControlKnob = Color(0xFFFFF3E2),
	seekbarBuffer = Color(0xFF9A6870),
	recording = Tokens.Color.colorRed300,
	onRecording = Tokens.Color.colorRed25,
	badge = Color(0xFF9F2637),
	onBadge = Color(0xFFFFF3E2),
	listHeader = Color(0xFFEAD5BB),
	listOverline = Color(0xFFBD9295),
	listHeadline = Color(0xFFFFF3E2),
	listCaption = Color(0xFFCCB8B6),
	listButton = Color.Transparent,
	listButtonFocused = Color(0xFF641C29),
	surface = Color(0xFF24171C),
	scrim = Tokens.Color.colorBlack.copy(alpha = 0.67f),
)

@Immutable
data class ColorScheme(
	val background: Color,
	val onBackground: Color,

	val button: Color,
	val onButton: Color,
	val buttonFocused: Color,
	val onButtonFocused: Color,
	val buttonDisabled: Color,
	val onButtonDisabled: Color,
	val buttonActive: Color,
	val onButtonActive: Color,

	val input: Color,
	val onInput: Color,
	val inputFocused: Color,
	val onInputFocused: Color,

	val selectionControl: Color,
	val onSelectionControl: Color,
	val selectionControlActive: Color,

	val rangeControlBackground: Color,
	val rangeControlFill: Color,
	val rangeControlKnob: Color,
	val seekbarBuffer: Color,

	val recording: Color,
	val onRecording: Color,

	val badge: Color,
	val onBadge: Color,

	val listHeader: Color,
	val listOverline: Color,
	val listHeadline: Color,
	val listCaption: Color,
	val listButton: Color,
	val listButtonFocused: Color,

	val surface: Color,
	val scrim: Color,
)

val LocalColorScheme = staticCompositionLocalOf { colorScheme() }
