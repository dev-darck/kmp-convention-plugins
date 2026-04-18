package io.github.kmpconventions.dsl.module

import io.github.kmpconventions.ProjectDsl
import io.github.kmpconventions.dsl.shared.TestScope

/** Feature toggles available for shared library modules configured via `moduleApi` / `moduleImpl`. */
@ProjectDsl
class ModuleFeaturesOptions internal constructor() {
    internal var enableCompose: Boolean = false
    internal var enableLogger: Boolean = false
    internal var enableSerialization: Boolean = true
    internal var enableTestFixtures: Boolean = false
    internal val testScope: TestScope = TestScope()
    internal var testsConfigured: Boolean = false

    /** Enables or disables Compose Multiplatform support for the module. */
    fun compose(enabled: Boolean = true) {
        enableCompose = enabled
    }

    /** Enables or disables the shared Kermit logger setup. */
    fun logger(enabled: Boolean = true) {
        enableLogger = enabled
    }

    /** Enables or disables Kotlin serialization support. */
    fun serialization(enabled: Boolean = true) {
        enableSerialization = enabled
    }

    /** Enables or disables Gradle `testFixtures` support for the module. */
    fun testFixtures(enabled: Boolean = true) {
        enableTestFixtures = enabled
    }

    /** Enables both unit and UI test dependency sets. */
    fun tests() {
        testsConfigured = true
        testScope.enableAll()
    }

    /** Selects the enabled test kinds explicitly. */
    fun tests(block: TestScope.() -> Unit) {
        testsConfigured = true
        testScope.apply(block)
    }
}
