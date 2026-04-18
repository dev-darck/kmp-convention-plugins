/**
 * Mutable collector for [Field] entries.
 *
 * Used by [io.github.kmpconventions.dsl.module.BuildConfigOptions] to gather `common`, `debug`,
 * and `release` fields before code generation.
 *
 * Add new types here if you need `Float`, `Double`, etc.
 */
package io.github.kmpconventions.internal.model.buildconfig

/** Collects typed constant fields for BuildConfig generation. */
internal class Fields {

    internal val entries = mutableListOf<Field>()

    /** Adds a `String` constant. */
    fun string(name: String, value: String) = entries.add(Field("String", name, value.asKotlinString()))

    /** Adds a `Boolean` constant. */
    fun boolean(name: String, value: Boolean) = entries.add(Field("Boolean", name, value.toString()))

    /** Adds an `Int` constant. */
    fun int(name: String, value: Int) = entries.add(Field("Int", name, value.toString()))

    /** Adds a `Long` constant. */
    fun long(name: String, value: Long) = entries.add(Field("Long", name, "${value}L"))
}

/** Escapes a raw string into a Kotlin string literal (with surrounding quotes). */
internal fun String.asKotlinString(): String = buildString {
    append('"')
    for (ch in this@asKotlinString) {
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> append(ch)
        }
    }
    append('"')
}
