package io.github.kmpconventions.dsl.desktop

import dev.detekt.gradle.extensions.DetektExtension
import io.github.kmpconventions.ProjectDsl
import io.github.kmpconventions.dsl.module.BuildConfigOptions
import io.github.kmpconventions.dsl.shared.DependenciesScope
import io.github.kmpconventions.internal.convention.DesktopAppConventionSpec
import io.github.kmpconventions.internal.convention.copyOf
import io.github.kmpconventions.internal.convention.snapshot
import io.github.kmpconventions.internal.model.buildconfig.BuildConfigSpec
import org.gradle.api.Project
import org.jetbrains.compose.desktop.application.dsl.JvmApplication

/** Typed DSL receiver for Compose Desktop application modules. */
@ProjectDsl
abstract class DesktopAppScope internal constructor() {
    private val featureOptions = DesktopAppFeaturesOptions()
    private val dependencyBlocks = mutableListOf<DependenciesScope.Module.() -> Unit>()
    private val detektBlocks = mutableListOf<DetektExtension.() -> Unit>()
    private val customBlocks = mutableListOf<Project.() -> Unit>()
    private val applicationBlocks = mutableListOf<JvmApplication.() -> Unit>()
    private var buildConfigSpec: BuildConfigSpec? = null

    /** Configures the underlying Compose Desktop `application {}` block. */
    fun application(block: JvmApplication.() -> Unit = {}) {
        applicationBlocks += block
    }

    /** Enables optional desktop features such as logging, resources, and tests. */
    fun features(block: DesktopAppFeaturesOptions.() -> Unit) {
        featureOptions.apply(block)
    }

    /** Adds source-set-aware dependencies for the desktop app's JVM target. */
    fun dependencies(block: DependenciesScope.Module.() -> Unit = {}) {
        dependencyBlocks += block
    }

    /** Applies Detekt customization for this app module. */
    fun detekt(block: DetektExtension.() -> Unit = {}) {
        detektBlocks += block
    }

    /** Escape hatch for project-specific Gradle wiring. */
    fun custom(block: Project.() -> Unit = {}) {
        customBlocks += block
    }

    /** Configures generated BuildConfig constants for the desktop app. */
    fun buildConfig(block: BuildConfigOptions.() -> Unit) {
        check(buildConfigSpec == null) {
            "buildConfig { ... } can only be configured once per desktop app module"
        }
        buildConfigSpec = BuildConfigOptions().apply(block).spec
    }

    internal fun snapshot(): DesktopAppConventionSpec =
        DesktopAppConventionSpec(
            featureOptions = featureOptions.snapshot(),
            buildConfigSpec = buildConfigSpec?.copyOf(),
            applicationBlocks = applicationBlocks.toList(),
            dependencyBlocks = dependencyBlocks.toList(),
            detektBlocks = detektBlocks.toList(),
            customBlocks = customBlocks.toList(),
        )
}

internal class DesktopAppScopeImpl : DesktopAppScope()
