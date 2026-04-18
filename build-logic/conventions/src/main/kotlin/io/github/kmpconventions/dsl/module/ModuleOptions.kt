package io.github.kmpconventions.dsl.module

import io.github.kmpconventions.ProjectDsl
import io.github.kmpconventions.dsl.android.AndroidOptions

/** Nested module configuration used inside `moduleApi { module { ... } }` and `moduleImpl { ... }`. */
@ProjectDsl
class ModuleOptions internal constructor(
    internal val libraryOptions: KmpLibraryOptions,
    internal val featureOptions: ModuleFeaturesOptions,
) {
    /** Configures the target matrix for the shared module. */
    fun targets(block: KmpTargetsOptions.() -> Unit) {
        libraryOptions.targets(block)
    }

    /** Enables optional shared-module features such as Compose, logging, and tests. */
    fun features(block: ModuleFeaturesOptions.() -> Unit) {
        featureOptions.apply(block)
        libraryOptions.serialization(featureOptions.enableSerialization)
    }

    /** Applies Android-specific overrides used only when the module enables the Android target. */
    fun android(block: AndroidOptions.() -> Unit = {}) {
        libraryOptions.android(block)
    }

    /** Overrides the shared JVM toolchain for this module only. */
    fun jvmToolchain(version: Int) {
        libraryOptions.jvmToolchain(version)
    }
}
