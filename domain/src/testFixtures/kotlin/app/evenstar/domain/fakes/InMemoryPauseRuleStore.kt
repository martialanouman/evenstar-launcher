package app.evenstar.domain.fakes

import app.evenstar.domain.pause.PauseRule
import app.evenstar.domain.pause.PauseRuleStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class InMemoryPauseRuleStore(initial: List<PauseRule> = emptyList()) : PauseRuleStore {
    override val rules = MutableStateFlow(initial)

    override suspend fun set(rule: PauseRule) =
        rules.update { all -> all.filterNot { it.key == rule.key } + rule }

    override suspend fun removePackage(pkg: String) =
        rules.update { all -> all.filterNot { it.key.packageName == pkg } }
}
