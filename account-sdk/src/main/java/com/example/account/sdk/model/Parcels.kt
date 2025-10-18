package com.example.account.sdk.model

import android.os.Bundle
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
public data class DomainConfigParcel(
    val domain: String,
    val apiBaseUrl: String
) : Parcelable

@Parcelize
public data class DomainTokenParcel(
    val domain: String,
    val accessToken: String,
    val refreshToken: String?,
    val expiresAt: Long?
) : Parcelable

@Parcelize
public data class UserProfileParcel(
    val username: String,
    val displayName: String?,
    val avatarUrl: String?
) : Parcelable

@Parcelize
public data class SdkResultParcel(
    val status: Int, // 0 success, 1 error
    val code: String?,
    val message: String?,
    val payload: Bundle?
) : Parcelable {
    public companion object {
        public fun success(payload: Bundle? = null): SdkResultParcel = SdkResultParcel(0, null, null, payload)
        public fun error(code: String, message: String?): SdkResultParcel = SdkResultParcel(1, code, message, null)
    }
}
