package com.example.insurance.victimRequestScreen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.insurance.victimRequestScreen.Requests

class RequestViewModel : ViewModel() {
    private val _requests = mutableStateListOf<Requests>()
    val requests: List<Requests> = _requests

    fun addRequest(request: Requests) {
        _requests.add(0, request) // Add to beginning to show newest first
    }

    fun clearRequests() {
        _requests.clear()
    }
}