package dev.dhun.ui.shell

import androidx.compose.ui.input.key.Key

/** Actions triggered by desktop hardware keyboard shortcuts. */
internal enum class DesktopShortcutAction {
    TOGGLE_PLAY,
    SEEK_BACK,
    SEEK_FORWARD,
    PREVIOUS_TRACK,
    NEXT_TRACK,
    VOLUME_UP,
    VOLUME_DOWN,
    TOGGLE_MUTE,
    TOGGLE_SHUFFLE,
    CYCLE_REPEAT,
    TOGGLE_LYRICS,
    TOGGLE_FULL_PLAYER,
    FOCUS_SEARCH,
    NAVIGATE_BACK,
    TOGGLE_SHORTCUTS_DIALOG,
}

/** Pure policy governing global desktop keyboard shortcuts in [DhunAppShell]. */
internal object DesktopShortcutPolicy {

    const val VOLUME_STEP: Float = 0.05f

    fun shouldTogglePlaybackOnSpace(
        isDesktop: Boolean,
        isKeyDown: Boolean,
        isSpace: Boolean,
        controlPressed: Boolean,
        textInputFocused: Boolean,
    ): Boolean =
        isDesktop && isKeyDown && isSpace && !controlPressed && !textInputFocused

    /**
     * Capture-phase (`onPreviewKeyEvent`) shortcuts: handled before focused
     * non-text controls so global commands (Space, letter shortcuts, Ctrl+F,
     * `?`/`F1`) work reliably without stealing text entry while typing.
     */
    fun resolvePreviewShortcut(
        isDesktop: Boolean,
        isKeyDown: Boolean,
        key: Key,
        utf16CodePoint: Int,
        ctrlPressed: Boolean,
        altPressed: Boolean,
        metaPressed: Boolean,
        shiftPressed: Boolean,
        textInputFocused: Boolean,
    ): DesktopShortcutAction? {
        if (!isDesktop || !isKeyDown || altPressed || metaPressed) return null

        if (ctrlPressed && !shiftPressed && key == Key.F) {
            return DesktopShortcutAction.FOCUS_SEARCH
        }
        if (textInputFocused) return null
        if (ctrlPressed) return null

        return when {
            key == Key.Spacebar -> DesktopShortcutAction.TOGGLE_PLAY
            key == Key.F1 ||
                (key == Key.Slash && shiftPressed) ||
                utf16CodePoint == '?'.code -> DesktopShortcutAction.TOGGLE_SHORTCUTS_DIALOG
            key == Key.M -> DesktopShortcutAction.TOGGLE_MUTE
            key == Key.N -> DesktopShortcutAction.NEXT_TRACK
            key == Key.P -> DesktopShortcutAction.PREVIOUS_TRACK
            key == Key.S -> DesktopShortcutAction.TOGGLE_SHUFFLE
            key == Key.R -> DesktopShortcutAction.CYCLE_REPEAT
            key == Key.L -> DesktopShortcutAction.TOGGLE_LYRICS
            key == Key.F -> DesktopShortcutAction.TOGGLE_FULL_PLAYER
            else -> null
        }
    }

    /**
     * Bubble-phase (`onKeyEvent`) shortcuts: child sliders, lists, lyrics,
     * and text fields get first priority on arrows and Escape; unconsumed
     * presses bubble up here.
     */
    fun resolveBubbleShortcut(
        isDesktop: Boolean,
        isKeyDown: Boolean,
        key: Key,
        ctrlPressed: Boolean,
        altPressed: Boolean,
        metaPressed: Boolean,
        textInputFocused: Boolean,
    ): DesktopShortcutAction? {
        if (!isDesktop || !isKeyDown || altPressed || metaPressed) return null

        if (!ctrlPressed && key == Key.Escape) {
            return DesktopShortcutAction.NAVIGATE_BACK
        }
        if (textInputFocused) return null

        return when {
            ctrlPressed && key == Key.DirectionLeft -> DesktopShortcutAction.PREVIOUS_TRACK
            ctrlPressed && key == Key.DirectionRight -> DesktopShortcutAction.NEXT_TRACK
            !ctrlPressed && key == Key.DirectionLeft -> DesktopShortcutAction.SEEK_BACK
            !ctrlPressed && key == Key.DirectionRight -> DesktopShortcutAction.SEEK_FORWARD
            !ctrlPressed && key == Key.DirectionUp -> DesktopShortcutAction.VOLUME_UP
            !ctrlPressed && key == Key.DirectionDown -> DesktopShortcutAction.VOLUME_DOWN
            else -> null
        }
    }
}
