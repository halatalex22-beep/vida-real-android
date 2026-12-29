package com.vidareal.game.util

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

object CurrencyFormatter {
    private val ptBr = Locale("pt", "BR")

    fun formatFullBrl(amount: Long): String {
        val sign = if (amount < 0) "-" else ""
        val nf = NumberFormat.getIntegerInstance(ptBr)
        return "${sign}R$ ${nf.format(abs(amount))}"
    }

    fun formatCompactBrl(amount: Long): String {
        val sign = if (amount < 0) "-" else ""
        val v = abs(amount).toDouble()
        return when {
            v >= 1_000_000_000.0 -> "${sign}R$ ${String.format(ptBr, "%.2fB", v / 1_000_000_000.0)}"
            v >= 1_000_000.0 -> "${sign}R$ ${String.format(ptBr, "%.2fM", v / 1_000_000.0)}"
            v >= 10_000.0 -> "${sign}R$ ${String.format(ptBr, "%.1fk", v / 1_000.0)}"
            else -> formatFullBrl(amount)
        }
    }
}
