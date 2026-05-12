package com.security.deviceintegrity

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.security.deviceintegrity.engine.RiskEngine
import com.security.deviceintegrity.model.RiskResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

sealed class ScanState {
    object Idle : ScanState()
    object Scanning : ScanState()
    data class Completed(val score: Int, val results: List<RiskResult>) : ScanState()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val riskEngine by lazy { RiskEngine(application) }

    private val _scanState = MutableLiveData<ScanState>(ScanState.Idle)
    val scanState: LiveData<ScanState> = _scanState

    fun performScan() {
        if (_scanState.value == ScanState.Scanning) return

        _scanState.value = ScanState.Scanning

        viewModelScope.launch(Dispatchers.IO) {
            // Artificial delay for smooth scan animation effect
            delay(1500)
            
            // Execute the intensive scanning logic
            val (score, results) = riskEngine.evaluateDevice()
            
            // Post the result back to the main thread
            _scanState.postValue(ScanState.Completed(score, results))
        }
    }
}
