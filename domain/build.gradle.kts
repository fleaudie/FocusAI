plugins {
    alias(libs.plugins.focusai.jvm.library)
}

dependencies {
    api(libs.kotlinx.coroutines.core)
    testImplementation(libs.kotlinx.coroutines.test)
    api(project(":core:model"))

    implementation(project(":core:common"))

    testImplementation(libs.junit)
}
