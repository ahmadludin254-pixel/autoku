plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.autoku.app"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.autoku.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "0.1"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("org.mozilla:rhino:1.7.13")
}

android {
    signingConfigs {
        create("rilis") {
            val ks = System.getenv("KS_FILE")
            if (ks != null) {
                storeFile = file(ks)
                storePassword = System.getenv("KS_PASS")
                keyAlias = "autoku"
                keyPassword = System.getenv("KS_PASS")
            }
        }
    }
    buildTypes {
        getByName("debug") {
            if (System.getenv("KS_FILE") != null) {
                signingConfig = signingConfigs.getByName("rilis")
            }
        }
    }
}
