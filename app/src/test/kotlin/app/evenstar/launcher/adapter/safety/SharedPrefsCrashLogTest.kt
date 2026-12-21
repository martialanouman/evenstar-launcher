package app.evenstar.launcher.adapter.safety

import androidx.test.core.app.ApplicationProvider
import app.evenstar.domain.contracts.CrashLogContract
import app.evenstar.domain.safety.CrashLog
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SharedPrefsCrashLogTest : CrashLogContract() {
    override fun newLog(): CrashLog =
        SharedPrefsCrashLog(ApplicationProvider.getApplicationContext())
}
