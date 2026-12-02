package ru.tisbi.auraspa.ui

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Format {
    private val dateTime = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("ru"))
    private val money = java.text.NumberFormat.getCurrencyInstance(Locale("ru", "RU"))

    fun dateTime(millis: Long): String = dateTime.format(Date(millis))
    fun money(value: Double): String = money.format(value)
}
