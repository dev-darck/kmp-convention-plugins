/**
 * Receiver for adding typed constant fields inside `common {}`, `debug {}`, or `release {}` blocks
 * of the [BuildConfigOptions] DSL.
 *
 * ```kotlin
 * buildConfig {
 *     common {
 *         string("APP_NAME", "MyApp")   // available in both debug and release
 *     }
 *     debug {
 *         boolean("LOGGING", true)       // only in debug builds
 *     }
 * }
 * ```
 */
package io.github.kmpconventions.dsl.module

import io.github.kmpconventions.ProjectDsl
import io.github.kmpconventions.internal.model.buildconfig.Fields

/** Provides typed methods for adding fields to a specific build variant. */
@ProjectDsl
class BuildConfigFields internal constructor(
    private val fields: Fields,
) {

    /** Adds a `String` constant. */
    fun string(name: String, value: String) = fields.string(name, value)

    /** Adds a `Boolean` constant. */
    fun boolean(name: String, value: Boolean) = fields.boolean(name, value)

    /** Adds an `Int` constant. */
    fun int(name: String, value: Int) = fields.int(name, value)

    /** Adds a `Long` constant. */
    fun long(name: String, value: Long) = fields.long(name, value)
}
