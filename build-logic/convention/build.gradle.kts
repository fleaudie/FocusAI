plugins {
    `kotlin-dsl`
}

group = "com.fleaudie.focusai.buildlogic"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(
            org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
        )
    }
}

dependencies {
    implementation(libs.android.gradle.plugin)
    implementation(libs.kotlin.gradle.plugin)
    implementation(libs.kotlin.compose.gradle.plugin)

    implementation(libs.hilt.gradle.plugin)
    implementation(libs.ksp.gradle.plugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "focusai.android.application"

            implementationClass =
                "com.fleaudie.focusai.buildlogic.AndroidApplicationConventionPlugin"
        }

        register("androidLibrary") {
            id = "focusai.android.library"

            implementationClass =
                "com.fleaudie.focusai.buildlogic.AndroidLibraryConventionPlugin"
        }

        register("androidApplicationCompose") {
            id = "focusai.android.application.compose"

            implementationClass =
                "com.fleaudie.focusai.buildlogic.AndroidApplicationComposeConventionPlugin"
        }

        register("androidLibraryCompose") {
            id = "focusai.android.library.compose"

            implementationClass =
                "com.fleaudie.focusai.buildlogic.AndroidLibraryComposeConventionPlugin"
        }

        register("jvmLibrary") {
            id = "focusai.jvm.library"

            implementationClass =
                "com.fleaudie.focusai.buildlogic.JvmLibraryConventionPlugin"
        }

        register("androidHilt") {
            id = "focusai.android.hilt"

            implementationClass =
                "com.fleaudie.focusai.buildlogic.AndroidHiltConventionPlugin"
        }
    }
}
