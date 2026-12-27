package com.example.data.style

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import com.example.ui.theme.CyberPanel
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta

data class ParsedProfileStyle(
    val backgroundColor: Color = CyberPanel,
    val backgroundOpacity: Float = 0.86f,
    val textColor: Color = CyberTextPrimary,
    val accentColor: Color = NeonCyan,
    val borderColor: Color = NeonMagenta,
    val borderWidthDp: Float = 1.5f,
    val borderRadiusDp: Float = 20f,
    val fontSizeSp: Float = 15f,
    val glowDp: Float = 12f,
    val textAlign: TextAlign = TextAlign.Start
)

data class CssThemePreset(
    val name: String,
    val css: String,
    val previewColor: Color
)

object ProfileCssParser {

    val DEFAULT_CSS = """
        .profile-card {
          background-color: #0E1228;
          background-opacity: 0.86;
          color: #F2F6FF;
          accent-color: #00F0FF;
          border-color: #00F0FF;
          border-width: 1.5px;
          border-radius: 20px;
          font-size: 15px;
          text-align: left;
          glow: 12px;
        }
    """.trimIndent()

    val presets: List<CssThemePreset> = listOf(
        CssThemePreset(
            name = "Cyan Pulse",
            previewColor = Color(0xFF00F0FF),
            css = DEFAULT_CSS
        ),
        CssThemePreset(
            name = "Magenta Haze",
            previewColor = Color(0xFFFF2A9D),
            css = """
                .profile-card {
                  background-color: #1A0826;
                  background-opacity: 0.84;
                  color: #FFEAF7;
                  accent-color: #FF2A9D;
                  border-color: #FF2A9D;
                  border-width: 2px;
                  border-radius: 24px;
                  font-size: 15px;
                  text-align: left;
                  glow: 16px;
                }
            """.trimIndent()
        ),
        CssThemePreset(
            name = "Crimson Grid",
            previewColor = Color(0xFFFF3366),
            css = """
                .profile-card {
                  background-color: #1C0812;
                  background-opacity: 0.88;
                  color: #FFF0F3;
                  accent-color: #FF3366;
                  border-color: #FF3366;
                  border-width: 2px;
                  border-radius: 12px;
                  font-size: 15px;
                  text-align: left;
                  glow: 14px;
                }
            """.trimIndent()
        ),
        CssThemePreset(
            name = "Mint Stealth",
            previewColor = Color(0xFF00FFA3),
            css = """
                .profile-card {
                  background-color: #061C18;
                  background-opacity: 0.82;
                  color: #E8FFF6;
                  accent-color: #00FFA3;
                  border-color: #00FFA3;
                  border-width: 1px;
                  border-radius: 28px;
                  font-size: 14px;
                  text-align: center;
                  glow: 10px;
                }
            """.trimIndent()
        )
    )

    private val namedColors = mapOf(
        "cyan" to Color(0xFF00F0FF),
        "aqua" to Color(0xFF00F0FF),
        "magenta" to Color(0xFFFF2A9D),
        "pink" to Color(0xFFFF59B4),
        "hotpink" to Color(0xFFFF2A9D),
        "crimson" to Color(0xFFFF3366),
        "red" to Color(0xFFFF3366),
        "mint" to Color(0xFF00FFA3),
        "green" to Color(0xFF00FFA3),
        "purple" to Color(0xFF9D4BFF),
        "violet" to Color(0xFF7B2FFF),
        "indigo" to Color(0xFF1A1F4A),
        "blue" to Color(0xFF29A8FF),
        "gold" to Color(0xFFFFC400),
        "amber" to Color(0xFFFFB800),
        "white" to Color(0xFFFFFFFF),
        "black" to Color(0xFF050610),
        "obsidian" to Color(0xFF080A18),
        "transparent" to Color.Transparent
    )

    private val DECLARATION_REGEX = Regex("""([a-zA-Z\-]+)\s*:\s*([^;}\n]+)""")

    /**
     * Safely parses a constrained subset of CSS declarations into native Compose styling.
     * Never evaluates HTML, JavaScript, or external URLs.
     */
    fun parse(rawCss: String): ParsedProfileStyle {
        var result = ParsedProfileStyle()
        // Strip comments safely
        val cleaned = rawCss.replace(Regex("""/\*.*?\*/""", RegexOption.DOT_MATCHES_ALL), "")

        DECLARATION_REGEX.findAll(cleaned).forEach { match ->
            val prop = match.groupValues[1].trim().lowercase()
            val value = match.groupValues[2].trim().lowercase()

            when (prop) {
                "background-color", "background" -> parseColor(value)?.let {
                    result = result.copy(backgroundColor = it)
                }
                "background-opacity", "opacity" -> parseNumber(value)?.let {
                    result = result.copy(backgroundOpacity = it.coerceIn(0.2f, 1.0f))
                }
                "color", "text-color" -> parseColor(value)?.let {
                    result = result.copy(textColor = it)
                }
                "accent-color", "accent" -> parseColor(value)?.let {
                    result = result.copy(accentColor = it)
                }
                "border-color" -> parseColor(value)?.let {
                    result = result.copy(borderColor = it)
                }
                "border-width" -> parseNumber(value)?.let {
                    result = result.copy(borderWidthDp = it.coerceIn(0f, 5f))
                }
                "border-radius" -> parseNumber(value)?.let {
                    result = result.copy(borderRadiusDp = it.coerceIn(0f, 36f))
                }
                "font-size" -> parseNumber(value)?.let {
                    result = result.copy(fontSizeSp = it.coerceIn(12f, 22f))
                }
                "glow", "box-shadow-blur" -> parseNumber(value)?.let {
                    result = result.copy(glowDp = it.coerceIn(0f, 24f))
                }
                "text-align" -> {
                    val align = when (value) {
                        "center" -> TextAlign.Center
                        "right", "end" -> TextAlign.End
                        else -> TextAlign.Start
                    }
                    result = result.copy(textAlign = align)
                }
            }
        }
        return result
    }

    private fun parseNumber(value: String): Float? {
        val stripped = value
            .removeSuffix("px")
            .removeSuffix("dp")
            .removeSuffix("sp")
            .trim()
        return stripped.toFloatOrNull()
    }

    private fun parseColor(raw: String): Color? {
        namedColors[raw]?.let { return it }
        val hex = raw.removePrefix("#").trim()
        return try {
            when (hex.length) {
                3 -> {
                    val r = "${hex[0]}${hex[0]}".toInt(16)
                    val g = "${hex[1]}${hex[1]}".toInt(16)
                    val b = "${hex[2]}${hex[2]}".toInt(16)
                    Color(r, g, b)
                }
                6 -> {
                    val rgb = hex.toLong(16)
                    Color(0xFF000000L or rgb)
                }
                8 -> {
                    val argb = hex.toLong(16)
                    Color(argb)
                }
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }
}
