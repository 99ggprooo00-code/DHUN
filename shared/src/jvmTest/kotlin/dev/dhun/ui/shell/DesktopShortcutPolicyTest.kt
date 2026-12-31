package dev.dhun.ui.shell

import androidx.compose.ui.input.key.Key
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DesktopShortcutPolicyTest {

    @Test
    fun `Space toggles playback only for an unmodified key down outside text inputs`() {
        assertTrue(
            DesktopShortcutPolicy.shouldTogglePlaybackOnSpace(
                isDesktop = true,
                isKeyDown = true,
                isSpace = true,
                controlPressed = false,
                textInputFocused = false,
            ),
        )

        val suppressedCases = listOf(
            // Preserve mobile behavior and keyboard typing/selection.
            listOf(false, true, true, false, false),
            listOf(true, false, true, false, false),
            listOf(true, true, false, false, false),
            listOf(true, true, true, true, false),
            listOf(true, true, true, false, true),
        )
        suppressedCases.forEach { (desktop, keyDown, space, control, textFocus) ->
            assertFalse(
                DesktopShortcutPolicy.shouldTogglePlaybackOnSpace(
                    isDesktop = desktop,
                    isKeyDown = keyDown,
                    isSpace = space,
                    controlPressed = control,
                    textInputFocused = textFocus,
                ),
            )
        }
    }

    @Test
    fun `resolvePreviewShortcut maps global desktop controls and protects text entry`() {
        fun preview(
            key: Key,
            codePoint: Int = 0,
            isDesktop: Boolean = true,
            isKeyDown: Boolean = true,
            ctrl: Boolean = false,
            alt: Boolean = false,
            meta: Boolean = false,
            shift: Boolean = false,
            textFocused: Boolean = false,
        ) = DesktopShortcutPolicy.resolvePreviewShortcut(
            isDesktop = isDesktop,
            isKeyDown = isKeyDown,
            key = key,
            utf16CodePoint = codePoint,
            ctrlPressed = ctrl,
            altPressed = alt,
            metaPressed = meta,
            shiftPressed = shift,
            textInputFocused = textFocused,
        )

        assertEquals(DesktopShortcutAction.TOGGLE_PLAY, preview(Key.Spacebar))
        assertEquals(DesktopShortcutAction.TOGGLE_MUTE, preview(Key.M))
        assertEquals(DesktopShortcutAction.NEXT_TRACK, preview(Key.N))
        assertEquals(DesktopShortcutAction.PREVIOUS_TRACK, preview(Key.P))
        assertEquals(DesktopShortcutAction.TOGGLE_SHUFFLE, preview(Key.S))
        assertEquals(DesktopShortcutAction.CYCLE_REPEAT, preview(Key.R))
        assertEquals(DesktopShortcutAction.TOGGLE_LYRICS, preview(Key.L))
        assertEquals(DesktopShortcutAction.TOGGLE_FULL_PLAYER, preview(Key.F))
        assertEquals(DesktopShortcutAction.TOGGLE_SHORTCUTS_DIALOG, preview(Key.F1))
        assertEquals(DesktopShortcutAction.TOGGLE_SHORTCUTS_DIALOG, preview(Key.Slash, shift = true))
        assertEquals(DesktopShortcutAction.TOGGLE_SHORTCUTS_DIALOG, preview(Key.Unknown, codePoint = '?'.code))
        assertEquals(DesktopShortcutAction.FOCUS_SEARCH, preview(Key.F, ctrl = true))

        // Typing into a search/playlist field suppresses single-key shortcuts, while Ctrl+F still focuses search.
        listOf(Key.Spacebar, Key.M, Key.N, Key.P, Key.S, Key.R, Key.L, Key.F, Key.F1).forEach { key ->
            assertNull(preview(key, textFocused = true), "Expected $key suppressed while typing")
        }
        assertNull(preview(Key.Slash, shift = true, textFocused = true))
        assertEquals(DesktopShortcutAction.FOCUS_SEARCH, preview(Key.F, ctrl = true, textFocused = true))

        // Non-desktop, key-up, and alt/meta combos stay unassigned.
        assertNull(preview(Key.M, isDesktop = false))
        assertNull(preview(Key.M, isKeyDown = false))
        assertNull(preview(Key.M, alt = true))
        assertNull(preview(Key.M, meta = true))
        assertNull(preview(Key.S, ctrl = true))
    }

    @Test
    fun `resolveBubbleShortcut handles seek, track skip, volume, and Escape without stealing text cursor arrows`() {
        fun bubble(
            key: Key,
            isDesktop: Boolean = true,
            isKeyDown: Boolean = true,
            ctrl: Boolean = false,
            alt: Boolean = false,
            meta: Boolean = false,
            textFocused: Boolean = false,
        ) = DesktopShortcutPolicy.resolveBubbleShortcut(
            isDesktop = isDesktop,
            isKeyDown = isKeyDown,
            key = key,
            ctrlPressed = ctrl,
            altPressed = alt,
            metaPressed = meta,
            textInputFocused = textFocused,
        )

        assertEquals(DesktopShortcutAction.SEEK_BACK, bubble(Key.DirectionLeft))
        assertEquals(DesktopShortcutAction.SEEK_FORWARD, bubble(Key.DirectionRight))
        assertEquals(DesktopShortcutAction.PREVIOUS_TRACK, bubble(Key.DirectionLeft, ctrl = true))
        assertEquals(DesktopShortcutAction.NEXT_TRACK, bubble(Key.DirectionRight, ctrl = true))
        assertEquals(DesktopShortcutAction.VOLUME_UP, bubble(Key.DirectionUp))
        assertEquals(DesktopShortcutAction.VOLUME_DOWN, bubble(Key.DirectionDown))
        assertEquals(DesktopShortcutAction.NAVIGATE_BACK, bubble(Key.Escape))

        // Arrows stay free for caret/list movement inside focused text fields; unconsumed Escape still navigates back.
        assertNull(bubble(Key.DirectionLeft, textFocused = true))
        assertNull(bubble(Key.DirectionRight, textFocused = true))
        assertNull(bubble(Key.DirectionUp, textFocused = true))
        assertNull(bubble(Key.DirectionDown, textFocused = true))
        assertEquals(DesktopShortcutAction.NAVIGATE_BACK, bubble(Key.Escape, textFocused = true))
        assertNull(bubble(Key.Escape, isDesktop = false))
    }
}
