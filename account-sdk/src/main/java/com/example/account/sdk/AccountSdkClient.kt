package com.example.account.sdk

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.IBinder
import android.os.RemoteException
import com.example.account.sdk.aidl.IAccountSdk
import com.example.account.sdk.model.DomainConfigParcel
import com.example.account.sdk.model.DomainTokenParcel
import com.example.account.sdk.model.SdkResultParcel
import com.example.account.sdk.model.UserProfileParcel
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

public class AccountSdkClient(private val context: Context, private val sdkPackage: String = "com.example.account.sdk") {
    private val mutex = Mutex()
    @Volatile private var service: IAccountSdk? = null

    public suspend fun createAccount(username: String, password: String, domain: DomainConfigParcel): Result<SdkResultParcel> = runCatching {
        ensureBound()
        service!!.createAccount(username, password, domain)
    }

    public suspend fun deleteAccount(username: String): Result<SdkResultParcel> = runCatching {
        ensureBound(); service!!.deleteAccount(username)
    }

    public suspend fun setActiveDomain(username: String, domain: DomainConfigParcel): Result<SdkResultParcel> = runCatching {
        ensureBound(); service!!.setActiveDomain(username, domain)
    }

    public suspend fun getTokenForDomain(username: String, domain: String): Result<DomainTokenParcel?> = runCatching {
        ensureBound(); service!!.getTokenForDomain(username, domain)
    }

    public suspend fun getUserProfile(username: String): Result<UserProfileParcel?> = runCatching {
        ensureBound(); service!!.getUserProfile(username)
    }

    public suspend fun syncContacts(username: String): Result<SdkResultParcel> = runCatching {
        ensureBound(); service!!.syncContacts(username)
    }

    public suspend fun getSdkVersion(): Result<String> = runCatching {
        ensureBound(); service!!.sdkVersion
    }

    private suspend fun ensureBound() {
        if (service != null) return
        mutex.withLock {
            if (service != null) return
            val intent = Intent("com.example.account.sdk.BIND").apply {
                `package` = sdkPackage
            }
            val pm = context.packageManager
            val resolve = pm.resolveService(intent, PackageManager.ResolveInfoFlags.of(0))
            if (resolve == null) throw SdkNotInstalledException()
            bindService(intent)
        }
    }

    private suspend fun bindService(intent: Intent) {
        suspendCancellableCoroutine { cont ->
            val conn = object : ServiceConnection {
                override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                    service = IAccountSdk.Stub.asInterface(binder)
                    if (!cont.isCompleted) cont.resume(Unit)
                }
                override fun onServiceDisconnected(name: ComponentName?) {
                    service = null
                }
            }
            val ok = context.bindService(intent, conn, Context.BIND_AUTO_CREATE)
            if (!ok) {
                cont.resumeWithException(SdkNotInstalledException())
                return@suspendCancellableCoroutine
            }
            cont.invokeOnCancellation { context.unbindService(conn) }
        }
    }
}

public class SdkNotInstalledException : RemoteException("SDK_NOT_INSTALLED")
