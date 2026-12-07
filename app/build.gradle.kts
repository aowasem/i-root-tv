plugins {
    id("com.android.application")
}

val signingStorePath = System.getenv("IROOT_TV_SIGNING_STORE_FILE")
val signingPassword = System.getenv("IROOT_TV_SIGNING_PASSWORD")
val stableSigningConfigured = !signingStorePath.isNullOrBlank() && !signingPassword.isNullOrBlank()

android {
    namespace = "com.iroot.tvstream"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.iroot.tvstream"
        minSdk = 23
        targetSdk = 35
        versionCode = 22
        versionName = "0.13.0"
        ndk {
            abiFilters += listOf("armeabi-v7a", "arm64-v8a")
        }
    }

    signingConfigs {
        if (stableSigningConfigured) {
            create("stable") {
                storeFile = file(signingStorePath!!)
                storePassword = signingPassword
                keyAlias = "iroot-tv"
                keyPassword = signingPassword
            }
        }
    }

    buildTypes {
        getByName("debug") {
            if (stableSigningConfigured) signingConfig = signingConfigs.getByName("stable")
        }
    }
}

dependencies {
    implementation("androidx.media3:media3-exoplayer:1.11.1")
    implementation("androidx.media3:media3-exoplayer-hls:1.11.1")
    implementation("androidx.media3:media3-ui:1.11.1")
    implementation("org.videolan.android:libvlc-all:3.7.8")
}
