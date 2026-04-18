/**
 * # DSL Marker
 *
 * Prevents accidental access to outer-scope receivers inside nested DSL blocks.
 *
 * Every DSL class in the convention plugins ([io.github.kmpconventions.dsl.module.ModuleApiScope],
 * [io.github.kmpconventions.dsl.module.ModuleImplScope], [io.github.kmpconventions.dsl.android.AndroidAppScope],
 * [io.github.kmpconventions.dsl.desktop.DesktopAppScope], [io.github.kmpconventions.dsl.shared.DependenciesScope],
 * [io.github.kmpconventions.dsl.module.BuildConfigOptions], [io.github.kmpconventions.dsl.shared.TestScope])
 * is annotated with this marker.
 *
 * If you create a new DSL class, annotate it with `@ProjectDsl` to keep the scoping rules consistent.
 */
package io.github.kmpconventions

/**
 * Marks all convention-plugin DSL classes so that Kotlin enforces proper scoping.
 */
@DslMarker
annotation class ProjectDsl
