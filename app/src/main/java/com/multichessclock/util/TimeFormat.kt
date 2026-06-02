package com.multichessclock.util

import kotlin.math.max

object TimeFormat {
    fun format(ms: Long, lowTimeThresholdMs: Long = 10_000L): String {
        val totalSec = max(0, ms + 999) / 1000
        val isLow = ms in 1 until lowTimeThresholdMs

        return if (isLow) {
            if (totalSec >= 60) {
                val m = totalSec / 60
                val s = totalSec % 60
                "%d:%02d".format(m, s)
            } else {
                totalSec.toString()
            }
        } else {
            val h = totalSec / 3600
            val m = (totalSec % 3600) / 60
            val s = totalSec % 60
            if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
        }
    }
}
