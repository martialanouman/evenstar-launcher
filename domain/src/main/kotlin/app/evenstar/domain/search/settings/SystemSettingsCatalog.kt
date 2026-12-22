package app.evenstar.domain.search.settings

fun interface SystemSettingsCatalog {
    fun entries(): List<SystemSettingEntry>
}
