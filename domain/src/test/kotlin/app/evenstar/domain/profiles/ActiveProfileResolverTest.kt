package app.evenstar.domain.profiles

import java.time.DayOfWeek
import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.SATURDAY
import java.time.DayOfWeek.SUNDAY
import java.time.DayOfWeek.THURSDAY
import java.time.DayOfWeek.TUESDAY
import java.time.DayOfWeek.WEDNESDAY
import java.time.LocalDateTime
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Test

class ActiveProfileResolverTest {
    private fun profile(id: Long, name: String, days: Set<DayOfWeek>, start: Int, end: Int) =
        FavoriteProfile(
            id,
            name,
            days,
            LocalTime.of(start, 0),
            LocalTime.of(end, 0),
            enabled = true
        )

    private val everyDay = DayOfWeek.entries.toSet()
    private val default = profile(DEFAULT_PROFILE_ID, "Tous les jours", everyDay, 0, 0)
    private val work =
        profile(2, "Travail", setOf(MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY), 8, 18)
    private val evening = profile(3, "Soir", everyDay, 19, 2)
    private val weekend = profile(4, "Week-end", setOf(SATURDAY, SUNDAY), 0, 0)
    private val profiles = listOf(default, work, evening, weekend)

    // Lundi 21 décembre 2026.
    private fun monday(hour: Int, minute: Int = 0) = LocalDateTime.of(2026, 12, 21, hour, minute)

    private fun resolve(now: LocalDateTime, manual: ManualProfileChoice? = null) =
        ActiveProfileResolver.resolve(profiles, now, manual).name

    @Test
    fun `weekday morning picks Travail`() = assertEquals("Travail", resolve(monday(9)))

    @Test
    fun `Soir 19 00 to 02 00 active at 01 00 next day`() =
        assertEquals("Soir", resolve(monday(1).plusDays(1)))

    @Test
    fun `Week-end on Saturday`() = assertEquals("Week-end", resolve(monday(10).plusDays(5)))

    @Test
    fun `latest started slot wins when slots overlap`() =
        assertEquals("Soir", resolve(monday(20).plusDays(5)))

    @Test
    fun `no match falls back to default profile`() =
        assertEquals("Tous les jours", resolve(monday(18, 30)))

    @Test
    fun `disabled profile is skipped`() = assertEquals(
        "Tous les jours",
        ActiveProfileResolver.resolve(
            listOf(default, work.copy(enabled = false)),
            monday(9),
            null
        ).name
    )

    @Test
    fun `manual choice wins until next slot change`() {
        val choice = ActiveProfileResolver.choose(profiles, weekend.id, monday(9))

        assertEquals("Week-end", resolve(monday(17, 59), choice))
    }

    @Test
    fun `manual choice expires at next slot`() {
        val choice = ActiveProfileResolver.choose(profiles, weekend.id, monday(9))

        assertEquals("Tous les jours", resolve(monday(18), choice))
    }

    @Test
    fun `manual choice made between slots expires when the next one starts`() {
        val choice = ActiveProfileResolver.choose(profiles, weekend.id, monday(18, 30))

        assertEquals("Week-end", resolve(monday(18, 59), choice))
        assertEquals("Soir", resolve(monday(19), choice))
    }

    @Test
    fun `manual choice of a deleted profile is ignored`() =
        assertEquals("Travail", resolve(monday(9), ManualProfileChoice(99, monday(8))))
}
