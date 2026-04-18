/**
 * # Logger Configuration
 *
 * Adds a multiplatform logging API to `commonMain` using
 * [Kermit](https://kermit.touchlab.co/).
 *
 * ## What it adds
 *
 * - `co.touchlab:kermit` — common logger API for shared code
 * - default platform log writers at runtime for Android, Apple, JVM, JS, and Wasm
 *
 * ## Customization
 *
 * - Add your own logger setup in app startup when you need custom tags or writers.
 * - For unusual JVM-specific logging stacks, add extra dependencies manually in `dependencies { }`.
 */
@file:OptIn(ExperimentalKotlinGradlePluginApi::class)

package io.github.kmpconventions.internal.configure.feature

import io.github.kmpconventions.internal.gradle.deps
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** Adds Kermit to KMP modules or Android app modules. */
internal class LoggingConfigurer(
    private val project: Project,
) {
    fun applyToKmp() {
        project.extensions.configure<KotlinMultiplatformExtension> {
            sourceSets.findByName("commonMain")
                ?.dependencies {
                    implementation(project.deps.kermit)
                } ?: error("logger() requires a Kotlin Multiplatform module with commonMain")
        }
    }

    fun applyToAndroidApp() {
        project.dependencies.add("implementation", project.deps.kermit)
    }
}
