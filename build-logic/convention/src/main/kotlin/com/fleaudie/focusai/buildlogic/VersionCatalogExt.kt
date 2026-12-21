package com.fleaudie.focusai.buildlogic

import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

internal val Project.libs: VersionCatalog
    get() = extensions
        .getByType<VersionCatalogsExtension>()
        .named("libs")

internal fun VersionCatalog.versionString(
    alias: String,
): String {
    return findVersion(alias)
        .orElseThrow {
            IllegalArgumentException(
                "Version catalog alias '$alias' was not found."
            )
        }
        .requiredVersion
}

internal fun VersionCatalog.versionInt(
    alias: String,
): Int {
    return versionString(alias).toIntOrNull()
        ?: throw IllegalArgumentException(
            "Version catalog alias '$alias' must be an integer."
        )
}
