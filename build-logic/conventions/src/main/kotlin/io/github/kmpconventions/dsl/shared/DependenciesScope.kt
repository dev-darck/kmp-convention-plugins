/**
 * # Dependencies DSL
 *
 * One public umbrella type with typed nested receivers for each module family.
 *
 * - `DependenciesScope.Module` is used by `moduleApi`, `moduleImpl`, and `desktopApp`
 * - `DependenciesScope.AndroidApp` is used by `androidApp`
 *
 * Public API is typed at compile time; actual wiring is handled by internal implementations.
 */
package io.github.kmpconventions.dsl.shared

import io.github.kmpconventions.ProjectDsl
import io.github.kmpconventions.internal.gradle.deps
import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.api.provider.Provider
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinDependencyHandler

@ProjectDsl
sealed class DependenciesScope protected constructor() {
    protected abstract val project: Project

    /** Access to the version catalog (`libs.versions.toml`). */
    val lib get() = project.deps

    protected fun addConfigurationDependency(configurationName: String, notation: Any) {
        addPublicConfiguration(configurationName, notation)
    }

    protected fun addRawConfigurationDependency(configurationName: String, notation: Any) {
        addRawConfiguration(configurationName, notation)
    }

    protected fun addRuntimeOnlyDependency(notation: Any) {
        addRuntimeOnly(notation)
    }

    protected fun <T : Any> addKmpDependency(
        sourceSetName: String,
        notation: T,
        add: KotlinDependencyHandler.(T) -> Unit,
    ) {
        addToSourceSet(sourceSetName, notation, add)
    }

    protected abstract fun addRawConfiguration(configurationName: String, notation: Any)
    protected abstract fun addPublicConfiguration(configurationName: String, notation: Any)
    protected abstract fun addRuntimeOnly(notation: Any)
    protected abstract fun <T : Any> addToSourceSet(
        sourceSetName: String,
        notation: T,
        add: KotlinDependencyHandler.(T) -> Unit,
    )

    /** Source-set-aware dependency receiver for KMP-backed modules and desktop apps. */
    @ProjectDsl
    abstract class Module internal constructor() : DependenciesScope() {
        val ProjectDependency.commonImpl
            get() = addKmpDependency("commonMain", this) { implementation(it) }

        val ProjectDependency.jvmImpl
            get() = addKmpDependency("jvmMain", this) { implementation(it) }

        val ProjectDependency.androidImpl
            get() = addKmpDependency("androidMain", this) { implementation(it) }

        val ProjectDependency.iosImpl
            get() = addKmpDependency("iosMain", this) { implementation(it) }

        val ProjectDependency.wasmJsImpl
            get() = addKmpDependency("wasmJsMain", this) { implementation(it) }

        val ProjectDependency.backendImpl
            get() = jvmImpl

        val ProjectDependency.desktopImpl
            get() = jvmImpl

        val ProjectDependency.jvmTestFixtures: Unit
            get() {
                val dependencyPath = path
                addKmpDependency(
                    sourceSetName = "jvmTest",
                    notation = project.dependencies.project(
                        mapOf("path" to dependencyPath, "configuration" to "testFixturesApiElements"),
                    ),
                ) { compileOnly(it) }
                addKmpDependency(
                    sourceSetName = "jvmTest",
                    notation = project.dependencies.project(
                        mapOf("path" to dependencyPath, "configuration" to "testFixturesRuntimeElements"),
                    ),
                ) { runtimeOnly(it) }
            }

        val Provider<MinimalExternalModuleDependency>.commonImpl
            get() = addKmpDependency("commonMain", get()) { implementation(it) }

        val Provider<MinimalExternalModuleDependency>.commonTestImpl
            get() = addKmpDependency("commonTest", get()) { implementation(it) }

        val Provider<MinimalExternalModuleDependency>.jvmImpl
            get() = addKmpDependency("jvmMain", get()) { implementation(it) }

        val Provider<MinimalExternalModuleDependency>.jvmTest
            get() = addKmpDependency("jvmTest", get()) { implementation(it) }

        val Provider<MinimalExternalModuleDependency>.androidImpl
            get() = addKmpDependency("androidMain", get()) { implementation(it) }

        val Provider<MinimalExternalModuleDependency>.iosImpl
            get() = addKmpDependency("iosMain", get()) { implementation(it) }

        val Provider<MinimalExternalModuleDependency>.wasmJsImpl
            get() = addKmpDependency("wasmJsMain", get()) { implementation(it) }

        val Provider<MinimalExternalModuleDependency>.backendImpl
            get() = jvmImpl

        val Provider<MinimalExternalModuleDependency>.desktopImpl
            get() = jvmImpl

        val Provider<MinimalExternalModuleDependency>.runtimeOnly
            get() = addRuntimeOnlyDependency(get())

        val Provider<MinimalExternalModuleDependency>.testFixturesImpl
            get() = addRawConfigurationDependency("testFixturesImplementation", get())

        val Provider<MinimalExternalModuleDependency>.testFixturesApi
            get() = addRawConfigurationDependency("testFixturesApi", get())

        fun commonImpl(dep: Provider<MinimalExternalModuleDependency>) = dep.commonImpl
        fun commonTestImpl(dep: Provider<MinimalExternalModuleDependency>) = dep.commonTestImpl
        fun jvmImpl(dep: Provider<MinimalExternalModuleDependency>) = dep.jvmImpl
        fun jvmTest(dep: Provider<MinimalExternalModuleDependency>) = dep.jvmTest
        fun androidImpl(dep: Provider<MinimalExternalModuleDependency>) = dep.androidImpl
        fun iosImpl(dep: Provider<MinimalExternalModuleDependency>) = dep.iosImpl
        fun wasmJsImpl(dep: Provider<MinimalExternalModuleDependency>) = dep.wasmJsImpl
        fun backendImpl(dep: Provider<MinimalExternalModuleDependency>) = dep.backendImpl
        fun desktopImpl(dep: Provider<MinimalExternalModuleDependency>) = dep.desktopImpl
        fun jvmTestFixtures(dep: ProjectDependency) = dep.jvmTestFixtures
        fun testFixturesImpl(dep: Provider<MinimalExternalModuleDependency>) = dep.testFixturesImpl
        fun testFixturesApi(dep: Provider<MinimalExternalModuleDependency>) = dep.testFixturesApi

        fun impl(sourceSetName: String, dep: Provider<MinimalExternalModuleDependency>) =
            addKmpDependency(sourceSetName, dep.get()) { implementation(it) }

        fun impl(sourceSetName: String, dep: ProjectDependency) =
            addKmpDependency(sourceSetName, dep) { implementation(it) }

        fun runtimeOnly(sourceSetName: String, dep: Provider<MinimalExternalModuleDependency>) =
            addKmpDependency(sourceSetName, dep.get()) { runtimeOnly(it) }
    }

    /** Android app dependency receiver with regular Gradle configurations. */
    @ProjectDsl
    abstract class AndroidApp internal constructor() : DependenciesScope() {
        val ProjectDependency.implementation
            get() = addConfigurationDependency("implementation", this)

        val ProjectDependency.api
            get() = addConfigurationDependency("api", this)

        val ProjectDependency.compileOnly
            get() = addConfigurationDependency("compileOnly", this)

        val ProjectDependency.runtimeOnly
            get() = addRuntimeOnlyDependency(this)

        val ProjectDependency.debugImplementation
            get() = addConfigurationDependency("debugImplementation", this)

        val ProjectDependency.releaseImplementation
            get() = addConfigurationDependency("releaseImplementation", this)

        val ProjectDependency.testImplementation
            get() = addConfigurationDependency("testImplementation", this)

        val ProjectDependency.androidTestImplementation
            get() = addConfigurationDependency("androidTestImplementation", this)

        val Provider<MinimalExternalModuleDependency>.implementation
            get() = addConfigurationDependency("implementation", get())

        val Provider<MinimalExternalModuleDependency>.api
            get() = addConfigurationDependency("api", get())

        val Provider<MinimalExternalModuleDependency>.compileOnly
            get() = addConfigurationDependency("compileOnly", get())

        val Provider<MinimalExternalModuleDependency>.runtimeOnly
            get() = addRuntimeOnlyDependency(get())

        val Provider<MinimalExternalModuleDependency>.debugImplementation
            get() = addConfigurationDependency("debugImplementation", get())

        val Provider<MinimalExternalModuleDependency>.releaseImplementation
            get() = addConfigurationDependency("releaseImplementation", get())

        val Provider<MinimalExternalModuleDependency>.testImplementation
            get() = addConfigurationDependency("testImplementation", get())

        val Provider<MinimalExternalModuleDependency>.androidTestImplementation
            get() = addConfigurationDependency("androidTestImplementation", get())

        fun implementation(notation: Any) {
            addConfigurationDependency("implementation", notation)
        }

        fun api(notation: Any) {
            addConfigurationDependency("api", notation)
        }

        fun compileOnly(notation: Any) {
            addConfigurationDependency("compileOnly", notation)
        }

        fun runtimeOnly(notation: Any) {
            addRuntimeOnlyDependency(notation)
        }

        fun debugImplementation(notation: Any) {
            addConfigurationDependency("debugImplementation", notation)
        }

        fun releaseImplementation(notation: Any) {
            addConfigurationDependency("releaseImplementation", notation)
        }

        fun testImplementation(notation: Any) {
            addConfigurationDependency("testImplementation", notation)
        }

        fun androidTestImplementation(notation: Any) {
            addConfigurationDependency("androidTestImplementation", notation)
        }
    }
}

internal class ModuleDependenciesScopeImpl(
    override val project: Project,
) : DependenciesScope.Module() {
    override fun addRawConfiguration(configurationName: String, notation: Any) {
        project.dependencies.add(configurationName, notation)
    }

    override fun addPublicConfiguration(configurationName: String, notation: Any) {
        error(
            "`$configurationName` is not available in KMP dependency scopes. " +
                "Use `commonImpl`, `jvmImpl`, `androidImpl`, `iosImpl`, `wasmJsImpl`, or `impl(\"sourceSet\", ...)`.",
        )
    }

    override fun addRuntimeOnly(notation: Any) {
        addToSourceSet("jvmMain", notation) { runtimeOnly(it) }
    }

    override fun <T : Any> addToSourceSet(
        sourceSetName: String,
        notation: T,
        add: KotlinDependencyHandler.(T) -> Unit,
    ) {
        val kmp = project.extensions.findByType(KotlinMultiplatformExtension::class.java)
            ?: error("KMP extension is not configured for project '${project.path}'")

        val sourceSet = kmp.sourceSets.findByName(sourceSetName)
            ?: error("Source set '$sourceSetName' not found. Available: ${kmp.sourceSets.names.sorted()}")

        sourceSet.dependencies { add(notation) }
    }
}

internal class AndroidAppDependenciesScopeImpl(
    override val project: Project,
) : DependenciesScope.AndroidApp() {
    override fun addRawConfiguration(configurationName: String, notation: Any) {
        project.dependencies.add(configurationName, notation)
    }

    override fun addPublicConfiguration(configurationName: String, notation: Any) {
        project.dependencies.add(configurationName, notation)
    }

    override fun addRuntimeOnly(notation: Any) {
        project.dependencies.add("runtimeOnly", notation)
    }

    override fun <T : Any> addToSourceSet(
        sourceSetName: String,
        notation: T,
        add: KotlinDependencyHandler.(T) -> Unit,
    ) {
        error(
            "`$sourceSetName` dependencies are only available in KMP modules. " +
                "Use `implementation`, `api`, `compileOnly`, `runtimeOnly`, `debugImplementation`, `releaseImplementation`, `testImplementation`, or `androidTestImplementation` in Android app modules.",
        )
    }
}
