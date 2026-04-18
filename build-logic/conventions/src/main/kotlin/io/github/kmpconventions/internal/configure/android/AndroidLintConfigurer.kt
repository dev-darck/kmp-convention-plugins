package io.github.kmpconventions.internal.configure.android

import com.android.build.api.dsl.Lint
import io.github.kmpconventions.dsl.android.AndroidLintOptions
import io.github.kmpconventions.internal.gradle.booleanProperty
import io.github.kmpconventions.internal.gradle.csvProperty
import org.gradle.api.Project

internal class AndroidLintConfigurer(
    private val project: Project,
) {
    fun apply(
        lint: Lint,
        block: AndroidLintOptions.() -> Unit = {},
    ) {
        val options = project.defaultAndroidLintOptions().apply(block)
        lint.applyAndroidLintOptions(options)
    }
}

private fun Project.defaultAndroidLintOptions(): AndroidLintOptions =
    AndroidLintOptions().apply {
        abortOnError = booleanProperty("convention.android.lint.abortOnError")
        warningsAsErrors = booleanProperty("convention.android.lint.warningsAsErrors")
        checkDependencies = booleanProperty("convention.android.lint.checkDependencies")
        checkReleaseBuilds = booleanProperty("convention.android.lint.checkReleaseBuilds")
        disable(*csvProperty("convention.android.lint.disable").toTypedArray())
        enable(*csvProperty("convention.android.lint.enable").toTypedArray())
        checkOnly(*csvProperty("convention.android.lint.checkOnly").toTypedArray())
    }

private fun Lint.applyAndroidLintOptions(options: AndroidLintOptions) {
    options.abortOnError?.let { abortOnError = it }
    options.warningsAsErrors?.let { warningsAsErrors = it }
    options.checkDependencies?.let { checkDependencies = it }
    options.checkReleaseBuilds?.let { checkReleaseBuilds = it }
    disable += options.disabledIssues
    enable += options.enabledIssues
    checkOnly += options.checkedIssues
}
