package app.evenstar.domain.drawer

import app.evenstar.domain.apps.InstalledApp
import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.FrenchCollation
import java.text.Normalizer

data class DrawerSection(val letter: Char, val apps: List<InstalledApp>)

data class DrawerContent(val recents: List<InstalledApp>, val sections: List<DrawerSection>)

/** Groupe les apps par lettre (« É » avec « E », chiffres et symboles dans « # » en dernier). */
class BuildDrawerSections {
    operator fun invoke(apps: List<InstalledApp>, recents: List<AppKey>): DrawerContent {
        val byKey = apps.associateBy { it.key }
        val sections = apps
            .sortedWith(compareBy(FrenchCollation.comparator) { it.label })
            .groupBy { letterOf(it.label) }
            .map { (letter, group) -> DrawerSection(letter, group) }
            .sortedBy { if (it.letter == OTHER) Char.MAX_VALUE else it.letter }
        return DrawerContent(recents.mapNotNull { byKey[it] }, sections)
    }

    private fun letterOf(label: String): Char {
        val first = Normalizer.normalize(
            label.take(1),
            Normalizer.Form.NFD
        ).firstOrNull()?.uppercaseChar()
        return if (first != null && first in 'A'..'Z') first else OTHER
    }

    private companion object {
        const val OTHER = '#'
    }
}
