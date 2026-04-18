/**
 * # Compose Multiplatform Configuration
 *
 * Adds JetBrains Compose Multiplatform to a KMP module — the shared UI layer
 * used by both Desktop and Android app modules.
 *
 * ## What it configures
 *
 * - **Plugins:** Compose Multiplatform, Compose Compiler, Compose Hot Reload
 * - **Common deps:** Material3, lifecycle ViewModel/runtime, Material Icons, kotlinx-collections-immutable
 * - **JVM deps:** Desktop runtime, tooling preview, Compose resources, UI, Foundation, Runtime
 *
 * ## Customization
 *
 * - **Remove Hot Reload:** Delete the `composeHotReload` plugin line.
 * - **Change Material theme:** Swap `deps.compose.material3` for your custom theme.
 */
package io.github.kmpconventions.internal.configure.feature

import io.github.kmpconventions.internal.gradle.applyPlugin
import io.github.kmpconventions.internal.gradle.deps
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.exclude
import org.gradle.kotlin.dsl.invoke
import org.jetbrains.compose.ComposePlugin
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** Applies JetBrains Compose Multiplatform with standard UI dependencies. */
internal class ComposeConfigurer(
    private val project: Project,
) {
    fun apply() {
        with(project.pluginManager) {
            applyPlugin(project.deps.plugins.composeMultiplatform)
            applyPlugin(project.deps.plugins.composeCompiler)
            applyPlugin(project.deps.plugins.composeHotReload)
        }

        project.extensions.configure<KotlinMultiplatformExtension> {
            val compose = extensions.getByName("compose") as ComposePlugin.Dependencies
            sourceSets {
                commonMain.dependencies {
                    implementation(project.deps.compose.material3)
                    implementation(project.deps.androidx.lifecycle.viewmodelCompose)
                    implementation(project.deps.androidx.lifecycle.runtimeCompose)
                    implementation(project.deps.compose.icons.core)
                    implementation(project.deps.compose.icons.extended)
                    implementation(project.deps.kotlinx.collections.immutable)
                }
                findByName("jvmMain")?.dependencies {
                    implementation(compose.desktop.currentOs) {
                        exclude("org.jetbrains.compose.material")
                    }
                    implementation(project.deps.kotlinx.coroutinesSwing)
                    implementation(project.deps.compose.components.ui.tooling.preview)
                    implementation(project.deps.compose.components.resources)
                    implementation(project.deps.compose.ui)
                    implementation(project.deps.compose.foundation)
                    implementation(project.deps.compose.runtime)
                }
            }
        }
    }
}
