/**
 * Build type enum used by the BuildConfig code generator.
 *
 * Detected automatically from Gradle task names or the `-PbuildType` property.
 */
package io.github.kmpconventions.internal.model.buildconfig

/** Represents a debug or release build variant. */
internal enum class BuildType {
    Debug,
    Release,
}
