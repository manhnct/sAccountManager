@file:Suppress("UnstableApiUsage")

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}

allprojects {
    group = "com.example.account"
    version = "0.1.0"
}

subprojects {
    afterEvaluate {
        // Common repositories already defined in settings
    }
}
