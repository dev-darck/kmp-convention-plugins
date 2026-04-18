/**
 * # Project Extensions — Internal Utilities
 *
 * Low-level helpers used by the internal convention wiring. You normally won't call
 * these directly — they exist to keep the rest of the build-logic clean.
 *
 * - [deps] — type-safe access to `libs.versions.toml` inside convention plugins.
 * - [applyPlugin] / [plugin] — apply a plugin by its version-catalog reference.
 * - [intProperty] — read an integer from `gradle.properties`.
 */
package io.github.kmpconventions.internal.gradle

import org.gradle.accessors.dm.LibrariesForLibs
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.plugins.PluginManager
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.the
import org.gradle.plugin.use.PluginDependency
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

/**
 * Type-safe accessor for `gradle/libs.versions.toml`.
 *
 * Works around [Gradle #15383](https://github.com/gradle/gradle/issues/15383)
 * which prevents direct catalog access in precompiled script plugins.
 */
internal val Project.deps: LibrariesForLibs
    get() =
        if (project.name != "gradle-kotlin-dsl-accessors") {
            the()
        } else {
            error("VersionCatalog can't work without gradle-kotlin-dsl-accessors")
        }

/** Applies a Gradle plugin using its version-catalog [Provider] reference. */
internal fun PluginManager.applyPlugin(provider: Provider<PluginDependency>) =
    apply(provider.plugin)

/** Extracts the plugin ID string from a version-catalog [Provider]. */
internal val Provider<PluginDependency>.plugin: String
    get() = get().pluginId

/**
 * Reads an integer property from `gradle.properties`.
 *
 * @throws IllegalStateException if the property is missing or not a valid integer.
 */
internal fun Project.intProperty(key: String): Int =
    findProperty(key)?.toString()?.toIntOrNull()
        ?: error("Missing integer property '$key' in gradle.properties")

/** Reads an integer property from `gradle.properties`, returning null when absent or invalid. */
internal fun Project.intPropertyOrNull(key: String): Int? =
    findProperty(key)?.toString()?.trim()?.toIntOrNull()

/** Reads a string property from `gradle.properties`, returning null for blank values. */
internal fun Project.stringProperty(key: String): String? =
    findProperty(key)?.toString()?.trim()?.takeIf(String::isNotEmpty)

/** Reads a boolean property from `gradle.properties`, returning null when absent. */
internal fun Project.booleanProperty(key: String): Boolean? =
    stringProperty(key)?.toBooleanStrictOrNull()

/** Reads a comma-separated property from `gradle.properties`. */
internal fun Project.csvProperty(key: String): List<String> =
    stringProperty(key)
        ?.split(',')
        ?.map(String::trim)
        ?.filter(String::isNotEmpty)
        .orEmpty()

/** Reads a root-project extra property as a string. */
internal fun Project.stringExtra(key: String): String? =
    rootProject.extensions.extraProperties
        .takeIf { it.has(key) }
        ?.get(key)
        ?.toString()
        ?.trim()
        ?.takeIf(String::isNotEmpty)

/** Reads a root-project extra property as an integer when possible. */
internal fun Project.intExtra(key: String): Int? =
    stringExtra(key)?.toIntOrNull()

/** Reads the shared JVM toolchain level used by convention-managed Kotlin/JVM and Java compilation. */
internal fun Project.jvmToolchainVersion(): Int =
    intPropertyOrNull("convention.jvm.toolchain") ?: 21

/** Resolves the shared Java compatibility level from [jvmToolchainVersion]. */
internal fun Project.jvmJavaVersion(): JavaVersion =
    JavaVersion.toVersion(jvmToolchainVersion())

/** Aligns every JVM Kotlin compile task in the project with the selected JVM level. */
internal fun Project.configureKotlinJvmTarget(version: Int = jvmToolchainVersion()) {
    val jvmTarget = JvmTarget.fromTarget(version.toString())
    tasks.withType(KotlinJvmCompile::class.java).configureEach {
        compilerOptions.jvmTarget.set(jvmTarget)
    }
}
