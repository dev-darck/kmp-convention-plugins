/**
 * # KMP Library Configuration
 *
 * Sets up a Kotlin Multiplatform library module with a configurable target matrix.
 *
 * ## What it configures
 *
 * - **Plugins:** Kotlin Multiplatform, optional Android Library, optional Kotlin Serialization
 * - **Targets:** any combination of `jvm()`, `androidTarget()`, `ios*()`, `wasmJs()`
 * - **JVM toolchain:** configurable per module or from `convention.jvm.toolchain`
 * - **Common dependencies:** kotlinx-coroutines, optional kotlinx-serialization-json
 * - **Android defaults:** `compileSdk`, `minSdk`, namespace auto-derived from project path when Android is enabled
 *
 * ## Customization
 *
 * - **Change targets:** Use `module { targets { ... } }` from the DSL.
 * - **Change namespace root:** Set `android.namespace=com.yourcompany` in `gradle.properties`.
 * - **Customize lint:** Use `android { lint { ... } }` or `convention.android.lint.*` properties.
 */
@file:OptIn(ExperimentalWasmDsl::class)

package io.github.kmpconventions.internal.configure.module

import com.android.build.gradle.LibraryExtension
import io.github.kmpconventions.dsl.module.KmpLibraryOptions
import io.github.kmpconventions.internal.configure.android.AndroidLintConfigurer
import io.github.kmpconventions.internal.gradle.applyPlugin
import io.github.kmpconventions.internal.gradle.configureKotlinJvmTarget
import io.github.kmpconventions.internal.gradle.deps
import io.github.kmpconventions.internal.gradle.intProperty
import io.github.kmpconventions.internal.gradle.jvmToolchainVersion
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.invoke
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** Configures a Kotlin Multiplatform library with configurable targets. */
internal class KmpLibraryConfigurer(
    private val project: Project,
) {
    fun apply(options: KmpLibraryOptions = KmpLibraryOptions()) {
        val jvmToolchainVersion = options.jvmToolchainVersion ?: project.jvmToolchainVersion()
        val jvmJavaVersion = JavaVersion.toVersion(jvmToolchainVersion)

        require(options.targetOptions.hasAnyTarget()) {
            "module { targets { ... } } must enable at least one target"
        }

        with(project.pluginManager) {
            applyPlugin(project.deps.plugins.kotlinMultiplatform)
            if (options.targetOptions.enableAndroid) {
                applyPlugin(project.deps.plugins.androidLibrary)
            }
            if (options.enableSerialization) {
                applyPlugin(project.deps.plugins.kotlinSerialization)
            }
        }

        project.configureKotlinJvmTarget(jvmToolchainVersion)

        project.extensions.configure<KotlinMultiplatformExtension> {
            jvmToolchain(jvmToolchainVersion)

            if (options.targetOptions.enableJvm && targets.findByName("jvm") == null) {
                jvm()
            }
            if (options.targetOptions.enableAndroid && targets.findByName("android") == null) {
                androidTarget()
            }
            if (options.targetOptions.enableIos) {
                if (targets.findByName("iosX64") == null) {
                    iosX64()
                }
                if (targets.findByName("iosArm64") == null) {
                    iosArm64()
                }
                if (targets.findByName("iosSimulatorArm64") == null) {
                    iosSimulatorArm64()
                }
            }
            if (options.targetOptions.enableWasmJs && targets.findByName("wasmJs") == null) {
                wasmJs()
            }

            sourceSets {
                commonMain.dependencies {
                    implementation(project.deps.kotlinx.coroutines.core)
                    if (options.enableSerialization) {
                        implementation(project.deps.kotlinx.serialization.json)
                    }
                }
                commonTest.dependencies {
                    implementation(project.deps.kotlin.test)
                }
                findByName("jvmTest")?.dependencies {
                    implementation(project.deps.kotlin.testJunit)
                    implementation(project.deps.junit)
                }
            }
        }

        if (options.targetOptions.enableAndroid) {
            project.extensions.configure<LibraryExtension> {
                namespace = project.androidNamespace()
                compileSdk = project.intProperty("android.compileSdk")
                defaultConfig {
                    minSdk = project.intProperty("android.minSdk")
                }
                lint {
                    AndroidLintConfigurer(project).apply(this) {
                        mergeFrom(options.androidOptions.lintOptions)
                    }
                }
                compileOptions {
                    sourceCompatibility = jvmJavaVersion
                    targetCompatibility = jvmJavaVersion
                }
            }
        }
    }
}

/**
 * Derives an Android namespace from the project path.
 *
 * Uses `android.namespace` property as root (default `com.example`),
 * then appends the module path: `:core:greeting:api` -> `com.example.core.greeting.api`.
 */
private fun Project.androidNamespace(): String {
    val root = findProperty("android.namespace")?.toString() ?: "com.example"
    val suffix = path.removePrefix(":").replace(":", ".").replace("-", "")
    return "$root.$suffix"
}
