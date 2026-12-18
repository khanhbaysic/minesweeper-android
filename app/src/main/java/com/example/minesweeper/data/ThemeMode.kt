package com.example.minesweeper.data

enum class ThemeMode(val isDark: Boolean) {
    SYSTEM(false), LIGHT(false), DARK(true), IRIS(false), ROSE(false),
    COPPER(true), MINT(true), GALAXY(true), SEABED(true), WINE(true);

    fun resolved(systemDark: Boolean): ThemeMode = when {
        this != SYSTEM -> this
        systemDark -> DARK
        else -> LIGHT
    }
}
