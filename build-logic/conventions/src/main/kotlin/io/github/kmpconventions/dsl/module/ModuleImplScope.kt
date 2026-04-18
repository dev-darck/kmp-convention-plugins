package io.github.kmpconventions.dsl.module

import dev.detekt.gradle.extensions.DetektExtension
import io.github.kmpconventions.ProjectDsl
import io.github.kmpconventions.dsl.shared.DependenciesScope
import io.github.kmpconventions.internal.convention.ModuleConventionSpec
import org.gradle.api.Project

/** Typed DSL receiver for shared KMP modules that are internal implementation details. */
@ProjectDsl
abstract class ModuleImplScope internal constructor() {
    private val state = ModuleScopeState(explicitApiByDefault = false)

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

internal class ModuleImplScopeImpl : ModuleImplScope()
