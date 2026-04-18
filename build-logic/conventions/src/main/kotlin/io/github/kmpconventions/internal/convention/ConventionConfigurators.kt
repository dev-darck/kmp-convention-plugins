package io.github.kmpconventions.internal.convention

import com.android.build.api.dsl.ApplicationExtension
import dev.detekt.gradle.extensions.DetektExtension
import io.github.kmpconventions.dsl.android.AndroidFlavorOptions
import io.github.kmpconventions.dsl.android.AndroidFlavorSpec
import io.github.kmpconventions.dsl.shared.AndroidAppDependenciesScopeImpl
import io.github.kmpconventions.dsl.shared.ModuleDependenciesScopeImpl
import io.github.kmpconventions.internal.configure.android.AndroidAppConfigurer
import io.github.kmpconventions.internal.configure.android.AndroidLintConfigurer
import io.github.kmpconventions.internal.configure.desktop.DesktopConfigurer
import io.github.kmpconventions.internal.configure.feature.BuildConfigConfigurer
import io.github.kmpconventions.internal.configure.feature.ComposeConfigurer
import io.github.kmpconventions.internal.configure.feature.ComposeResourcesConfigurer
import io.github.kmpconventions.internal.configure.feature.LoggingConfigurer
import io.github.kmpconventions.internal.configure.feature.TestingConfigurer
import io.github.kmpconventions.internal.configure.module.KmpLibraryConfigurer
import io.github.kmpconventions.internal.configure.quality.DetektConfigurer
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

internal class ModuleConfigurator(
    private val project: Project,
) {
    fun apply(spec: ModuleConventionSpec) {
        validate(spec)
        configureDetekt(spec.detektBlocks)

        spec.libraryOptions.serialization(spec.featureOptions.enableSerialization)
        KmpLibraryConfigurer(project).apply(spec.libraryOptions)

        if (spec.libraryOptions.enableExplicitApi) {
            project.extensions.configure<KotlinMultiplatformExtension> { explicitApi() }
        }
        if (spec.featureOptions.enableCompose) {
            ComposeConfigurer(project).apply()
        }
        if (spec.featureOptions.enableLogger) {
            LoggingConfigurer(project).applyToKmp()
        }
        if (spec.featureOptions.enableTestFixtures) {
            project.pluginManager.apply("java-test-fixtures")
        }
        if (spec.featureOptions.testsConfigured) {
            TestingConfigurer(project).apply(spec.featureOptions.testScope)
        }
        spec.buildConfigSpec?.let { BuildConfigConfigurer(project).apply(it) }

        val dependenciesScope = ModuleDependenciesScopeImpl(project)
        spec.dependencyBlocks.forEach { dependenciesScope.it() }
        spec.customBlocks.forEach { block -> project.block() }
    }

    private fun validate(spec: ModuleConventionSpec) {
        val targets = spec.libraryOptions.targetOptions
        val features = spec.featureOptions
        val testsRequested = features.testsConfigured &&
            (features.testScope.enableUi || features.testScope.enableUnit)

        require(targets.hasAnyTarget()) {
            "module { targets { ... } } must enable at least one target"
        }
        require(!testsRequested || targets.hasJvmCompatibleTarget()) {
            "module.features.tests { ... } requires a JVM-compatible target"
        }
        require(!features.testScope.enableUi || features.enableCompose) {
            "module.features.tests { ui() } requires module.features.compose()"
        }
        require(!features.enableCompose || targets.hasUiCapableTarget()) {
            "module.features.compose() requires Android, iOS, Wasm, generic JVM, or desktop targets"
        }
        require(spec.buildConfigSpec == null || targets.hasJvmCompatibleTarget()) {
            "buildConfig { ... } requires a JVM-compatible target"
        }
        require(targets.enableAndroid || spec.libraryOptions.androidOptions.lintOptions.isEmpty()) {
            "module.android { ... } requires module.targets.android()"
        }
    }

    private fun configureDetekt(blocks: List<DetektExtension.() -> Unit>) {
        if (blocks.isEmpty()) {
            DetektConfigurer(project).apply()
            return
        }

        DetektConfigurer(project).apply {
            blocks.forEach { it() }
        }
    }
}

internal class AndroidAppConfigurator(
    private val project: Project,
) {
    fun apply(spec: AndroidAppConventionSpec) {
        validate(spec)
        configureDetekt(spec.detektBlocks)
        AndroidAppConfigurer(project).apply()
        if (spec.featureOptions.enableLogger) {
            LoggingConfigurer(project).applyToAndroidApp()
        }

        val options = spec.options
        project.extensions.configure<ApplicationExtension> {
            options.namespace?.let { namespace = it }
            defaultConfig {
                options.applicationId?.let { applicationId = it }
                options.versionCode?.let { versionCode = it }
                options.versionName?.let { versionName = it }
            }
            applyFlavorOptions(options.flavorOptions)
            lint {
                AndroidLintConfigurer(project).apply(this) {
                    mergeFrom(options.lintOptions)
                }
            }
            options.configureBlocks.forEach { it() }
        }

        val dependenciesScope = AndroidAppDependenciesScopeImpl(project)
        spec.dependencyBlocks.forEach { dependenciesScope.it() }
        spec.customBlocks.forEach { block -> project.block() }
    }

    private fun validate(spec: AndroidAppConventionSpec) {
        val flavorOptions = spec.options.flavorOptions
        if (flavorOptions.flavors.isEmpty()) {
            return
        }

        val dimensions = resolvedDimensions(flavorOptions)
        flavorOptions.flavors.values.forEach { flavor ->
            require(flavor.applicationId == null || flavor.applicationIdSuffix == null) {
                "android.flavors.flavor(\"${flavor.name}\") cannot set both applicationId and applicationIdSuffix"
            }
            require(flavor.versionName == null || flavor.versionNameSuffix == null) {
                "android.flavors.flavor(\"${flavor.name}\") cannot set both versionName and versionNameSuffix"
            }

            val resolvedDimension = flavor.resolveDimension(dimensions)
            require(resolvedDimension in dimensions) {
                "android.flavors.flavor(\"${flavor.name}\") uses unknown dimension \"$resolvedDimension\". Declared dimensions: ${dimensions.joinToString()}"
            }
        }
    }

    private fun configureDetekt(blocks: List<DetektExtension.() -> Unit>) {
        if (blocks.isEmpty()) {
            DetektConfigurer(project).apply()
            return
        }

        DetektConfigurer(project).apply {
            blocks.forEach { it() }
        }
    }

    private fun ApplicationExtension.applyFlavorOptions(flavorOptions: AndroidFlavorOptions) {
        if (flavorOptions.flavors.isEmpty()) {
            return
        }

        val dimensions = resolvedDimensions(flavorOptions)
        flavorDimensions += dimensions.toList()

        flavorOptions.flavors.values.forEach { flavor ->
            val resolvedDimension = flavor.resolveDimension(dimensions)
            productFlavors.create(flavor.name) {
                dimension = resolvedDimension
                flavor.applicationId?.let { applicationId = it }
                flavor.applicationIdSuffix?.let { applicationIdSuffix = it }
                flavor.versionCode?.let { versionCode = it }
                flavor.versionName?.let { versionName = it }
                flavor.versionNameSuffix?.let { versionNameSuffix = it }
                flavor.configureBlocks.forEach { it() }
            }
        }
    }

    private fun resolvedDimensions(flavorOptions: AndroidFlavorOptions): Set<String> =
        flavorOptions.dimensions.ifEmpty { setOf(DEFAULT_ANDROID_FLAVOR_DIMENSION) }

    private fun AndroidFlavorSpec.resolveDimension(dimensions: Set<String>): String =
        dimension?.trim()?.takeIf(String::isNotEmpty)
            ?: dimensions.singleOrNull()
            ?: error(
                "android.flavors.flavor(\"$name\") must declare a dimension when multiple flavor dimensions are configured",
            )
}

internal class DesktopAppConfigurator(
    private val project: Project,
) {
    fun apply(spec: DesktopAppConventionSpec) {
        configureDetekt(spec.detektBlocks)

        DesktopConfigurer(project).applyKmp()
        ComposeConfigurer(project).apply()
        DesktopConfigurer(project).applyApplication {
            spec.applicationBlocks.forEach { it() }
        }

        if (spec.featureOptions.enableLogger) {
            LoggingConfigurer(project).applyToKmp()
        }
        if (spec.featureOptions.enableResources) {
            ComposeResourcesConfigurer(project).apply()
        }
        if (spec.featureOptions.testsConfigured) {
            TestingConfigurer(project).apply(spec.featureOptions.testScope)
        }
        spec.buildConfigSpec?.let { BuildConfigConfigurer(project).apply(it) }

        val dependenciesScope = ModuleDependenciesScopeImpl(project)
        spec.dependencyBlocks.forEach { dependenciesScope.it() }
        spec.customBlocks.forEach { block -> project.block() }
    }

    private fun configureDetekt(blocks: List<DetektExtension.() -> Unit>) {
        if (blocks.isEmpty()) {
            DetektConfigurer(project).apply()
            return
        }

        DetektConfigurer(project).apply {
            blocks.forEach { it() }
        }
    }
}

private const val DEFAULT_ANDROID_FLAVOR_DIMENSION = "default"
