/**
 * # Desktop Application Configuration
 *
 * Configures the JetBrains Compose Desktop `application {}` block — the entry point
 * for building native desktop distributions (MSI, EXE, AppImage, DMG).
 *
 * ## What it configures
 *
 * - **JDK:** Resolves the version from `convention.jvm.toolchain` via Gradle's toolchain service
 * - **Application block:** Delegates to the caller's lambda for `mainClass`, `nativeDistributions`, etc.
 *
 * ## Customization
 *
 * - **Change JDK vendor:** Replace `JvmVendorSpec.ADOPTIUM`.
 * - **Change JDK version:** Update `convention.jvm.toolchain` in `gradle.properties`.
 * - **Add Proguard:** Configure inside `buildTypes.release { proguard { ... } }`.
 */
package io.github.kmpconventions.internal.configure.desktop

import io.github.kmpconventions.internal.gradle.applyPlugin
import io.github.kmpconventions.internal.gradle.configureKotlinJvmTarget
import io.github.kmpconventions.internal.gradle.deps
import io.github.kmpconventions.internal.gradle.jvmToolchainVersion
import org.gradle.api.Project
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.jvm.toolchain.JavaToolchainService
import org.gradle.jvm.toolchain.JvmVendorSpec
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.compose.ComposeExtension
import org.jetbrains.compose.desktop.DesktopExtension
import org.jetbrains.compose.desktop.application.dsl.JvmApplication
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** Configures a JVM-only Kotlin Multiplatform target for Compose Desktop modules. */
internal class DesktopConfigurer(
    private val project: Project,
) {
    fun applyKmp() {
        val jvmToolchainVersion = project.jvmToolchainVersion()

        project.pluginManager.applyPlugin(project.deps.plugins.kotlinMultiplatform)
        project.configureKotlinJvmTarget(jvmToolchainVersion)

        project.extensions.configure<KotlinMultiplatformExtension> {
            jvmToolchain(jvmToolchainVersion)
            if (targets.findByName("jvm") == null) {
                jvm()
            }
        }
    }

/**
 * Configures the Compose Desktop `application {}` block with the shared JVM toolchain.
 *
 * @param scope lambda for additional configuration (mainClass, distributions, etc.).
 */
    fun applyApplication(scope: JvmApplication.() -> Unit = {}) {
        val jvmToolchainVersion = project.jvmToolchainVersion()
        val javaToolchains = project.extensions.getByType<JavaToolchainService>()
        val javaHomeDir = javaToolchains.launcherFor {
            languageVersion.set(JavaLanguageVersion.of(jvmToolchainVersion))
            vendor.set(JvmVendorSpec.ADOPTIUM)
        }.get().metadata.installationPath.asFile.absolutePath

        val compose = project.extensions.getByName("compose") as? ComposeExtension
            ?: error("Compose extension not found — apply compose() first")

        compose.extensions.configure<DesktopExtension>("desktop") {
            application {
                javaHome = javaHomeDir
                scope()
            }
        }
    }
}
