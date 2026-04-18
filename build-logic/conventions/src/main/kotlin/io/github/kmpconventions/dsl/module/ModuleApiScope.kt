package io.github.kmpconventions.dsl.module

import dev.detekt.gradle.extensions.DetektExtension
import io.github.kmpconventions.ProjectDsl
import io.github.kmpconventions.dsl.shared.DependenciesScope
import io.github.kmpconventions.internal.convention.ModuleConventionSpec
import io.github.kmpconventions.internal.convention.copyOf
import io.github.kmpconventions.internal.convention.snapshot
import io.github.kmpconventions.internal.model.buildconfig.BuildConfigSpec
import org.gradle.api.Project

/** Typed DSL receiver for shared KMP modules that publish explicit public API. */
@ProjectDsl
abstract class ModuleApiScope internal constructor() {
    private val state = ModuleScopeState(explicitApiByDefault = true)

    /** Configures targets, features, Android overrides, and the JVM toolchain for the module. */
    fun module(block: ModuleOptions.() -> Unit = {}) {
        state.module(block)
    }

    /** Adds source-set-aware dependencies for the module. */
    fun dependencies(block: DependenciesScope.Module.() -> Unit = {}) {
        state.dependencies(block)
    }

    /** Applies Detekt customization for this module. */
    fun detekt(block: DetektExtension.() -> Unit = {}) {
        state.detekt(block)
    }

    /** Escape hatch for project-specific Gradle wiring. */
    fun custom(block: Project.() -> Unit = {}) {
        state.custom(block)
    }

    /** Configures generated BuildConfig constants for the module. */
    fun buildConfig(block: BuildConfigOptions.() -> Unit) {
        state.buildConfig(block)
    }

    internal fun snapshot(): ModuleConventionSpec = state.snapshot()
}

internal class ModuleApiScopeImpl : ModuleApiScope()

internal class ModuleScopeState(
    explicitApiByDefault: Boolean,
) {
    private val libraryOptions = KmpLibraryOptions().apply {
        explicitApi(explicitApiByDefault)
    }
    private val featureOptions = ModuleFeaturesOptions()
    private val moduleOptions = ModuleOptions(libraryOptions, featureOptions)
    private val dependencyBlocks = mutableListOf<DependenciesScope.Module.() -> Unit>()
    private val detektBlocks = mutableListOf<DetektExtension.() -> Unit>()
    private val customBlocks = mutableListOf<Project.() -> Unit>()
    private var buildConfigSpec: BuildConfigSpec? = null

    fun module(block: ModuleOptions.() -> Unit = {}) {
        moduleOptions.block()
    }

    fun dependencies(block: DependenciesScope.Module.() -> Unit = {}) {
        dependencyBlocks += block
    }

    fun detekt(block: DetektExtension.() -> Unit = {}) {
        detektBlocks += block
    }

    fun custom(block: Project.() -> Unit = {}) {
        customBlocks += block
    }

    fun buildConfig(block: BuildConfigOptions.() -> Unit) {
        check(buildConfigSpec == null) {
            "buildConfig { ... } can only be configured once per module"
        }
        buildConfigSpec = BuildConfigOptions().apply(block).spec
    }

    fun snapshot(): ModuleConventionSpec =
        ModuleConventionSpec(
            libraryOptions = libraryOptions.snapshot(),
            featureOptions = featureOptions.snapshot(),
            buildConfigSpec = buildConfigSpec?.copyOf(),
            dependencyBlocks = dependencyBlocks.toList(),
            detektBlocks = detektBlocks.toList(),
            customBlocks = customBlocks.toList(),
        )
}
