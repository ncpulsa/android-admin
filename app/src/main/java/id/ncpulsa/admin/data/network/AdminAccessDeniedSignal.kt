package id.ncpulsa.admin.data.network

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/** Thread-safe one-shot signal used to display the NcPulsa access-denied dialog. */
internal object AdminAccessDeniedSignal {
    private val mutableEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val events = mutableEvents.asSharedFlow()

    fun notifyDenied() {
        mutableEvents.tryEmit(Unit)
    }
}
