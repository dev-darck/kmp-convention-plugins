/**
 * A single constant field that will appear in the generated `BuildConfig.kt`.
 *
 * @property type Kotlin type name (e.g. `"String"`, `"Boolean"`, `"Int"`, `"Long"`).
 * @property name Field name (e.g. `"API_URL"`, `"IS_DEBUG"`).
 * @property valueLiteral Kotlin literal (e.g. `"\"https://...\""`, `"true"`, `"42"`).
 */
package io.github.kmpconventions.internal.model.buildconfig

internal data class Field(
    val type: String,
    val name: String,
    val valueLiteral: String,
)
