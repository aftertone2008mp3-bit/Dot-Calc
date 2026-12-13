package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.media.AudioManager
import android.view.HapticFeedbackConstants
import android.view.SoundEffectConstants
import android.view.View
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView

class FeedbackController(
    private val context: Context,
    private val view: View,
    var hapticsEnabled: Boolean,
    var soundEnabled: Boolean
) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    fun keyTap() {
        if (hapticsEnabled) {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
        if (soundEnabled) {
            audioManager?.playSoundEffect(SoundEffectConstants.CLICK, 0.45f)
        }
    }

    fun heavyTap() {
        if (hapticsEnabled) {
            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        }
        if (soundEnabled) {
            audioManager?.playSoundEffect(SoundEffectConstants.CLICK, 0.65f)
        }
    }

    fun copyToClipboard(label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
        keyTap()
        Toast.makeText(context, "Copied: $text", Toast.LENGTH_SHORT).show()
    }
}

val LocalFeedbackController = compositionLocalOf<FeedbackController?> { null }

@Composable
fun rememberFeedbackController(
    hapticsEnabled: Boolean,
    soundEnabled: Boolean
): FeedbackController {
    val context = LocalContext.current
    val view = LocalView.current
    val controller = remember(context, view) {
        FeedbackController(context, view, hapticsEnabled, soundEnabled)
    }
    controller.hapticsEnabled = hapticsEnabled
    controller.soundEnabled = soundEnabled
    return controller
}
