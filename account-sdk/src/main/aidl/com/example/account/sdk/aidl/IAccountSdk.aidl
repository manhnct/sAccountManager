package com.example.account.sdk.aidl;

parcelable SdkResultParcel;
parcelable UserProfileParcel;
parcelable DomainTokenParcel;
parcelable DomainConfigParcel;

interface IAccountSdk {
    SdkResultParcel createAccount(String username, String password, DomainConfigParcel domain);
    SdkResultParcel deleteAccount(String username);
    SdkResultParcel setActiveDomain(String username, DomainConfigParcel domain);
    DomainTokenParcel getTokenForDomain(String username, String domain);
    UserProfileParcel getUserProfile(String username);
    SdkResultParcel syncContacts(String username);
    String getSdkVersion();
}
