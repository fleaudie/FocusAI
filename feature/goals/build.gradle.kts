plugins {
    alias(libs.plugins.focusai.android.library.compose)
}
android {
    namespace = "com.fleaudie.focusai.feature.goals"
}
dependencies {
    implementation(project(":core:ui"))
    implementation(project(":core:model"))
    implementation(project(":domain"))
    implementation(libs.androidx.compose.icons)
}
