plugins {
    id("com.android.application")
}

android {
    namespace = "com.iroot.tvstream"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.iroot.tvstream"
        minSdk = 23
        targetSdk = 35
        versionCode = 8
        versionName = "0.8.0"
    }
}

dependencies {
    implementation("androidx.media3:media3-exoplayer:1.11.1")
    implementation("androidx.media3:media3-exoplayer-hls:1.11.1")
    implementation("androidx.media3:media3-ui:1.11.1")
}
