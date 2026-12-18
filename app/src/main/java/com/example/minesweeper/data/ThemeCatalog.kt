package com.example.minesweeper.data

/** Opaque sRGB colors stored as packed ARGB integers. */
data class ThemeColors(val accent: Int, val background: Int) {
    val isOpaque: Boolean get() = (accent ushr 24) == 255 && (background ushr 24) == 255
}

sealed interface ThemeChoice {
    val id: String
    val colors: ThemeColors?
    val name: String?

    data class Preset(
        val mode: ThemeMode,
        override val colors: ThemeColors? = null,
        override val name: String? = null
    ) : ThemeChoice {
        override val id: String get() = mode.name
    }

    data class Custom(
        val number: Long,
        override val colors: ThemeColors,
        override val name: String? = null
    ) : ThemeChoice {
        override val id: String get() = "custom:$number"
    }
}

@ConsistentCopyVisibility
data class ThemeCatalog private constructor(
    val visible: List<ThemeChoice>,
    val selectedId: String,
    internal val hiddenPresets: Set<ThemeMode>,
    internal val nextNumber: Long
) {
    val selected: ThemeChoice get() = visible.first { it.id == selectedId }

    fun select(id: String): ThemeCatalog =
        if (visible.any { it.id == id }) copy(selectedId = id) else this

    private fun create(colors: ThemeColors, name: String?): ThemeCatalog {
        if (nextNumber == Long.MAX_VALUE) return this
        val theme = ThemeChoice.Custom(nextNumber, colors, name)
        return copy(visible = visible + theme, selectedId = theme.id, nextNumber = nextNumber + 1)
    }

    fun hasColorPair(colors: ThemeColors, exceptId: String?, colorsOf: (ThemeChoice) -> ThemeColors): Boolean =
        visible.any { it.id != exceptId && (it.colors ?: colorsOf(it)) == colors }

    fun save(
        id: String?,
        colors: ThemeColors,
        name: String? = null,
        colorsOf: (ThemeChoice) -> ThemeColors
    ): ThemeCatalog {
        if (id == SYSTEM_ID || !colors.isOpaque) return this
        val savedName = name?.trim()?.takeIf(String::isNotEmpty)
        if (id == null) {
            return if (hasColorPair(colors, null, colorsOf)) this else create(colors, savedName)
        }
        val index = visible.indexOfFirst { it.id == id }
        val current = visible.getOrNull(index) ?: return this
        val colorsChanged = (current.colors ?: colorsOf(current)) != colors
        if (colorsChanged && hasColorPair(colors, id, colorsOf)) return this
        if (!colorsChanged && current.name == savedName) return this
        val changed = when (current) {
            is ThemeChoice.Preset -> current.copy(colors = if (colorsChanged) colors else current.colors, name = savedName)
            is ThemeChoice.Custom -> current.copy(colors = colors, name = savedName)
        }
        val order = visible.toMutableList()
        order[index] = changed
        return copy(visible = order)
    }

    fun delete(id: String): ThemeCatalog {
        if (id == SYSTEM_ID) return this
        val theme = visible.firstOrNull { it.id == id } ?: return this
        return copy(
            visible = visible - theme,
            selectedId = if (selectedId == id) SYSTEM_ID else selectedId,
            hiddenPresets = if (theme is ThemeChoice.Preset) hiddenPresets + theme.mode else hiddenPresets
        )
    }

    fun move(id: String, destination: Int): ThemeCatalog {
        val from = visible.indexOfFirst { it.id == id }
        if (from == destination || from == -1 || destination !in visible.indices) return this
        val order = visible.toMutableList()
        val theme = order.removeAt(from)
        order.add(destination, theme)
        return copy(visible = order)
    }

    companion object {
        val SYSTEM_ID = ThemeMode.SYSTEM.name

        fun defaults(legacyId: String? = null): ThemeCatalog = restore(selectedId = legacyId)

        internal fun restore(
            selectedId: String?,
            order: List<String> = emptyList(),
            hidden: Set<ThemeMode> = emptySet(),
            custom: List<ThemeChoice.Custom> = emptyList(),
            nextNumber: Long = 1,
            presetColors: Map<ThemeMode, ThemeColors> = emptyMap(),
            presetNames: Map<ThemeMode, String> = emptyMap()
        ): ThemeCatalog {
            val hiddenPresets = hidden - ThemeMode.SYSTEM
            val usable = ThemeMode.entries.filterNot { it in hiddenPresets }.map { mode ->
                val colors = presetColors[mode]?.takeIf { mode != ThemeMode.SYSTEM && it.isOpaque }
                ThemeChoice.Preset(mode, colors, presetNames[mode]?.takeIf { mode != ThemeMode.SYSTEM })
            } +
                custom.filter { it.number in 1 until Long.MAX_VALUE && it.colors.isOpaque }
            val byId = usable.distinctBy(ThemeChoice::id).associateBy(ThemeChoice::id)
            val highestNumber = byId.values.filterIsInstance<ThemeChoice.Custom>().maxOfOrNull { it.number } ?: 0
            return ThemeCatalog(
                visible = (order + byId.keys).distinct().mapNotNull(byId::get),
                selectedId = selectedId?.takeIf(byId::containsKey) ?: SYSTEM_ID,
                hiddenPresets = hiddenPresets,
                nextNumber = maxOf(nextNumber.takeIf { it in 1 until Long.MAX_VALUE } ?: 1, highestNumber + 1)
            )
        }
    }
}
