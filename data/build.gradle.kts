plugins {
    alias(libs.plugins.focusai.android.library)
    alias(libs.plugins.focusai.android.hilt)
}

android {
    namespace = "com.fleaudie.focusai.data"
}

dependencies {
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    add("ksp", libs.androidx.room.compiler)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.retrofit.core)
    implementation(libs.okhttp.core)
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.core.ktx)
    testImplementation(libs.kotlinx.coroutines.test)
    // Project Modules
    implementation(project(":core:common"))
    implementation(project(":core:model"))
    implementation(project(":domain"))

    // Coroutines
    implementation(libs.kotlinx.coroutines.core)

    // Unit Testing
    testImplementation(libs.junit)

    // Instrumentation Testing
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
