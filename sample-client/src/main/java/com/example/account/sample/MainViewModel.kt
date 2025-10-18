package com.example.account.sample

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.account.sdk.AccountSdkClient
import com.example.account.sdk.model.DomainConfigParcel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val client by lazy { AccountSdkClient(app) }

    private val _status = MutableStateFlow("Idle")
    val status = _status.asStateFlow()

    fun login(username: String, password: String, domain: DomainConfigParcel) {
        viewModelScope.launch {
            val result = client.createAccount(username, password, domain)
            _status.value = result.fold({ it.status.toString() }, { it.message ?: "error" })
        }
    }
}
