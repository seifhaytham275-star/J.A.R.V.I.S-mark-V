plugins {
    id("com.android.application")
}

android {
    namespace = "app.jarvis"
    compileSdk = 35

    defaultConfig {
        applicationId = "app.jarvis"
        minSdk = 26
        targetSdk = 35
        versionCode = 6
        versionName = "6.0.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
