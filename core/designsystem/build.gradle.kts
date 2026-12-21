plugins {
    alias(libs.plugins.focusai.android.library.compose)
}

android {
    namespace = "com.fleaudie.focusai.core.designsystem"
}

dependencies {
    testImplementation(libs.junit)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
