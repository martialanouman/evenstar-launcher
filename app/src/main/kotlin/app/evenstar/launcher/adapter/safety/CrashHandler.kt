package app.evenstar.launcher.adapter.safety

import app.evenstar.domain.safety.CrashLoopDetector

/** Note chaque plantage puis laisse le handler d'origine terminer le processus. */
class CrashHandler(
    private val detector: CrashLoopDetector,
    private val previous: Thread.UncaughtExceptionHandler?
) : Thread.UncaughtExceptionHandler {
    override fun uncaughtException(thread: Thread, error: Throwable) {
        // Le journal ne doit jamais empêcher le plantage d'origine d'aller à son terme.
        runCatching { detector.recordCrash() }
        previous?.uncaughtException(thread, error)
    }

    companion object {
        fun install(detector: CrashLoopDetector) {
            Thread.setDefaultUncaughtExceptionHandler(
                CrashHandler(detector, Thread.getDefaultUncaughtExceptionHandler())
            )
        }
    }
}
