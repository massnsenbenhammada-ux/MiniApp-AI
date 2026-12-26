import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jlleitschuh.gradle.ktlint")
    id("dev.detekt")
    id("org.jetbrains.kotlinx.kover")
}

ktlint {
    version.set("1.5.0")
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

    // Kotlin 2.5 treats the legacy kotlinOptions.jvmTarget property as a compilation error.
    // Keep Java and Kotlin bytecode aligned on JVM 17 using the typed compiler options DSL.

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.15.1")
}

tasks.withType<Test>().configureEach {
    testLogging {
        events("failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}

kover {
    reports {
        filters {
            includes {
                classes("com.massnsenbenhammada.minappai.core.FoundationStatus")
                classes(
                    "com.massnsenbenhammada.minappai.StructuralTraceBudget",
                    "com.massnsenbenhammada.minappai.StructuralTraceRecorder",
                )
            }
        }
        verify {
            rule {
                minBound(80)
            }
        }
    }
}
