import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Release signing comes from local.properties (git-ignored) or environment variables, never from this file
val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
fun signingValue(prop: String, env: String): String? = localProps.getProperty(prop) ?: System.getenv(env)
val releaseStoreFile = signingValue("datcraft.storeFile", "DATCRAFT_STORE_FILE")

android {
    namespace = "com.dawebapps.datcraft"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.dawebapps.datcraft"
        minSdk = 24
        targetSdk = 34
        versionCode = 2
        versionName = "1.0.1"
    }

    signingConfigs {
        if (releaseStoreFile != null) {
            create("release") {
                storeFile = file(releaseStoreFile)
                storePassword = signingValue("datcraft.storePassword", "DATCRAFT_STORE_PASSWORD")
                keyAlias = signingValue("datcraft.keyAlias", "DATCRAFT_KEY_ALIAS")
                keyPassword = signingValue("datcraft.keyPassword", "DATCRAFT_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            // Without a configured key the release APK is built unsigned
            if (releaseStoreFile != null) signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("androidx.webkit:webkit:1.9.0")
}
