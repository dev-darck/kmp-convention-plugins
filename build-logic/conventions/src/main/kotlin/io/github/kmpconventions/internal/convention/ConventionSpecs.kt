package io.github.kmpconventions.internal.convention

import dev.detekt.gradle.extensions.DetektExtension
import io.github.kmpconventions.dsl.android.AndroidAppFeaturesOptions
import io.github.kmpconventions.dsl.android.AndroidAppOptions
import io.github.kmpconventions.dsl.android.AndroidFlavorOptions
import io.github.kmpconventions.dsl.android.AndroidFlavorSpec
import io.github.kmpconventions.dsl.android.AndroidLintOptions
import io.github.kmpconventions.dsl.android.AndroidOptions
import io.github.kmpconventions.dsl.desktop.DesktopAppFeaturesOptions
import io.github.kmpconventions.dsl.module.KmpLibraryOptions
import io.github.kmpconventions.dsl.module.KmpTargetsOptions
import io.github.kmpconventions.dsl.module.ModuleFeaturesOptions
import io.github.kmpconventions.dsl.shared.DependenciesScope
import io.github.kmpconventions.dsl.shared.TestScope
import io.github.kmpconventions.internal.model.buildconfig.BuildConfigSpec
import org.gradle.api.Project
import org.jetbrains.compose.desktop.application.dsl.JvmApplication

internal data class ModuleConventionSpec(
    val libraryOptions: KmpLibraryOptions,
    val featureOptions: ModuleFeaturesOptions,
    val buildConfigSpec: BuildConfigSpec?,
    val dependencyBlocks: List<DependenciesScope.Module.() -> Unit>,
    val detektBlocks: List<DetektExtension.() -> Unit>,
    val customBlocks: List<Project.() -> Unit>,
)

internal data class AndroidAppConventionSpec(
    val options: AndroidAppOptions,
    val featureOptions: AndroidAppFeaturesOptions,
    val dependencyBlocks: List<DependenciesScope.AndroidApp.() -> Unit>,
    val detektBlocks: List<DetektExtension.() -> Unit>,
    val customBlocks: List<Project.() -> Unit>,
)

internal data class DesktopAppConventionSpec(
    val featureOptions: DesktopAppFeaturesOptions,
    val buildConfigSpec: BuildConfigSpec?,
    val applicationBlocks: List<JvmApplication.() -> Unit>,
    val dependencyBlocks: List<DependenciesScope.Module.() -> Unit>,
    val detektBlocks: List<DetektExtension.() -> Unit>,
    val customBlocks: List<Project.() -> Unit>,
)

internal fun KmpLibraryOptions.snapshot(): KmpLibraryOptions =
    KmpLibraryOptions().also { copy ->
        copy.enableSerialization = enableSerialization
        copy.enableExplicitApi = enableExplicitApi
        copy.jvmToolchainVersion = jvmToolchainVersion
        copy.targetOptions.copyFrom(targetOptions)
        copy.androidOptions.copyFrom(androidOptions)
    }

internal fun AndroidAppOptions.snapshot(): AndroidAppOptions =
    AndroidAppOptions().also { copy ->
        copy.namespace = namespace
        copy.applicationId = applicationId
        copy.versionCode = versionCode
        copy.versionName = versionName
        copy.lintOptions.copyFrom(lintOptions)
        copy.flavorOptions.copyFrom(flavorOptions)
        copy.configureBlocks += configureBlocks
    }

internal fun AndroidAppFeaturesOptions.snapshot(): AndroidAppFeaturesOptions =
    AndroidAppFeaturesOptions().also { copy ->
        copy.enableLogger = enableLogger
    }

internal fun AndroidFlavorOptions.copyFrom(other: AndroidFlavorOptions) {
    dimensions += other.dimensions
    other.flavors.forEach { (name, spec) ->
        flavors[name] = spec.copyOf()
    }
}

internal fun AndroidFlavorSpec.copyOf(): AndroidFlavorSpec =
    AndroidFlavorSpec(name).also { copy ->
        copy.dimension = dimension
        copy.applicationId = applicationId
        copy.applicationIdSuffix = applicationIdSuffix
        copy.versionCode = versionCode
        copy.versionName = versionName
        copy.versionNameSuffix = versionNameSuffix
        copy.configureBlocks += configureBlocks
    }

internal fun ModuleFeaturesOptions.snapshot(): ModuleFeaturesOptions =
    ModuleFeaturesOptions().also { copy ->
        validateTestsSelection(
            owner = "module.features.tests { ... }",
            testsConfigured = testsConfigured,
            testScope = testScope,
        )
        copy.enableCompose = enableCompose
        copy.enableLogger = enableLogger
        copy.enableSerialization = enableSerialization
        copy.enableTestFixtures = enableTestFixtures
        copy.testsConfigured = testsConfigured
        copy.testScope.copyFrom(testScope)
    }

internal fun DesktopAppFeaturesOptions.snapshot(): DesktopAppFeaturesOptions =
    DesktopAppFeaturesOptions().also { copy ->
        validateTestsSelection(
            owner = "features.tests { ... }",
            testsConfigured = testsConfigured,
            testScope = testScope,
        )
        copy.enableLogger = enableLogger
        copy.enableResources = enableResources
        copy.testsConfigured = testsConfigured
        copy.testScope.copyFrom(testScope)
    }

internal fun BuildConfigSpec.copyOf(): BuildConfigSpec =
    BuildConfigSpec().also { copy ->
        copy.packageName = packageName
        copy.common.entries += common.entries
        copy.debug.entries += debug.entries
        copy.release.entries += release.entries
    }

internal fun AndroidLintOptions.copyFrom(other: AndroidLintOptions) {
    mergeFrom(other)
}

internal fun AndroidOptions.copyFrom(other: AndroidOptions) {
    lintOptions.copyFrom(other.lintOptions)
}

internal fun KmpTargetsOptions.copyFrom(other: KmpTargetsOptions) {
    enableJvm = other.enableJvm
    enableAndroid = other.enableAndroid
    enableIos = other.enableIos
    enableWasmJs = other.enableWasmJs
    enableGenericJvmUsage = other.enableGenericJvmUsage
    enableDesktopUsage = other.enableDesktopUsage
    enableBackendUsage = other.enableBackendUsage
}

internal fun TestScope.copyFrom(other: TestScope) {
    if (other.enableUnit) {
        unit()
    }
    if (other.enableUi) {
        ui()
    }
}

internal fun AndroidLintOptions.isEmpty(): Boolean =
    abortOnError == null &&
        warningsAsErrors == null &&
        checkDependencies == null &&
        checkReleaseBuilds == null &&
        disabledIssues.isEmpty() &&
        enabledIssues.isEmpty() &&
        checkedIssues.isEmpty()

private fun validateTestsSelection(
    owner: String,
    testsConfigured: Boolean,
    testScope: TestScope,
) {
    if (testsConfigured && !testScope.enableUnit && !testScope.enableUi) {
        error("$owner must enable at least one test kind with unit() or ui()")
    }
}
