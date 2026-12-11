package cn.enaium.swing.tips.examples

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

/** Samples the system clock at second boundaries while a clock example is visible and running. */
@Composable
internal fun rememberLocalTime(running: Boolean = true): LocalTime {
    val initial = remember { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).time }
    val time by produceState(initial, running) {
        while (running) {
            val now = Clock.System.now()
            value = now.toLocalDateTime(TimeZone.currentSystemDefault()).time
            delay(1000L - now.nanosecondsOfSecond / 1_000_000)
        }
    }
    return time
}
