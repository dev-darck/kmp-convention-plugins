/**
 * # Compose Resources Configuration
 *
 * Enables the JetBrains Compose Resources system — type-safe access to images,
 * fonts, strings, and other assets via a generated `Res` object.
 *
 * ## Usage
 *
 * Place resources in `src/commonMain/composeResources/` and access them via `Res`.
 *
 * ## Customization
 *
 * - **Custom package:** Set `packageOfResClass` in the `ResourcesExtension` block.
 * - **Conditional generation:** Change to `ResourceClassGeneration.Auto`.
 */
package io.github.kmpconventions.internal.configure.feature

import io.github.kmpconventions.internal.gradle.deps
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.compose.ComposeExtension
import org.jetbrains.compose.resources.ResourcesExtension
import org.jetbrains.compose.resources.ResourcesExtension.ResourceClassGeneration
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** Enables Compose resource generation and adds the resources runtime dependency. */
internal class ComposeResourcesConfigurer(
    private val project: Project,
) {
    fun apply() {
        val compose = project.extensions.getByName("compose") as ComposeExtension
        compose.extensions.configure<ResourcesExtension> {
            generateResClass = ResourceClassGeneration.Always
        }

        project.extensions.configure<KotlinMultiplatformExtension> {
            sourceSets.jvmMain.dependencies {
                implementation(project.deps.compose.components.resources)
            }
        }
    }
}
