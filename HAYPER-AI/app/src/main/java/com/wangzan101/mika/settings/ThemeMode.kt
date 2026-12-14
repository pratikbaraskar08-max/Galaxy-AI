package com.wangzan101.mika.settings

/** 界面配色:浅色(默认),也可跟随系统或一直深色、一直浅色、一直深色。 */
enum class ThemeMode {
    System, Light, Dark;

    companion object {
        fun parse(s: String?): ThemeMode = entries.firstOrNull { it.name == s } ?: Light
    }
}
