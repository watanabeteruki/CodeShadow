plugins {
    alias(libs.plugins.android.application)
    id("com.chaquo.python") version "17.0.0"
}

android {
    namespace = "jp.kit.codeshadow"
    compileSdk = 35

    defaultConfig {
        applicationId = "jp.kit.codeshadow"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        ndk {
            abiFilters += listOf("x86", "x86_64", "armeabi-v7a", "arm64-v8a")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

chaquopy {
    defaultConfig {
        version = "3.11" // アプリに組み込むPythonのバージョン

        buildPython("C:\\Users\\wattp\\AppData\\Local\\Programs\\Python\\Python311\\python.exe")

        pip {
            install("numpy")
            install("matplotlib")
        }
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}