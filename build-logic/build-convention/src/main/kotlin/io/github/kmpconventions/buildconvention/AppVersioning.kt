/**
 * # App Versioning
 *
 * Reads version information from `version.properties` in the project root and exposes it
 * as Gradle extra properties on the root project.
 *
 * ## How it works
 *
 * The file `version.properties` is expected to contain:
 * ```properties
 * version.major=1
 * version.minor=0
 * version.patch=0
 * version.build=42
 * ```
 *
 * The version channel (`dev` or `release`) is resolved in order:
 * 1. Gradle property `-PversionChannel=release`
 * 2. Environment variable `VERSION_CHANNEL`
 * 3. Auto-detected from the requested task names (e.g. `packageRelease` -> release)
 *
 * After configuration the following extra properties are available on `rootProject`:
 * - `appVersionBase`    — e.g. `"1.0.0"`
 * - `appVersionDisplay` — e.g. `"1.0.0"` (release) or `"1.0.0-dev"` (dev)
 * - `appVersionBuild`   — e.g. `42`
 * - `appVersionChannel` — `"dev"` or `"release"`
 *
 * ## Customization
 *
 * - To change the version format, edit [AppVersion.displayName].
 * - To add more channels (e.g. `beta`), extend [VersionChannel] and [toVersionChannel].
 * - If you don't need versioning, simply delete `version.properties` — the setup is skipped gracefully.
 */
package io.github.kmpconventions.buildconvention

import org.gradle.api.Project
import java.util.Locale
import java.util.Properties

/**
 * Parsed representation of the four version components from `version.properties`.
 */
internal data class AppVersion(
    val major: Int,
    val minor: Int,
    val patch: Int,
    val build: Int,
) {

    val base: String
        get() = "$major.$minor.$patch"

    fun displayName(channel: VersionChannel): String =
        if (channel == VersionChannel.Release) base else "$base-dev"
}

/** Build channel — controls the version suffix and any debug/release divergence. */
internal enum class VersionChannel {
    Dev,
    Release,
}

/**
 * Entry point — called from `convention-build.gradle.kts`.
 *
 * Reads `version.properties`, detects the channel, and stores the result
 * in [rootProject] extra properties so every subproject can access them.
 */
internal fun Project.configureRootVersioning() {
    val versionFile = rootProject.file("version.properties")
    if (!versionFile.exists()) {
        logger.warn("version.properties not found — skipping versioning setup")
        return
    }

    val appVersion = rootProject.readAppVersion()
    val versionChannel = rootProject.detectVersionChannel()
    val displayVersion = appVersion.displayName(versionChannel)

    rootProject.version = displayVersion
    rootProject.extensions.extraProperties["appVersionBase"] = appVersion.base
    rootProject.extensions.extraProperties["appVersionDisplay"] = displayVersion
    rootProject.extensions.extraProperties["appVersionBuild"] = appVersion.build
    rootProject.extensions.extraProperties["appVersionCode"] = appVersion.build
    rootProject.extensions.extraProperties["appVersionChannel"] = versionChannel.name.lowercase(Locale.US)
}

private fun Project.readAppVersion(): AppVersion {
    val props = Properties().apply {
        rootProject.file("version.properties").inputStream().use(::load)
    }

    fun requireInt(key: String): Int =
        props.getProperty(key)?.trim()?.toIntOrNull()
            ?: error("Missing integer property `$key` in version.properties")

    return AppVersion(
        major = requireInt("version.major"),
        minor = requireInt("version.minor"),
        patch = requireInt("version.patch"),
        build = requireInt("version.build"),
    )
}

private fun Project.detectReleaseBuild(): Boolean {
    val explicitBuildType = providers.gradleProperty("buildType").orNull
    if (explicitBuildType != null) {
        return explicitBuildType.equals("release", ignoreCase = true)
    }

    val requestedTasks = gradle.startParameter.taskNames.joinToString(" ").lowercase(Locale.US)
    return requestedTasks.contains("release") || requestedTasks.contains("package")
}

private fun Project.detectVersionChannel(): VersionChannel {
    providers.gradleProperty("versionChannel").orNull?.let { raw ->
        return raw.toVersionChannel()
    }

    System.getenv("VERSION_CHANNEL")?.let { raw ->
        return raw.toVersionChannel()
    }

    return if (detectReleaseBuild()) VersionChannel.Release else VersionChannel.Dev
}

private fun String.toVersionChannel(): VersionChannel =
    when (trim().lowercase(Locale.US)) {
        "dev", "debug" -> VersionChannel.Dev
        "release" -> VersionChannel.Release
        else -> error("Unsupported version channel `$this`. Expected `dev` or `release`.")
    }
