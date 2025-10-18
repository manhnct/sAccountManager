package com.example.account.core.repo

import android.content.Context
import androidx.room.Room
import com.example.account.core.data.db.CoreDatabase
import com.example.account.core.data.model.*
import com.example.account.core.network.ApiClientFactory
import com.example.account.core.network.AuthApi
import com.example.account.core.network.ContactsApi
import com.example.account.core.network.LoginRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException

class CoreRepository private constructor(private val appContext: Context) {

    private val db: CoreDatabase by lazy {
        Room.databaseBuilder(appContext, CoreDatabase::class.java, "core.db").build()
    }

    suspend fun login(username: String, password: String, domain: DomainConfig): SdkResult<Unit> = withContext(Dispatchers.IO) {
        try {
            val account = db.accountDao().findByUsername(username)
            val accountId = if (account == null) {
                val now = System.currentTimeMillis()
                db.accountDao().upsert(
                    AccountEntity(
                        username = username,
                        displayName = username,
                        avatarUrl = null,
                        domains = listOf(domain),
                        createdAt = now,
                        updatedAt = now
                    )
                )
            } else account.id

            val retrofit = ApiClientFactory(
                tokenProvider = { null },
                refreshTokenAction = { null }
            ).create(domain.apiBaseUrl)

            val auth = retrofit.create(AuthApi::class.java)
            val resp = auth.login(LoginRequest(username, password))
            db.domainTokenDao().upsert(
                DomainTokenEntity(
                    accountId = accountId,
                    domain = domain.domain,
                    accessToken = resp.accessToken,
                    refreshToken = resp.refreshToken,
                    expiresAt = resp.expiresAt
                )
            )
            SdkResult.Success(Unit)
        } catch (e: HttpException) {
            if (e.code() == 401) SdkResult.Error(SdkError.UNAUTHORIZED, e.message())
            else SdkResult.Error(SdkError.NETWORK, e.message())
        } catch (t: Throwable) {
            SdkResult.Error(SdkError.UNKNOWN, t.message)
        }
    }

    suspend fun logout(username: String): SdkResult<Unit> = withContext(Dispatchers.IO) {
        try {
            val account = db.accountDao().findByUsername(username)
                ?: return@withContext SdkResult.Error(SdkError.ACCOUNT_NOT_FOUND, "Account not found")
            db.domainTokenDao().deleteForAccount(account.id)
            db.contactDao().deleteForAccount(account.id)
            db.accountDao().deleteByUsername(username)
            SdkResult.Success(Unit)
        } catch (t: Throwable) {
            SdkResult.Error(SdkError.UNKNOWN, t.message)
        }
    }

    suspend fun getToken(username: String, domain: String): SdkResult<DomainToken> = withContext(Dispatchers.IO) {
        try {
            val account = db.accountDao().findByUsername(username)
                ?: return@withContext SdkResult.Error(SdkError.ACCOUNT_NOT_FOUND, null)
            val token = db.domainTokenDao().get(account.id, domain)
                ?: return@withContext SdkResult.Error(SdkError.DOMAIN_NOT_SET, null)
            SdkResult.Success(
                DomainToken(
                    domain = domain,
                    accessToken = token.accessToken ?: return@withContext SdkResult.Error(SdkError.UNAUTHORIZED, null),
                    refreshToken = token.refreshToken,
                    expiresAt = token.expiresAt
                )
            )
        } catch (t: Throwable) {
            SdkResult.Error(SdkError.UNKNOWN, t.message)
        }
    }

    suspend fun getUserProfile(username: String): SdkResult<UserProfile> = withContext(Dispatchers.IO) {
        try {
            val account = db.accountDao().findByUsername(username)
                ?: return@withContext SdkResult.Error(SdkError.ACCOUNT_NOT_FOUND, null)
            // TODO: Fetch profile from network. For demo, return local stub.
            SdkResult.Success(
                UserProfile(
                    username = account.username,
                    displayName = account.displayName,
                    avatarUrl = account.avatarUrl
                )
            )
        } catch (t: Throwable) {
            SdkResult.Error(SdkError.UNKNOWN, t.message)
        }
    }

    suspend fun syncContacts(username: String): SdkResult<Int> = withContext(Dispatchers.IO) {
        try {
            val account = db.accountDao().findByUsername(username)
                ?: return@withContext SdkResult.Error(SdkError.ACCOUNT_NOT_FOUND, null)
            val primaryDomain = account.domains.firstOrNull()
                ?: return@withContext SdkResult.Error(SdkError.DOMAIN_NOT_SET, null)

            val retrofit = ApiClientFactory(
                tokenProvider = {
                    val token = db.domainTokenDao().get(account.id, primaryDomain.domain)
                    if (token?.accessToken != null) DomainToken(
                        primaryDomain.domain,
                        token.accessToken!!,
                        token.refreshToken,
                        token.expiresAt
                    ) else null
                },
                refreshTokenAction = {
                    // TODO: call refresh
                    null
                }
            ).create(primaryDomain.apiBaseUrl)

            val contactsApi = retrofit.create(ContactsApi::class.java)
            val resp = contactsApi.contacts("Bearer " + (db.domainTokenDao().get(account.id, primaryDomain.domain)?.accessToken ?: ""))
            val upserts = resp.items.map {
                com.example.account.core.data.model.ContactEntity(
                    accountId = account.id,
                    name = it.name,
                    phone = it.phone,
                    email = it.email,
                    avatarUrl = it.avatarUrl,
                    updatedAt = it.updatedAt
                )
            }
            db.contactDao().upsertAll(upserts)
            SdkResult.Success(upserts.size)
        } catch (e: HttpException) {
            if (e.code() == 401) SdkResult.Error(SdkError.UNAUTHORIZED, e.message())
            else SdkResult.Error(SdkError.NETWORK, e.message())
        } catch (t: Throwable) {
            SdkResult.Error(SdkError.UNKNOWN, t.message)
        }
    }

    suspend fun setActiveDomain(username: String, domain: DomainConfig): SdkResult<Unit> = withContext(Dispatchers.IO) {
        try {
            val existing = db.accountDao().findByUsername(username)
                ?: return@withContext SdkResult.Error(SdkError.ACCOUNT_NOT_FOUND, null)
            val now = System.currentTimeMillis()
            db.accountDao().upsert(
                existing.copy(
                    domains = listOf(domain),
                    updatedAt = now
                )
            )
            SdkResult.Success(Unit)
        } catch (t: Throwable) {
            SdkResult.Error(SdkError.UNKNOWN, t.message)
        }
    }

    companion object {
        @Volatile private var instance: CoreRepository? = null

        fun get(appContext: Context): CoreRepository =
            instance ?: synchronized(this) {
                instance ?: CoreRepository(appContext.applicationContext).also { instance = it }
            }
    }
}
