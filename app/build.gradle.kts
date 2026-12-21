plugins {
    alias(libs.plugins.focusai.android.application.compose)
    alias(libs.plugins.focusai.android.hilt)
}

android {
    namespace = "com.fleaudie.focusai"

    defaultConfig {
        applicationId = "com.fleaudie.focusai"

        versionCode = libs.versions.appVersionCode.get().toInt()
        versionName = libs.versions.appVersionName.get()
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }

        release {
            optimization {
                enable = true

                packageScope = setOf(
                    "androidx.**",
                    "kotlin.**",
                    "kotlinx.**"
                )
            }
        }
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(project(":feature:today"))
    implementation(project(":feature:tasks"))
    implementation(project(":feature:planner"))
    implementation(project(":feature:habits"))
    implementation(project(":feature:focus"))
    implementation(project(":feature:goals"))
    implementation(project(":feature:insights"))
    implementation(project(":feature:assistant"))
    implementation(project(":feature:settings"))
    implementation(project(":feature:onboarding"))
    implementation(libs.androidx.compose.icons)
    implementation(libs.androidx.work.runtime)
    testImplementation(libs.kotlinx.coroutines.test)
    // Core Modules
    implementation(project(":core:common"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:ui"))

    // Architecture Modules
    implementation(project(":domain"))
    implementation(project(":data"))

    // AndroidX
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    // Lifecycle
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // Coroutines
    implementation(libs.kotlinx.coroutines.android)

    // Unit Testing
    testImplementation(libs.junit)

    // Instrumentation Testing
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
