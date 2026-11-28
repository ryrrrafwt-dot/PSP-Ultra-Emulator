plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.pspultra.emulator"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.pspultra.emulator"
        minSdk = 26
        targetSdk = 35

        // Build APKs that can run on 32-bit and 64-bit ARM Android devices.
        // Native PPSSPP libraries must also be supplied for both ABIs when integrated.
        ndk {
            abiFilters += listOf("armeabi-v7a", "arm64-v8a")
        }

        versionCode = 1
        versionName = "1.0"
    }
}
