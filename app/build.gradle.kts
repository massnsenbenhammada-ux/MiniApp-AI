plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jlleitschuh.gradle.ktlint")
    id("dev.detekt")
    id("org.jetbrains.kotlinx.kover")
}

android {
    namespace = "com.massnsenbenhammada.minappai"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.massnsenbenhammada.minappai"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}

kover {
    reports {
        filters {
            includes {
                classes("com.massnsenbenhammada.minappai.core.FoundationStatus")
            }
        }
        verify {
            rule {
                minBound(80)
            }
        }
    }
}
