package io.github.kmpconventions.dsl.android

import io.github.kmpconventions.ProjectDsl

/** Android-specific overrides shared by Android app and Android library conventions. */
@ProjectDsl
class AndroidOptions internal constructor() {
    internal val lintOptions = AndroidLintOptions()

    /** Overrides Android lint settings for the current module. */
    fun lint(block: AndroidLintOptions.() -> Unit = {}) {
        lintOptions.apply(block)
    }
}
