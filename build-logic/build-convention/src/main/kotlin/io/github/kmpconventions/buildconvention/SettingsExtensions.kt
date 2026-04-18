/**
 * # Settings Extensions — Automatic Module Discovery
 *
 * Provides [includeSubmodulesFrom] which scans directory trees for Gradle modules
 * and includes them automatically, eliminating manual `include(":core:api")` lines.
 *
 * ## Usage (in `convention-settings.settings.gradle.kts`)
 *
 * ```kotlin
 * includeSubmodulesFrom("core", "feature")
 * ```
 *
 * This walks each root directory (up to 3 levels deep) and includes every directory
 * that contains a `build.gradle.kts` file. Directories named `build`, `.gradle`,
 * `.idea`, or starting with `.` are skipped.
 *
 * ## Customization
 *
 * - Adjust [maxDepth] if your modules are nested deeper.
 * - Add directories to [ignoredDirs] to exclude additional folders.
 */
package io.github.kmpconventions.buildconvention

import org.gradle.api.initialization.Settings
import java.io.File

private const val DEFAULT_SCAN_DEPTH = 3

/**
 * Includes modules using Gradle properties instead of hardcoded directory names.
 *
 * Supported properties:
 *
 * - `convention.module.roots=core,feature,apps`
 * - `convention.module.includes=:android-app,:feature:payments`
 * - `convention.module.maxDepth=4`
 *
 * `convention.module.roots=.` scans the project root while still skipping `build-logic`
 * and other infrastructure directories.
 */
fun Settings.includeConfiguredSubmodules(
    defaultRoots: List<String> = emptyList(),
    rootsProperty: String = "convention.module.roots",
    includesProperty: String = "convention.module.includes",
    maxDepthProperty: String = "convention.module.maxDepth",
) {
    val maxDepth = providers.gradleProperty(maxDepthProperty).orNull?.toIntOrNull() ?: DEFAULT_SCAN_DEPTH
    val roots = readCsvProperty(rootsProperty).ifEmpty { defaultRoots }

    includeSubmodulesFrom(*roots.toTypedArray(), maxDepth = maxDepth)
    readCsvProperty(includesProperty).forEach(::includeProjectPath)
}

/**
 * Recursively discovers and includes all Gradle submodules under the given [roots].
 *
 * For example, given the directory structure:
 * ```
 * core/
 *   api/
 *     build.gradle.kts   -> included as ":core:api"
 *   impl/
 *     build.gradle.kts   -> included as ":core:impl"
 * ```
 *
 * @param roots top-level directories to scan, relative to the project root.
 */
fun Settings.includeSubmodulesFrom(
    vararg roots: String,
    maxDepth: Int = DEFAULT_SCAN_DEPTH,
    ignoredDirs: Set<String> = setOf("build", ".gradle", ".idea", "build-logic", "buildSrc"),
) {
    val buildFileName = "build.gradle.kts"

    roots.forEach { root ->
        val normalizedRoot = root.trim().ifEmpty { return@forEach }
        val start = when (normalizedRoot) {
            "." -> rootDir
            else -> rootDir.resolve(normalizedRoot)
        }.takeIf { it.isDirectory } ?: return@forEach

        start
            .walkTopDown()
            .maxDepth(maxDepth)
            .onEnter { dir ->
                if (dir == start) return@onEnter true
                val name = dir.name
                name !in ignoredDirs && !name.startsWith(".")
            }
            .filter { dir ->
                dir.isDirectory && dir.resolve(buildFileName).isFile
            }
            .forEach { dir ->
                val relative = dir.relativeTo(rootDir)
                val relativePath = relative.invariantSeparatorsPath
                if (relativePath.isBlank()) return@forEach

                val projectPath = ":" + relativePath.replace('/', ':')
                if (findProject(projectPath) != null) return@forEach

                include(projectPath)
                project(projectPath).projectDir = dir
            }
    }
}

private fun Settings.includeProjectPath(projectPath: String) {
    val normalized = projectPath.trim().ifEmpty { return }
    val path = if (normalized.startsWith(":")) normalized else ":$normalized"
    if (path == ":" || findProject(path) != null) return

    val dir = rootDir.resolve(path.removePrefix(":").replace(':', File.separatorChar))
    require(dir.isDirectory) {
        "Project directory for '$path' was not found: ${dir.invariantSeparatorsPath}"
    }

    include(path)
    project(path).projectDir = dir
}

private fun Settings.readCsvProperty(name: String): List<String> =
    providers.gradleProperty(name).orNull
        ?.split(',')
        ?.map(String::trim)
        ?.filter(String::isNotEmpty)
        .orEmpty()
