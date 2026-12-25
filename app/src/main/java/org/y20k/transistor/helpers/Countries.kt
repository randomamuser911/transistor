package org.y20k.transistor.helpers

import java.text.Collator
import java.util.Locale

object Countries {

    data class Country(val code: String, val name: String)

    private val countries: List<Country> by lazy {
        val locale: Locale = Locale.getDefault()
        val collator: Collator = Collator.getInstance(locale)
        Locale.getISOCountries()
            .map { code ->
                val displayName: String = Locale.Builder().setRegion(code).build().getDisplayCountry(locale)
                Country(code, displayName.ifBlank { code })
            }
            .distinctBy { it.code }
            .sortedWith(Comparator { a, b -> collator.compare(a.name, b.name) })
    }

    fun all(): List<Country> = countries

    fun nameForCode(countryCode: String): String {
        if (countryCode.isBlank()) return String()
        val code: String = countryCode.trim().uppercase(Locale.ROOT)
        val displayName: String = Locale.Builder().setRegion(code).build().getDisplayCountry(Locale.getDefault())
        return displayName.ifBlank { code }
    }
}
