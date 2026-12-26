package com.gametinder.app.core.common

import java.util.regex.Pattern

object HtmlCleaner {
    private val SCRIPT_STYLE_REGEX = Regex(
        pattern = "<(script|style)[^>]*>.*?</\\1>",
        options = setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val BR_P_REGEX = Regex(
        pattern = "<\\s*(br|/p|/div|/li|/h[1-6])\\s*/?>",
        options = setOf(RegexOption.IGNORE_CASE)
    )
    private val TAG_REGEX = Regex("<[^>]+>")
    private val WHITESPACE_REGEX = Regex("[ \\t\\x0B\\f\\r]+")
    private val MULTI_NEWLINE_REGEX = Regex("\\n{3,}")

    private val HTML_ENTITIES = mapOf(
        "&amp;" to "&",
        "&lt;" to "<",
        "&gt;" to ">",
        "&quot;" to "\"",
        "&#39;" to "'",
        "&apos;" to "'",
        "&nbsp;" to " ",
        "&mdash;" to "—",
        "&ndash;" to "–",
        "&hellip;" to "…",
        "&laquo;" to "«",
        "&raquo;" to "»",
        "&trade;" to "™",
        "&reg;" to "®",
        "&copy;" to "©"
    )

    private val NUMERIC_ENTITY = Pattern.compile("&#(x?[0-9a-fA-F]+);")

    fun clean(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        var text = raw
            .replace(SCRIPT_STYLE_REGEX, "")
            .replace(BR_P_REGEX, "\n")
            .replace(TAG_REGEX, "")

        HTML_ENTITIES.forEach { (entity, value) ->
            text = text.replace(entity, value, ignoreCase = true)
        }

        val matcher = NUMERIC_ENTITY.matcher(text)
        val sb = StringBuffer()
        while (matcher.find()) {
            val codeStr = matcher.group(1) ?: continue
            val codePoint = try {
                if (codeStr.startsWith("x", ignoreCase = true)) {
                    codeStr.substring(1).toInt(16)
                } else {
                    codeStr.toInt(10)
                }
            } catch (_: NumberFormatException) {
                null
            }
            val replacement = if (codePoint != null && codePoint in 1..0x10FFFF) {
                String(Character.toChars(codePoint))
            } else {
                ""
            }
            matcher.appendReplacement(sb, java.util.regex.Matcher.quoteReplacement(replacement))
        }
        matcher.appendTail(sb)

        return sb.toString()
            .replace(WHITESPACE_REGEX, " ")
            .lines()
            .joinToString("\n") { it.trim() }
            .replace(MULTI_NEWLINE_REGEX, "\n\n")
            .trim()
    }

    fun toShortPreview(raw: String?, maxLength: Int = 220): String {
        val cleaned = clean(raw).replace("\n", " ").replace(WHITESPACE_REGEX, " ").trim()
        if (cleaned.length <= maxLength) return cleaned
        val cut = cleaned.lastIndexOf(' ', maxLength).takeIf { it > maxLength / 2 } ?: maxLength
        return cleaned.substring(0, cut).trimEnd(',', '.', ';', ':', '-', ' ') + "…"
    }
}
