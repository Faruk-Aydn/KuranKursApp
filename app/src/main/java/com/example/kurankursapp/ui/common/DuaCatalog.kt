package com.example.kurankursapp.ui.common

import java.text.Normalizer

object DuaCatalog {
    // Uygulama genelinde tek kaynaktan kullanalım (21 adet)
    val DUAS: List<String> = listOf(
        "Sübhaneke", "Tahiyyat", "Salli", "Barik", "Rabbena", "Âmentü",
        "Kunut-1", "Kunut-2", "Fil Suresi", "Kureyş Suresi", "Mâûn Suresi", "Kevser Suresi",
        "Kâfirun Suresi", "Nasr Suresi", "Leheb Suresi", "İhlas Suresi", "Felâk Suresi", "Nâs Suresi",
        "Ayet-el Kürsi", "Bakara 1-5", "Âmenerresûlü"
    )

    fun normalize(input: String): String {
        val base = Normalizer.normalize(input.lowercase().trim(), Normalizer.Form.NFD)
        val noAccents = base.replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
        return noAccents.replace("\\s+".toRegex(), " ")
    }

    val NORMALIZED: Set<String> = DUAS.map { normalize(it) }.toSet()
}
