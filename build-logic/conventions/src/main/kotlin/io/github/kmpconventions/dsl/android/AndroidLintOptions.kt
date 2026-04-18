package io.github.kmpconventions.dsl.android

import io.github.kmpconventions.ProjectDsl

/** Shared Android lint customization for app modules and Android KMP targets. */
@ProjectDsl
class AndroidLintOptions internal constructor() {
    internal var abortOnError: Boolean? = null
    internal var warningsAsErrors: Boolean? = null
    internal var checkDependencies: Boolean? = null
    internal var checkReleaseBuilds: Boolean? = null
    internal val disabledIssues = linkedSetOf<String>()
    internal val enabledIssues = linkedSetOf<String>()
    internal val checkedIssues = linkedSetOf<String>()

    /** Controls whether lint errors fail the build. */
    fun abortOnError(value: Boolean) {
        abortOnError = value
    }

    /** Promotes lint warnings to errors. */
    fun warningsAsErrors(value: Boolean) {
        warningsAsErrors = value
    }

    /** Enables lint dependency analysis. */
    fun checkDependencies(value: Boolean) {
        checkDependencies = value
    }

    /** Controls whether release builds run lint checks. */
    fun checkReleaseBuilds(value: Boolean) {
        checkReleaseBuilds = value
    }

    /** Disables specific lint issue IDs. */
    fun disable(vararg issueIds: String) {
        disabledIssues += issueIds.map(String::trim).filter(String::isNotEmpty)
    }

    /** Enables specific lint issue IDs. */
    fun enable(vararg issueIds: String) {
        enabledIssues += issueIds.map(String::trim).filter(String::isNotEmpty)
    }

    /** Restricts lint to only the listed issue IDs. */
    fun checkOnly(vararg issueIds: String) {
        checkedIssues += issueIds.map(String::trim).filter(String::isNotEmpty)
    }

    internal fun mergeFrom(other: AndroidLintOptions) {
        other.abortOnError?.let { abortOnError = it }
        other.warningsAsErrors?.let { warningsAsErrors = it }
        other.checkDependencies?.let { checkDependencies = it }
        other.checkReleaseBuilds?.let { checkReleaseBuilds = it }
        disabledIssues += other.disabledIssues
        enabledIssues += other.enabledIssues
        checkedIssues += other.checkedIssues
    }
}
