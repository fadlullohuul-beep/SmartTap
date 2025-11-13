package com.smarttap.attendance

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

class NfcEventBus {
    private val _events = MutableSharedFlow<String>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val events: SharedFlow<String> = _events

    suspend fun emit(cardUid: String) {
        _events.emit(cardUid)
    }

    fun tryEmit(cardUid: String) {
        _events.tryEmit(cardUid)
    }
}




