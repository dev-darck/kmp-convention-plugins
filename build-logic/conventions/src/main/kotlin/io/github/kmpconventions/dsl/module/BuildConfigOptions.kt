/**
 * Top-level DSL for defining BuildConfig fields.
 *
 * ```kotlin
 * buildConfig {
 *     packageName = "com.example.app"
 *     common { string("APP_NAME", "MyApp") }
 *     debug { string("API_URL", "https://dev.example.com") }
 *     release { string("API_URL", "https://api.example.com") }
 * }
 * ```
 *
 * The [packageName] determines where the generated `BuildConfig.kt` will be placed.
 */
package io.github.kmpconventions.dsl.module

import io.github.kmpconventions.ProjectDsl
import io.github.kmpconventions.internal.model.buildconfig.BuildConfigSpec

/** DSL class for configuring the BuildConfig code generator. */
@ProjectDsl
class BuildConfigOptions internal constructor(
    internal val spec: BuildConfigSpec = BuildConfigSpec(),
) {

    /** Package name for the generated `BuildConfig.kt`. Required. */
    var packageName: String?
        get() = spec.packageName
        set(value) {
            spec.packageName = value
        }

    /** Fields included in both debug and release builds. */
    fun common(block: BuildConfigFields.() -> Unit) {
        BuildConfigFields(spec.common).block()
    }

    /** Fields included only in debug builds. */
    fun debug(block: BuildConfigFields.() -> Unit) {
        BuildConfigFields(spec.debug).block()
    }

    /** Fields included only in release builds. */
    fun release(block: BuildConfigFields.() -> Unit) {
        BuildConfigFields(spec.release).block()
    }
}
