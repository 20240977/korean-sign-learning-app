package com.feeling.koreansigns.core.domain

/** Gettext-style source templates allow content packs to extend UI languages without UI branches. */
object InterfaceLocalization {
    fun translate(
        text: String,
        entries: Map<String, String>,
    ): String = entries[text] ?: translateTemplate(text, entries)

    private fun translateTemplate(
        text: String,
        entries: Map<String, String>,
    ): String {
        entries.forEach { (source, target) ->
            val placeholders = Regex("\\{[a-zA-Z]+\\}").findAll(source).toList()
            if (placeholders.isNotEmpty()) {
                var offset = 0
                val expression =
                    buildString {
                        append('^')
                        placeholders.forEach { token ->
                            append(Regex.escape(source.substring(offset, token.range.first)))
                            append("(.+?)")
                            offset = token.range.last + 1
                        }
                        append(Regex.escape(source.substring(offset)))
                        append('$')
                    }
                val match = Regex(expression).matchEntire(text)
                if (match != null) {
                    var result = target
                    placeholders.forEachIndexed { index, token ->
                        val value = match.groupValues[index + 1]
                        result = result.replace(token.value, entries[value] ?: value)
                    }
                    return result
                }
            }
        }
        return text
    }
}
