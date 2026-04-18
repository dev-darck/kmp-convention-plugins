package io.github.kmpconventions.dsl.android

import dev.detekt.gradle.extensions.DetektExtension
import io.github.kmpconventions.ProjectDsl
import io.github.kmpconventions.dsl.shared.DependenciesScope
import io.github.kmpconventions.internal.convention.AndroidAppConventionSpec
import io.github.kmpconventions.internal.convention.snapshot
import org.gradle.api.Project

/** Typed DSL receiver for Android application modules. */
@ProjectDsl
abstract class AndroidAppScope internal constructor() {
    private val androidOptions = AndroidAppOptions()
    private val featureOptions = AndroidAppFeaturesOptions()
    private val dependencyBlocks = mutableListOf<DependenciesScope.AndroidApp.() -> Unit>()
    private val detektBlocks = mutableListOf<DetektExtension.() -> Unit>()
    private val customBlocks = mutableListOf<Project.() -> Unit>()

    /** Configures Android-specific options such as namespace, app ID, flavors, and lint. */
    fun android(block: AndroidAppOptions.() -> Unit = {}) {
        androidOptions.apply(block)
    }

    /** Enables optional Android app features such as logging. */
    fun features(block: AndroidAppFeaturesOptions.() -> Unit) {
        featureOptions.apply(block)
    }

    /** Adds regular Android/Gradle configuration-based dependencies. */
    fun dependencies(block: DependenciesScope.AndroidApp.() -> Unit = {}) {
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

    internal fun snapshot(): AndroidAppConventionSpec =
        AndroidAppConventionSpec(
            options = androidOptions.snapshot(),
            featureOptions = featureOptions.snapshot(),
            dependencyBlocks = dependencyBlocks.toList(),
            detektBlocks = detektBlocks.toList(),
            customBlocks = customBlocks.toList(),
        )
}

internal class AndroidAppScopeImpl : AndroidAppScope()
