package com.example.minesweeper.data

import org.json.JSONArray
import org.json.JSONObject

private const val THEME_VERSION = 1

internal fun ThemeCatalog.encodeSnapshot(): String {
    val custom = JSONArray()
    for (theme in visible.filterIsInstance<ThemeChoice.Custom>()) {
        custom.put(theme.colors.toJson().put("number", theme.number).put("name", theme.name))
    }
    val presets = JSONObject()
    val presetNames = JSONObject()
    for (theme in visible.filterIsInstance<ThemeChoice.Preset>()) {
        theme.colors?.let { presets.put(theme.id, it.toJson()) }
        theme.name?.let { presetNames.put(theme.id, it) }
    }
    return JSONObject().put("version", THEME_VERSION)
        .put("selected", selectedId)
        .put("order", JSONArray(visible.map(ThemeChoice::id)))
        .put("hidden", JSONArray(hiddenPresets.map(ThemeMode::name)))
        .put("custom", custom)
        .put("presetColors", presets)
        .put("presetNames", presetNames)
        .put("nextNumber", nextNumber)
        .toString()
}

internal fun decodeThemeSnapshot(snapshot: String?, legacyId: String?): ThemeCatalog {
    if (snapshot == null) return ThemeCatalog.defaults(legacyId)
    val json = runCatching { JSONObject(snapshot) }.getOrNull()
    if (json == null || json.opt("version") != THEME_VERSION) return ThemeCatalog.defaults()
    val custom = json.optJSONArray("custom").items<JSONObject>().mapNotNull {
        val number = it.opt("number").integer() ?: return@mapNotNull null
        val colors = it.toThemeColors() ?: return@mapNotNull null
        ThemeChoice.Custom(number, colors, it.themeName("name"))
    }
    val hidden = json.optJSONArray("hidden").items<String>().mapNotNull { id ->
        ThemeMode.entries.firstOrNull { it.name == id }
    }.toSet()
    val presets = json.optJSONObject("presetColors")
    val presetColors = ThemeMode.entries.mapNotNull { mode ->
        val colors = presets?.optJSONObject(mode.name)?.toThemeColors() ?: return@mapNotNull null
        mode to colors
    }.toMap()
    val names = json.optJSONObject("presetNames")
    val presetNames = ThemeMode.entries.mapNotNull { mode ->
        names?.themeName(mode.name)?.let { mode to it }
    }.toMap()
    return ThemeCatalog.restore(
        selectedId = json.opt("selected") as? String,
        order = json.optJSONArray("order").items<String>(),
        hidden = hidden,
        custom = custom,
        nextNumber = json.opt("nextNumber").integer() ?: 1,
        presetColors = presetColors,
        presetNames = presetNames
    )
}

private fun JSONObject.themeName(key: String): String? =
    (opt(key) as? String)?.trim()?.takeIf(String::isNotEmpty)

private fun ThemeColors.toJson() = JSONObject().put("accent", accent).put("background", background)

private fun JSONObject.toThemeColors(): ThemeColors? {
    val accent = opt("accent") as? Int ?: return null
    val background = opt("background") as? Int ?: return null
    return ThemeColors(accent, background)
}

private inline fun <reified T> JSONArray?.items(): List<T> =
    if (this == null) emptyList() else (0 until length()).mapNotNull { opt(it) as? T }

private fun Any?.integer(): Long? = when (this) {
    is Int -> toLong()
    is Long -> this
    else -> null
}
