package com.unibo.cyberopoli.ui.screens.scan.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow

class ScanViewModel : ViewModel() {
    val scannedValue = MutableStateFlow<String?>(null)

    fun setScannedValue(value: String) {
        scannedValue.value = value
    }
}
