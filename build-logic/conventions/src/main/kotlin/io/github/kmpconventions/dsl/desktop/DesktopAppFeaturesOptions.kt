package io.github.kmpconventions.dsl.desktop

import io.github.kmpconventions.ProjectDsl
import io.github.kmpconventions.dsl.shared.TestScope

/** Optional feature toggles for Compose Desktop application modules. */
@ProjectDsl
class DesktopAppFeaturesOptions internal constructor() {
    internal var enableLogger: Boolean = false
    internal var enableResources: Boolean = false
    internal val testScope: TestScope = TestScope()
    internal var testsConfigured: Boolean = false

    /** Enables or disables the shared Kermit logger setup. */
    fun logger(enabled: Boolean = true) {
        enableLogger = enabled
    }

    /** Enables or disables Compose resource support for the desktop app. */
    fun resources(enabled: Boolean = true) {
        enableResources = enabled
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
