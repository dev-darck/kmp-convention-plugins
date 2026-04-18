/**
 * # Detekt + ktlint Configuration
 *
 * Applies Detekt static analysis with ktlint code-style rules.
 * Every convention plugin enables Detekt automatically.
 *
 * ## What it configures
 *
 * - **Rules:** ktlint wrapper via `detektPlugins`
 * - **Config:** `config/detekt/detekt.yml` from the root project
 * - **Source sets:** `commonMain`, `commonTest`, `jvmMain`, `androidMain`
 * - **Reports:** HTML + SARIF
 * - **Auto-correct:** Enabled
 *
 * ## Customization
 *
 * - **Change rules:** Edit `config/detekt/detekt.yml`.
 * - **Per-module overrides:** `detekt { buildUponDefaultConfig.set(false) }`.
 * - **Add source sets:** Append to the `source.from(...)` list.
 */
package io.github.kmpconventions.internal.configure.quality

import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension
import io.github.kmpconventions.internal.gradle.applyPlugin
import io.github.kmpconventions.internal.gradle.deps
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType

/**
 * Applies Detekt with ktlint rules and project-wide defaults.
 *
 * @param block optional lambda to customize [DetektExtension] for this module.
 */
internal class DetektConfigurer(
    private val project: Project,
) {
    fun apply(block: DetektExtension.() -> Unit = {}) {
        with(project.pluginManager) {
            applyPlugin(project.deps.plugins.detekt)
        }

        project.dependencies.add("detektPlugins", project.deps.detekt.ktlint)

        project.extensions.configure<DetektExtension> {
            block()
            buildUponDefaultConfig.set(true)
            config.from(project.rootProject.files("config/detekt/detekt.yml"))

            source.from(
                "src/commonMain/kotlin",
                "src/commonTest/kotlin",
                "src/jvmMain/kotlin",
                "src/androidMain/kotlin",
            )
        }

        project.tasks.withType<Detekt>().configureEach {
            exclude("**/build/**", "**/build/generated/**")
            exclude { it.file.path.replace('\\', '/').contains("/build/") }
            autoCorrect.set(true)
            reports {
                html.required.set(true)
                sarif.required.set(true)
            }
        }
    }
}
