/**
 * Specification that collects all user-defined BuildConfig settings before code generation.
 *
 * Populated by [io.github.kmpconventions.dsl.module.BuildConfigOptions] and consumed by
 * the internal build-config convention wiring.
 */
package io.github.kmpconventions.internal.model.buildconfig

/** Holds the package name and field definitions for BuildConfig generation. */
internal class BuildConfigSpec {

    /** Target package for the generated `BuildConfig.kt` file. Must be set by the user. */
    var packageName: String? = null

    /** Fields included in both debug and release builds. */
    val common = Fields()

    /** Fields included only in debug builds. */
    val debug = Fields()

    /** Fields included only in release builds. */
    val release = Fields()
}
