package com.fleaudie.focusai.buildlogic

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

internal fun Project.configureAndroidApplication(
    extension: ApplicationExtension,
) {
    val catalog = libs

    extension.apply {
        compileSdk {
            version = release(
                catalog.versionInt("compileSdk")
            )
        }

        defaultConfig {
            minSdk = catalog.versionInt("minSdk")
            targetSdk = catalog.versionInt("targetSdk")

            testInstrumentationRunner =
                "androidx.test.runner.AndroidJUnitRunner"
        }

        compileOptions {
            sourceCompatibility = JavaVersion.VERSION_17
            targetCompatibility = JavaVersion.VERSION_17
        }
    }

    configureAndroidKotlin()
}

internal fun Project.configureAndroidLibrary(
    extension: LibraryExtension,
) {
    val catalog = libs

    extension.apply {
        compileSdk {
            version = release(
                catalog.versionInt("compileSdk")
            )
        }

        defaultConfig {
            minSdk = catalog.versionInt("minSdk")

            testInstrumentationRunner =
                "androidx.test.runner.AndroidJUnitRunner"
        }

        compileOptions {
            sourceCompatibility = JavaVersion.VERSION_17
            targetCompatibility = JavaVersion.VERSION_17
        }
    }

    configureAndroidKotlin()
}

private fun Project.configureAndroidKotlin() {
    tasks.withType<KotlinJvmCompile>().configureEach {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }
}