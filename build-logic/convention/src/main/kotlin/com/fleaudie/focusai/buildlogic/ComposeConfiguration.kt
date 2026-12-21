package com.fleaudie.focusai.buildlogic

import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

internal fun Project.configureComposeDependencies() {
    val catalog = libs

    dependencies {
        add("implementation", catalog.findLibrary("androidx-compose-foundation").get())
        add("implementation", catalog.findLibrary("androidx-compose-animation").get())

        add(
            "implementation",
            platform(
                catalog.findLibrary("androidx-compose-bom").get()
            )
        )

        add(
            "implementation",
            catalog.findLibrary("androidx-compose-ui").get()
        )

        add(
            "implementation",
            catalog.findLibrary("androidx-compose-ui-graphics").get()
        )

        add(
            "implementation",
            catalog.findLibrary(
                "androidx-compose-ui-tooling-preview"
            ).get()
        )

        add(
            "implementation",
            catalog.findLibrary("androidx-compose-material3").get()
        )

        add(
            "debugImplementation",
            catalog.findLibrary("androidx-compose-ui-tooling").get()
        )

        add(
            "androidTestImplementation",
            platform(
                catalog.findLibrary("androidx-compose-bom").get()
            )
        )

        add(
            "androidTestImplementation",
            catalog.findLibrary(
                "androidx-compose-ui-test-junit4"
            ).get()
        )

        add(
            "debugImplementation",
            catalog.findLibrary(
                "androidx-compose-ui-test-manifest"
            ).get()
        )
    }
}
