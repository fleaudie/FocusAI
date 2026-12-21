plugins {
    alias(libs.plugins.focusai.android.library.compose)
}
android {
    namespace = "com.fleaudie.focusai.feature.settings"
}
dependencies {
    implementation(libs.androidx.activity.compose)
    implementation(project(":core:ui"))
    implementation(project(":core:model"))
    implementation(project(":domain"))
    implementation(libs.androidx.compose.icons)
}
