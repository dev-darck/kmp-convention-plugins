/**
 * # DSL Entry Points
 *
 * Top-level functions that you call in your module's `build.gradle.kts`.
 * Each one applies the corresponding convention plugin and opens a
 * typed DSL block for additional configuration.
 *
 * | Function       | Use for                         |
 * |----------------|---------------------------------|
 * | `desktopApp`   | Desktop Compose application     |
 * | `androidApp`   | Android Compose application     |
 * | `moduleApi`    | Shared KMP library (public API) |
 * | `moduleImpl`   | Shared KMP library (internal)   |
 */
import io.github.kmpconventions.dsl.android.AndroidAppScope
import io.github.kmpconventions.dsl.android.AndroidAppScopeImpl
import io.github.kmpconventions.dsl.desktop.DesktopAppScope
import io.github.kmpconventions.dsl.desktop.DesktopAppScopeImpl
import io.github.kmpconventions.dsl.module.ModuleApiScope
import io.github.kmpconventions.dsl.module.ModuleApiScopeImpl
import io.github.kmpconventions.dsl.module.ModuleImplScope
import io.github.kmpconventions.dsl.module.ModuleImplScopeImpl
import io.github.kmpconventions.internal.convention.AndroidAppConfigurator
import io.github.kmpconventions.internal.convention.DesktopAppConfigurator
import io.github.kmpconventions.internal.convention.ModuleConfigurator
import org.gradle.api.Project

private const val PROJECT_DSL_PLUGIN_ID = "convention-project-dsl"

/** Creates a [ModuleApiScope] for the given project and applies the collected shared-module conventions. */
internal fun Project.moduleApiScope(
    block: ModuleApiScope.() -> Unit,
) {
    val scope = ModuleApiScopeImpl()
    scope.block()
    ModuleConfigurator(this).apply(scope.snapshot())
}

/** Creates a [ModuleImplScope] for the given project and applies the collected shared-module conventions. */
internal fun Project.moduleImplScope(
    block: ModuleImplScope.() -> Unit,
) {
    val scope = ModuleImplScopeImpl()
    scope.block()
    ModuleConfigurator(this).apply(scope.snapshot())
}

/** Creates an [AndroidAppScope] for the given project and applies the collected Android app conventions. */
internal fun Project.androidAppScope(block: AndroidAppScope.() -> Unit) {
    val scope = AndroidAppScopeImpl()
    scope.block()
    AndroidAppConfigurator(this).apply(scope.snapshot())
}

/** Creates a [DesktopAppScope] for the given project and applies the collected desktop app conventions. */
internal fun Project.desktopAppScope(block: DesktopAppScope.() -> Unit) {
    val scope = DesktopAppScopeImpl()
    scope.block()
    DesktopAppConfigurator(this).apply(scope.snapshot())
}

/** Configures a Compose Desktop application module. */
fun Project.desktopApp(block: DesktopAppScope.() -> Unit = {}) {
    pluginManager.apply(PROJECT_DSL_PLUGIN_ID)
    desktopAppScope(block)
}

/** Configures an Android Compose application module (AGP 9+ compatible — separate module). */
fun Project.androidApp(block: AndroidAppScope.() -> Unit = {}) {
    pluginManager.apply(PROJECT_DSL_PLUGIN_ID)
    androidAppScope(block)
}

/** Configures a KMP library module with explicit API visibility (for public APIs). */
fun Project.moduleApi(block: ModuleApiScope.() -> Unit = {}) {
    pluginManager.apply(PROJECT_DSL_PLUGIN_ID)
    moduleApiScope(block)
}

/** Configures a KMP library module for internal implementation details. */
fun Project.moduleImpl(block: ModuleImplScope.() -> Unit = {}) {
    pluginManager.apply(PROJECT_DSL_PLUGIN_ID)
    moduleImplScope(block)
}
