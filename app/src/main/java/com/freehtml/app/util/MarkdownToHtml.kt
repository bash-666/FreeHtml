package com.freehtml.app.util

/**
 * Conversor Markdown -> HTML pequeño y sin dependencias, suficiente para la
 * vista previa: encabezados, negrita/cursiva, código en línea y en bloque,
 * enlaces, imágenes, listas, citas, líneas horizontales y tablas simples.
 * Todo el texto se escapa antes de aplicar formato, así el HTML crudo del
 * documento no se ejecuta en la vista previa.
 */
fun markdownToHtml(markdown: String): String {
    val out = StringBuilder()
    val lines = markdown.replace("\r\n", "\n").split("\n")
    var i = 0
    var inList: String? = null // "ul" u "ol"
    var inQuote = false

    fun closeList() {
        if (inList != null) {
            out.append("</").append(inList).append(">\n")
            inList = null
        }
    }

    fun closeQuote() {
        if (inQuote) {
            out.append("</blockquote>\n")
            inQuote = false
        }
    }

    while (i < lines.size) {
        val line = lines[i]
        val trimmed = line.trim()

        // Bloque de código con ```
        if (trimmed.startsWith("```")) {
            closeList(); closeQuote()
            val code = StringBuilder()
            i++
            while (i < lines.size && !lines[i].trim().startsWith("```")) {
                code.append(lines[i]).append("\n")
                i++
            }
            i++ // salta el cierre ```
            out.append("<pre><code>").append(escapeHtml(code.toString()))
                .append("</code></pre>\n")
            continue
        }

        if (trimmed.isEmpty()) {
            closeList(); closeQuote()
            i++
            continue
        }

        // Línea horizontal
        if (trimmed.matches(Regex("^(-{3,}|\\*{3,}|_{3,})$"))) {
            closeList(); closeQuote()
            out.append("<hr>\n")
            i++
            continue
        }

        // Encabezados
        val heading = Regex("^(#{1,6})\\s+(.*)$").find(trimmed)
        if (heading != null) {
            closeList(); closeQuote()
            val level = heading.groupValues[1].length
            out.append("<h").append(level).append(">")
                .append(inline(heading.groupValues[2]))
                .append("</h").append(level).append(">\n")
            i++
            continue
        }

        // Tabla simple: fila | ... | seguida de |---|---|
        if (trimmed.startsWith("|") && i + 1 < lines.size &&
            lines[i + 1].trim().matches(Regex("^\\|[\\s:|-]+\\|$"))
        ) {
            closeList(); closeQuote()
            val header = splitTableRow(trimmed)
            out.append("<table><thead><tr>")
            header.forEach { out.append("<th>").append(inline(it)).append("</th>") }
            out.append("</tr></thead><tbody>\n")
            i += 2
            while (i < lines.size && lines[i].trim().startsWith("|")) {
                out.append("<tr>")
                splitTableRow(lines[i].trim()).forEach {
                    out.append("<td>").append(inline(it)).append("</td>")
                }
                out.append("</tr>\n")
                i++
            }
            out.append("</tbody></table>\n")
            continue
        }

        // Cita
        if (trimmed.startsWith(">")) {
            closeList()
            if (!inQuote) {
                out.append("<blockquote>\n")
                inQuote = true
            }
            out.append("<p>").append(inline(trimmed.removePrefix(">").trim()))
                .append("</p>\n")
            i++
            continue
        }
        closeQuote()

        // Listas
        val ulItem = Regex("^[-*+]\\s+(.*)$").find(trimmed)
        val olItem = Regex("^\\d+[.)]\\s+(.*)$").find(trimmed)
        if (ulItem != null || olItem != null) {
            val kind = if (ulItem != null) "ul" else "ol"
            if (inList != kind) {
                closeList()
                out.append("<").append(kind).append(">\n")
                inList = kind
            }
            val text = (ulItem ?: olItem)!!.groupValues[1]
            out.append("<li>").append(inline(text)).append("</li>\n")
            i++
            continue
        }
        closeList()

        // Párrafo: junta líneas seguidas hasta una línea vacía o bloque.
        val paragraph = StringBuilder(trimmed)
        i++
        while (i < lines.size) {
            val next = lines[i].trim()
            if (next.isEmpty() || next.startsWith("#") || next.startsWith(">") ||
                next.startsWith("```") || next.startsWith("|") ||
                Regex("^[-*+]\\s+").containsMatchIn(next) ||
                Regex("^\\d+[.)]\\s+").containsMatchIn(next)
            ) {
                break
            }
            paragraph.append(" ").append(next)
            i++
        }
        out.append("<p>").append(inline(paragraph.toString())).append("</p>\n")
    }
    closeList(); closeQuote()
    return out.toString()
}

private fun splitTableRow(row: String): List<String> =
    row.trim().removePrefix("|").removeSuffix("|")
        .split("|")
        .map { it.trim() }

/** Formato en línea: código, imágenes, enlaces, negrita, cursiva, tachado. */
private fun inline(raw: String): String {
    var text = escapeHtml(raw)

    // Código en línea primero, para no formatear su contenido.
    val codeSpans = mutableListOf<String>()
    text = Regex("`([^`]+)`").replace(text) { match ->
        codeSpans += match.groupValues[1]
        "\u0000${codeSpans.size - 1}\u0000"
    }

    // Imágenes ![alt](url)
    text = Regex("!\\[([^\\]]*)\\]\\(([^)\\s]+)\\)").replace(text) { match ->
        "<img alt=\"${match.groupValues[1]}\" src=\"${match.groupValues[2]}\">"
    }
    // Enlaces [texto](url)
    text = Regex("\\[([^\\]]+)\\]\\(([^)\\s]+)\\)").replace(text) { match ->
        "<a href=\"${match.groupValues[2]}\">${match.groupValues[1]}</a>"
    }
    // Negrita **texto** o __texto__
    text = Regex("\\*\\*([^*]+)\\*\\*").replace(text) { "<strong>${it.groupValues[1]}</strong>" }
    text = Regex("__([^_]+)__").replace(text) { "<strong>${it.groupValues[1]}</strong>" }
    // Tachado ~~texto~~
    text = Regex("~~([^~]+)~~").replace(text) { "<del>${it.groupValues[1]}</del>" }
    // Cursiva *texto* o _texto_
    text = Regex("\\*([^*]+)\\*").replace(text) { "<em>${it.groupValues[1]}</em>" }
    text = Regex("(?<![\\w])_([^_]+)_(?![\\w])").replace(text) { "<em>${it.groupValues[1]}</em>" }

    // Restaura el código en línea.
    text = Regex("\u0000(\\d+)\u0000").replace(text) { match ->
        "<code>${codeSpans[match.groupValues[1].toInt()]}</code>"
    }
    return text
}

private fun escapeHtml(value: String): String = buildString(value.length) {
    value.forEach { character ->
        when (character) {
            '&' -> append("&amp;")
            '<' -> append("&lt;")
            '>' -> append("&gt;")
            '"' -> append("&quot;")
            else -> append(character)
        }
    }
}
