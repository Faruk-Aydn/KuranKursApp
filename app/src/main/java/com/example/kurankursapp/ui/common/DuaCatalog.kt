package com.example.kurankursapp.ui.common

import java.text.Normalizer

object DuaCatalog {
    // Uygulama genelinde tek kaynaktan kullanalım – öğretmen talebine göre sabit liste
    // Sıra: Temel dualar + Fatiha + Fil'den Nâs'a tüm kısa sureler
    val DUAS: List<String> = listOf(
        "Sübhaneke",
        "Tahiyyat",
        "Salli",
        "Barik",
        "Rabbena Atina",
        "Rabbena Firli",
        "Kunut 1",
        "Kunut 2",
        "Âmentü",
        "Fatiha Suresi",
        // Kısa sureler
        "Fil Suresi",
        "Kureyş Suresi",
        "Mâûn Suresi",
        "Kevser Suresi",
        "Kâfirun Suresi",
        "Nasr Suresi",
        "Leheb Suresi",
        "İhlas Suresi",
        "Felâk Suresi",
        "Nâs Suresi"
    )

    fun normalize(input: String): String {
        val base = Normalizer.normalize(input.lowercase().trim(), Normalizer.Form.NFD)
        val noAccents = base.replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
        return noAccents.replace("\\s+".toRegex(), " ")
    }

    val NORMALIZED: Set<String> = DUAS.map { normalize(it) }.toSet()
}
