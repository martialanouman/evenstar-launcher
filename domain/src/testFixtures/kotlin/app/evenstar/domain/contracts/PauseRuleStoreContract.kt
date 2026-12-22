package app.evenstar.domain.contracts

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.common.UserProfileKind
import app.evenstar.domain.pause.PauseRule
import app.evenstar.domain.pause.PauseRuleStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/** Contrat de [PauseRuleStore], exécuté contre le fake et contre Room. */
abstract class PauseRuleStoreContract {
    protected abstract fun newStore(): PauseRuleStore

    private val a = AppKey("pkg.a", "Main", UserProfileKind.PERSONAL)
    private val aWork = a.copy(profile = UserProfileKind.WORK)
    private val b = AppKey("pkg.b", "Main", UserProfileKind.PERSONAL)

    @Test
    fun `set rule is listed`() = runTest {
        val store = newStore()
        store.set(PauseRule(a, active = true))

        assertEquals(listOf(PauseRule(a, active = true)), store.rules.first())
    }

    @Test
    fun `setting the same app replaces its rule`() = runTest {
        val store = newStore()
        store.set(PauseRule(a, active = true))
        store.set(PauseRule(a, active = false))

        assertEquals(listOf(PauseRule(a, active = false)), store.rules.first())
    }

    @Test
    fun `removePackage removes the rule in all profiles`() = runTest {
        val store = newStore()
        store.set(PauseRule(a, active = true))
        store.set(PauseRule(aWork, active = true))
        store.set(PauseRule(b, active = true))

        store.removePackage("pkg.a")

        assertEquals(listOf(PauseRule(b, active = true)), store.rules.first())
    }
}
