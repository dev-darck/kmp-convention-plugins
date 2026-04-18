/**
 * # Android Application Configuration
 *
 * Sets up a standalone Android app module: AGP + Kotlin Android + Compose Multiplatform.
 *
 * Designed for the **AGP 9+ architecture** where the Android app is its own module,
 * separate from shared KMP code.
 *
 * ## What it configures
 *
 * - **Plugins:** Android Application, Kotlin Android, Compose Multiplatform, Compose Compiler
 * - **SDK versions:** From `gradle.properties` (`android.compileSdk`, `android.minSdk`, `android.targetSdk`)
 * - **Java/Kotlin compatibility:** from `convention.jvm.toolchain` in `gradle.properties`
 *
 * ## Customization
 *
 * - **Set namespace/applicationId:** Use `androidApp { android { ... } }` in your `build.gradle.kts`.
 * - **Change SDK versions:** Edit `gradle.properties`.
 * - **Add signing configs:** Add inside a `custom { }` block.
 */
package io.github.kmpconventions.internal.configure.android

import com.android.build.api.dsl.ApplicationExtension
import io.github.kmpconventions.internal.gradle.applyPlugin
import io.github.kmpconventions.internal.gradle.configureKotlinJvmTarget
import io.github.kmpconventions.internal.gradle.deps
import io.github.kmpconventions.internal.gradle.intExtra
import io.github.kmpconventions.internal.gradle.intProperty
import io.github.kmpconventions.internal.gradle.intPropertyOrNull
import io.github.kmpconventions.internal.gradle.jvmJavaVersion
import io.github.kmpconventions.internal.gradle.stringExtra
import io.github.kmpconventions.internal.gradle.stringProperty
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Configures an Android application module with Compose Multiplatform.
 *
 * The convention sets SDK/toolchain defaults; module-specific values such as
 * `namespace` and `applicationId` are layered on top by the typed Android app DSL.
 */
internal class AndroidAppConfigurer(
    private val project: Project,
) {
    fun apply() {
        val jvmJavaVersion = project.jvmJavaVersion()

        with(project.pluginManager) {
            applyPlugin(project.deps.plugins.androidApplication)
            applyPlugin(project.deps.plugins.kotlinAndroid)
            applyPlugin(project.deps.plugins.composeMultiplatform)
            applyPlugin(project.deps.plugins.composeCompiler)
        }

        project.configureKotlinJvmTarget()

        project.dependencies.add("implementation", project.deps.androidx.activity.compose)
        project.dependencies.add("implementation", project.deps.compose.material3)

        project.extensions.configure<ApplicationExtension> {
            compileSdk = project.intProperty("android.compileSdk")
            defaultConfig {
                minSdk = project.intProperty("android.minSdk")
                targetSdk = project.intProperty("android.targetSdk")
                project.defaultAndroidVersionCode()?.let { versionCode = it }
                project.defaultAndroidVersionName()?.let { versionName = it }
            }
            lint {
                AndroidLintConfigurer(project).apply(this)
            }
            compileOptions {
                sourceCompatibility = jvmJavaVersion
                targetCompatibility = jvmJavaVersion
            }
        }
    }
}

private fun Project.defaultAndroidVersionCode(): Int? =
    intExtra("appVersionCode")
        ?: intExtra("appVersionBuild")
        ?: intPropertyOrNull("android.versionCode")

private fun Project.defaultAndroidVersionName(): String? =
    stringExtra("appVersionDisplay")
        ?: stringProperty("android.versionName")
