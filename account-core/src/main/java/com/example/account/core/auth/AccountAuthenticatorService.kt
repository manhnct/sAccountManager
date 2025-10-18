package com.example.account.core.auth

import android.app.Service
import android.content.Intent
import android.os.IBinder

class AccountAuthenticatorService : Service() {
    private lateinit var authenticator: CoreAccountAuthenticator

    override fun onCreate() {
        super.onCreate()
        authenticator = CoreAccountAuthenticator(this)
    }

    override fun onBind(intent: Intent): IBinder? {
        return authenticator.iBinder
    }
}
