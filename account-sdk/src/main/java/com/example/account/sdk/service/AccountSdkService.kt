package com.example.account.sdk.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Binder
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.account.core.repo.CoreRepository
import com.example.account.core.data.model.*
import com.example.account.sdk.aidl.IAccountSdk
import com.example.account.sdk.model.DomainConfigParcel
import com.example.account.sdk.model.DomainTokenParcel
import com.example.account.sdk.model.SdkResultParcel
import com.example.account.sdk.model.UserProfileParcel

class AccountSdkService : Service() {
    private val permission = "com.example.account.permission.ACCOUNT_SDK"

    override fun onCreate() {
        super.onCreate()
        startForegroundWithNotification()
    }

    override fun onBind(intent: Intent): IBinder {
        enforceCallingOrSelfPermission(permission, "Caller lacks ACCOUNT_SDK permission")
        return binder
    }

    private val binder = object : IAccountSdk.Stub() {
        override fun createAccount(username: String?, password: String?, domain: DomainConfigParcel?): SdkResultParcel {
            enforceCallingOrSelfPermission(permission, "Caller lacks ACCOUNT_SDK permission")
            if (username == null || password == null || domain == null) return SdkResultParcel.error("UNKNOWN", "Invalid args")
            val repo = CoreRepository.get(applicationContext)
            // Run synchronously by blocking since AIDL is not suspend. In real impl, consider coroutines + callback
            val result = kotlinx.coroutines.runBlocking {
                repo.login(username, password, DomainConfig(domain.domain, domain.apiBaseUrl))
            }
            return result.toParcel()
        }

        override fun deleteAccount(username: String?): SdkResultParcel {
            enforceCallingOrSelfPermission(permission, "Caller lacks ACCOUNT_SDK permission")
            if (username == null) return SdkResultParcel.error("UNKNOWN", "Invalid args")
            val repo = CoreRepository.get(applicationContext)
            val result = kotlinx.coroutines.runBlocking { repo.logout(username) }
            return result.toParcel()
        }

        override fun setActiveDomain(username: String?, domain: DomainConfigParcel?): SdkResultParcel {
            enforceCallingOrSelfPermission(permission, "Caller lacks ACCOUNT_SDK permission")
            if (username == null || domain == null) return SdkResultParcel.error("UNKNOWN", "Invalid args")
            val repo = CoreRepository.get(applicationContext)
            val result = kotlinx.coroutines.runBlocking { repo.setActiveDomain(username, DomainConfig(domain.domain, domain.apiBaseUrl)) }
            return result.toParcel()
        }

        override fun getTokenForDomain(username: String?, domain: String?): DomainTokenParcel? {
            enforceCallingOrSelfPermission(permission, "Caller lacks ACCOUNT_SDK permission")
            if (username == null || domain == null) return null
            val repo = CoreRepository.get(applicationContext)
            val result = kotlinx.coroutines.runBlocking { repo.getToken(username, domain) }
            return when (result) {
                is SdkResult.Success -> DomainTokenParcel(result.data.domain, result.data.accessToken, result.data.refreshToken, result.data.expiresAt)
                is SdkResult.Error -> null
            }
        }

        override fun getUserProfile(username: String?): UserProfileParcel? {
            enforceCallingOrSelfPermission(permission, "Caller lacks ACCOUNT_SDK permission")
            if (username == null) return null
            val repo = CoreRepository.get(applicationContext)
            val result = kotlinx.coroutines.runBlocking { repo.getUserProfile(username) }
            return when (result) {
                is SdkResult.Success -> UserProfileParcel(result.data.username, result.data.displayName, result.data.avatarUrl)
                is SdkResult.Error -> null
            }
        }

        override fun syncContacts(username: String?): SdkResultParcel {
            enforceCallingOrSelfPermission(permission, "Caller lacks ACCOUNT_SDK permission")
            if (username == null) return SdkResultParcel.error("UNKNOWN", "Invalid args")
            val repo = CoreRepository.get(applicationContext)
            val result = kotlinx.coroutines.runBlocking { repo.syncContacts(username) }
            return when (result) {
                is SdkResult.Success -> {
                    val payload = Bundle().apply { putInt("count", result.data) }
                    SdkResultParcel.success(payload)
                }
                is SdkResult.Error -> SdkResultParcel.error(result.code.code, result.message)
            }
        }

        override fun getSdkVersion(): String {
            return BuildConfig.VERSION_NAME
        }
    }

    private fun startForegroundWithNotification() {
        val channelId = "account_sdk_service"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Account SDK", NotificationManager.IMPORTANCE_LOW)
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Account SDK Service")
            .setContentText("Running")
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .build()
        startForeground(1, notification)
    }
}

private fun <T> SdkResult<T>.toParcel(): SdkResultParcel = when (this) {
    is SdkResult.Success -> SdkResultParcel.success()
    is SdkResult.Error -> SdkResultParcel.error(code.code, message)
}
