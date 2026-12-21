plugins {
    alias(libs.plugins.focusai.android.library.compose)
}

android {
    namespace = "com.fleaudie.focusai.core.ui"
}

dependencies {
    api(project(":core:model"))
    api(libs.androidx.compose.icons)
    implementation(project(":core:designsystem"))

    testImplementation(libs.junit)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
