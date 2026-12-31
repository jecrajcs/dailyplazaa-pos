package com.dailyplazaa.pos.core.designsystem.components

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object PosDateFormat {
    fun formatTransactionDate(
        epochMs: Long,
        locale: Locale,
        includeTime: Boolean = true,
        lowercaseMeridiem: Boolean = false,
    ): String {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val itemYear = Calendar.getInstance().apply { timeInMillis = epochMs }.get(Calendar.YEAR)
        val isHi = locale.language.equals("hi", ignoreCase = true)
        val month = if (isHi) "MMMM" else "MMM"
        val yearPart = if (itemYear != currentYear) " yyyy" else ""
        val timePart = if (includeTime) ", hh:mm a" else ""
        val pattern = "dd $month$yearPart$timePart"
        val formatted = SimpleDateFormat(pattern, locale).format(Date(epochMs))
        return if (lowercaseMeridiem) formatted.lowercase(locale) else formatted
    }
}
