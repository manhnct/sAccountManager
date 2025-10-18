package com.example.account.core.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import kotlinx.serialization.Serializable

@Serializable
data class DomainConfig(
    val domain: String,
    val apiBaseUrl: String,
)

@Entity(tableName = "accounts")
@TypeConverters(Converters::class)
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val displayName: String?,
    val avatarUrl: String?,
    val domains: List<DomainConfig>,
    val createdAt: Long,
    val updatedAt: Long,
)

@Entity(
    tableName = "domain_tokens",
    primaryKeys = ["accountId", "domain"]
)
data class DomainTokenEntity(
    val accountId: Long,
    val domain: String,
    val accessToken: String?,
    val refreshToken: String?,
    val expiresAt: Long?,
)

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: Long,
    val name: String,
    val phone: String?,
    val email: String?,
    val avatarUrl: String?,
    val updatedAt: Long,
)

class Converters {
    @TypeConverter
    fun fromDomainList(value: List<DomainConfig>): String =
        kotlinx.serialization.json.Json.encodeToString(
            kotlinx.serialization.builtins.ListSerializer(DomainConfig.serializer()),
            value
        )

    @TypeConverter
    fun toDomainList(value: String): List<DomainConfig> =
        kotlinx.serialization.json.Json.decodeFromString(
            kotlinx.serialization.builtins.ListSerializer(DomainConfig.serializer()),
            value
        )
}

sealed class SdkError(val code: String) {
    data object SDK_NOT_INSTALLED : SdkError("SDK_NOT_INSTALLED")
    data object SIGNATURE_INVALID : SdkError("SIGNATURE_INVALID")
    data object PERMISSION_DENIED : SdkError("PERMISSION_DENIED")
    data object ACCOUNT_NOT_FOUND : SdkError("ACCOUNT_NOT_FOUND")
    data object DOMAIN_NOT_SET : SdkError("DOMAIN_NOT_SET")
    data object NETWORK : SdkError("NETWORK")
    data object UNAUTHORIZED : SdkError("UNAUTHORIZED")
    data object UNKNOWN : SdkError("UNKNOWN")
}

sealed class SdkResult<out T> {
    data class Success<T>(val data: T) : SdkResult<T>()
    data class Error(val code: SdkError, val message: String? = null) : SdkResult<Nothing>()
}

@Serializable
data class DomainToken(
    val domain: String,
    val accessToken: String,
    val refreshToken: String?,
    val expiresAt: Long?,
)

@Serializable
data class UserProfile(
    val username: String,
    val displayName: String?,
    val avatarUrl: String?,
)
