package com.morozco.presentation.common

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

/** Puts [text] on the clipboard. Android 13+ confirms it with its own overlay. */
internal fun Context.copyToClipboard(
    label: String,
    text: String,
) {
    getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText(label, text))
}

/** Opens [url] in the browser; does nothing when no app can open it. */
internal fun Context.openUrl(url: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    } catch (_: ActivityNotFoundException) {
        // No browser installed: nothing sensible to open, so the tap does nothing.
    }
}
