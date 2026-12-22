package app.evenstar.domain.fakes

import app.evenstar.domain.common.AppKey
import app.evenstar.domain.pause.PauseReminderScheduler
import java.time.Instant

class RecordingPauseReminder : PauseReminderScheduler {
    val scheduled = mutableListOf<Pair<AppKey, Instant>>()

    override fun schedule(key: AppKey, at: Instant) {
        scheduled += key to at
    }
}
