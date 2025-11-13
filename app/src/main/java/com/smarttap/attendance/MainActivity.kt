package com.smarttap.attendance

import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.MifareClassic
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.smarttap.attendance.ui.AppRoot
import com.smarttap.attendance.ui.theme.SmartTapTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity(), NfcAdapter.ReaderCallback {

    private val nfcEventBus: NfcEventBus by lazy { NfcEventBus() }
    private val attendanceViewModel: com.smarttap.attendance.ui.attendance.AttendanceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableReaderMode()
        setContent {
            SmartTapTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val eventBus = remember { nfcEventBus }
                    AppRoot(
                        attendanceViewModel = attendanceViewModel,
                        nfcEventBus = eventBus
                    )
                }
            }
        }
    }

    override fun onTagDiscovered(tag: Tag?) {
        tag ?: return
        val mifare = MifareClassic.get(tag)
        val uid = tag.id?.joinToString(separator = "") {
            String.format("%02X", it)
        } ?: return
        attendanceViewModel.onCardScanned(uid)
        nfcEventBus.tryEmit(uid)
        mifare?.close()
    }

    private fun enableReaderMode() {
        val adapter = NfcAdapter.getDefaultAdapter(this) ?: return
        adapter.enableReaderMode(
            this,
            this,
            NfcAdapter.FLAG_READER_NFC_A or
                NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK,
            null
        )
    }
}

