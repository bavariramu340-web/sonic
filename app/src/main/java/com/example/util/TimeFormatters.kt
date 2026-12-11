package com.example.util

import java.util.Locale

object TimeFormatters {
    fun formatSeconds(seconds: Int): String {
        val safe = seconds.coerceAtLeast(0)
        val hrs = safe / 3600
        val mins = (safe % 3600) / 60
        val secs = safe % 60
        return if (hrs > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hrs, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d", mins, secs)
        }
    }

    fun formatSpokenRemaining(seconds: Int): String {
        val safe = seconds.coerceAtLeast(0)
        val mins = safe / 60
        val secs = safe % 60
        return when {
            safe == 0 -> "less than a second"
            mins > 0 && secs > 0 -> "$mins minute${if (mins == 1) "" else "s"} and $secs second${if (secs == 1) "" else "s"}"
            mins > 0 -> "$mins minute${if (mins == 1) "" else "s"}"
            else -> "$secs second${if (secs == 1) "" else "s"}"
        }
    }
}
