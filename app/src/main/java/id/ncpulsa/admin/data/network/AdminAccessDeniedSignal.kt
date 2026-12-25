package id.ncpulsa.admin.data.network

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

/** Thread-safe one-shot signal used to display the NcPulsa access-denied dialog. */
internal object AdminAccessDeniedSignal {
    // Queue events until AdminShell starts collecting; SharedFlow without replay
    // can drop an event emitted before its first subscriber is active.
    private val eventChannel = Channel<Unit>(Channel.UNLIMITED)
    val events = eventChannel.receiveAsFlow()

    fun notifyDenied() {
        eventChannel.trySend(Unit)
    }
}
