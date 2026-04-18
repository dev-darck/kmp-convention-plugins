package io.github.kmpconventions.dsl.module

import io.github.kmpconventions.ProjectDsl
import io.github.kmpconventions.dsl.android.AndroidOptions

/** Configures the reusable KMP library convention. */
@ProjectDsl
class KmpLibraryOptions internal constructor() {
    internal val targetOptions = KmpTargetsOptions()
    internal val androidOptions = AndroidOptions()
    internal var enableSerialization: Boolean = true
    internal var enableExplicitApi: Boolean = false
    internal var jvmToolchainVersion: Int? = null

    /** Configures the target matrix for this shared library. */
    fun targets(block: KmpTargetsOptions.() -> Unit) {
        targetOptions.apply(block)
    }

    /** Applies Android-specific overrides used when the Android target is enabled. */
    fun android(block: AndroidOptions.() -> Unit = {}) {
        androidOptions.apply(block)
    }

    /** Enables or disables Kotlin serialization support for the module. */
    fun serialization(enabled: Boolean = true) {
        enableSerialization = enabled
    }

    /** Enables or disables explicit API mode for the module. */
    fun explicitApi(enabled: Boolean = true) {
        enableExplicitApi = enabled
    }

    /** Overrides the shared JVM toolchain for this module only. */
    fun jvmToolchain(version: Int) {
        jvmToolchainVersion = version
    }
}
