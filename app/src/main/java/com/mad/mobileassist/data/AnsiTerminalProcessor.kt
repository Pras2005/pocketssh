package com.mad.mobileassist.data

class AnsiTerminalProcessor {
    private var carry = ""
    private val controlSequence = Regex("""\u001B\[[0-?]*[ -/]*[@-~]""")
    private val oscSequence = Regex("""\u001B\].*?(\u0007|\u001B\\)""")
    private val singleEscape = Regex("""\u001B[@-Z\\-_]""")

    fun process(chunk: String): List<String> {
        val normalized = sanitize(carry + chunk)
        if (normalized.isEmpty()) {
            carry = ""
            return emptyList()
        }

        val parts = mutableListOf<String>()
        val lineBuffer = StringBuilder()
        var index = 0

        while (index < normalized.length) {
            val ch = normalized[index]
            when (ch) {
                '\n' -> {
                    appendLine(parts, lineBuffer.toString())
                    lineBuffer.setLength(0)
                }
                '\r' -> {
                    lineBuffer.setLength(0)
                }
                else -> lineBuffer.append(ch)
            }
            index += 1
        }

        val trailing = lineBuffer.toString()
        if (shouldFlushPartial(trailing)) {
            appendLine(parts, trailing)
            carry = ""
        } else {
            carry = trailing
        }

        return parts
    }

    fun flush(): List<String> {
        if (carry.isBlank()) return emptyList()
        val remainder = carry
        carry = ""
        return listOf(remainder)
    }

    private fun sanitize(text: String): String {
        val withoutAnsi = text
            .replace(oscSequence, "")
            .replace(controlSequence, "")
            .replace(singleEscape, "")

        val out = StringBuilder()
        for (ch in withoutAnsi) {
            when {
                ch == '\b' -> if (out.isNotEmpty()) out.deleteCharAt(out.length - 1)
                ch == '\u0000' -> Unit
                ch == '\t' || ch == '\n' || ch == '\r' -> out.append(ch)
                ch.isISOControl() -> Unit
                else -> out.append(ch)
            }
        }
        return out.toString()
    }

    private fun shouldFlushPartial(text: String): Boolean {
        val trimmed = text.trimEnd()
        if (trimmed.isBlank()) return false
        return trimmed.endsWith(":") ||
            trimmed.endsWith("$") ||
            trimmed.endsWith("#") ||
            trimmed.endsWith(">") ||
            trimmed.contains("password for", ignoreCase = true)
    }

    private fun appendLine(lines: MutableList<String>, text: String) {
        if (text.isNotBlank()) {
            lines += text
        }
    }
}
