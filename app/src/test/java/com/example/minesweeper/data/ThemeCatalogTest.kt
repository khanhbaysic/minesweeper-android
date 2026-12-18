package com.example.minesweeper.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class ThemeCatalogTest {
    private val colors = ThemeColors(0xFF335588.toInt(), 0xFFFFFFFF.toInt())
    private val secondColors = colors.copy(accent = 0xFF663388.toInt())
    private val thirdColors = colors.copy(accent = 0xFF008044.toInt())
    private val presetColors = colors.copy(accent = 0xFF000000.toInt())
    private val themeColors: (ThemeChoice) -> ThemeColors = { it.colors ?: presetColors }

    @Test
    fun absentSnapshotKeepsLegacySelectionAndUsesDefaultOrder() {
        val catalog = decodeThemeSnapshot(null, "DARK")
        assertEquals("DARK", catalog.selectedId)
        assertEquals(
            listOf("SYSTEM", "LIGHT", "DARK", "IRIS", "ROSE", "COPPER", "MINT", "GALAXY", "SEABED", "WINE"),
            catalog.visible.map(ThemeChoice::id)
        )
        assertEquals("SYSTEM", decodeThemeSnapshot(null, "unknown").selectedId)
    }

    @Test
    fun savedCatalogRestoresOrderSelectionAndNextNumber() {
        val first = ThemeCatalog.defaults().save(null, colors, colorsOf = themeColors)
        val second = first.save(null, secondColors, colorsOf = themeColors)
        val saved = second.delete(first.selectedId).delete("LIGHT").move(second.selectedId, 2)
        val restored = decodeThemeSnapshot(saved.encodeSnapshot(), "LIGHT")
        assertEquals(saved, restored)
        assertEquals("custom:3", restored.save(null, thirdColors, colorsOf = themeColors).selectedId)
    }

    @Test
    fun malformedEntriesLeaveUsableThemesAndRecoverMissingSelection() {
        val restored = decodeThemeSnapshot(
            """
            {
              "version": 1,
              "selected": "custom:4",
              "order": ["missing", "DARK", "custom:2", "custom:2", "LIGHT", "SYSTEM", false],
              "hidden": ["DARK", "SYSTEM", 7],
              "custom": [
                null,
                {"number": 2, "accent": -13412984, "background": -1},
                {"number": 4, "accent": "bad", "background": -1},
                {"number": 5, "accent": 16777215, "background": -1}
              ]
            }
            """.trimIndent(),
            "DARK"
        )
        assertEquals("SYSTEM", restored.selectedId)
        assertEquals(
            listOf("custom:2", "LIGHT", "SYSTEM", "IRIS", "ROSE", "COPPER", "MINT", "GALAXY", "SEABED", "WINE"),
            restored.visible.map(ThemeChoice::id)
        )
        assertEquals("custom:3", restored.save(null, secondColors, colorsOf = themeColors).selectedId)
        assertEquals(ThemeCatalog.defaults(), decodeThemeSnapshot("not JSON", "DARK"))
        assertEquals(ThemeCatalog.defaults(), decodeThemeSnapshot("""{"version":99}""", "DARK"))
    }

    @Test
    fun catalogOperationsKeepSelectionByIdAndProtectSystem() {
        val created = ThemeCatalog.defaults().save(null, colors, colorsOf = themeColors)
        val moved = created.move(created.selectedId, 2).move("SYSTEM", 3)
        assertEquals(listOf("LIGHT", "custom:1", "DARK", "SYSTEM"), moved.visible.take(4).map(ThemeChoice::id))
        assertEquals(created.selected, moved.selected)
        assertEquals("custom:1", moved.delete("DARK").selectedId)
        assertEquals("SYSTEM", moved.delete("custom:1").selectedId)
        assertEquals("IRIS", moved.select("IRIS").selectedId)
        assertSame(moved, moved.select("missing"))
        assertSame(moved, moved.delete("SYSTEM"))
    }

    @Test
    fun editedPresetAndCustomSlotKeepTheirIdsOrderAndSelectionAcrossRestart() {
        val original = ThemeCatalog.defaults().save(null, colors, colorsOf = themeColors)
        val edited = original.save("DARK", secondColors, colorsOf = themeColors)
            .save(original.selectedId, thirdColors, colorsOf = themeColors)
        assertEquals(original.selectedId, edited.selectedId)
        assertEquals(original.visible.map(ThemeChoice::id), edited.visible.map(ThemeChoice::id))
        assertEquals(secondColors, edited.visible.first { it.id == "DARK" }.colors)
        assertEquals(thirdColors, edited.selected.colors)
        assertEquals(edited, decodeThemeSnapshot(edited.encodeSnapshot(), null))
    }

    @Test
    fun saveRejectsDuplicatePairsUnchangedSlotsAndSystemEdits() {
        val catalog = ThemeCatalog.defaults().save(null, colors, colorsOf = themeColors)
        assertSame(catalog, catalog.save(null, colors, colorsOf = themeColors))
        assertSame(catalog, catalog.save(null, presetColors, colorsOf = themeColors))
        assertSame(catalog, catalog.save("DARK", colors, colorsOf = themeColors))
        assertSame(catalog, catalog.save(catalog.selectedId, colors, colorsOf = themeColors))
        assertSame(catalog, catalog.save("SYSTEM", secondColors, colorsOf = themeColors))
    }

    @Test
    fun matchingAccentAndBackgroundCanBeSavedAndRestored() {
        val matching = colors.copy(background = colors.accent)
        val catalog = ThemeCatalog.defaults().save(null, matching, colorsOf = themeColors)
        assertEquals(matching, catalog.selected.colors)
        assertEquals(catalog, decodeThemeSnapshot(catalog.encodeSnapshot(), null))
    }

    @Test
    fun presetRenameKeepsBuiltInColorsAndSurvivesRestart() {
        val catalog = ThemeCatalog.defaults("DARK")
        val renamed = catalog.save("SEABED", presetColors, "  Deep Sea  ", themeColors)
        val preset = renamed.visible.first { it.id == "SEABED" }
        assertEquals("Deep Sea", preset.name)
        assertEquals(null, preset.colors)
        assertEquals(catalog.selectedId, renamed.selectedId)
        assertEquals(catalog.visible.map(ThemeChoice::id), renamed.visible.map(ThemeChoice::id))
        assertEquals(renamed, decodeThemeSnapshot(renamed.encodeSnapshot(), null))
        assertEquals(catalog, renamed.save("SEABED", presetColors, colorsOf = themeColors))
    }

    @Test
    fun customSlotStoresItsNameAndKeepsItsIdWhenRenamed() {
        val created = ThemeCatalog.defaults().save(null, colors, "New Theme", themeColors)
        assertEquals("New Theme", created.selected.name)
        val renamed = created.save(created.selectedId, colors, "Copper Night", themeColors)
        assertEquals(created.selectedId, renamed.selectedId)
        assertEquals(colors, renamed.selected.colors)
        assertEquals("Copper Night", decodeThemeSnapshot(renamed.encodeSnapshot(), null).selected.name)
        assertSame(renamed, renamed.save("SYSTEM", presetColors, "Device", themeColors))
    }
}
