/**
 * DSL for selecting which test types to enable in a module.
 *
 * ```kotlin
 * tests()            // unit + UI
 * tests { unit() }   // only unit tests
 * tests { ui() }     // only Compose UI tests
 * ```
 *
 * An empty `tests { }` block is invalid: pick at least one test kind explicitly.
 */
package io.github.kmpconventions.dsl.shared

import io.github.kmpconventions.ProjectDsl

/** Controls which test framework dependencies are added to the module. */
@ProjectDsl
class TestScope internal constructor() {

    /** Whether unit test dependencies (JUnit, MockK, coroutines-test) should be added. */
    var enableUnit: Boolean = false
        private set

    /** Whether Compose UI test dependencies should be added. */
    var enableUi: Boolean = false
        private set

    internal fun enableAll() {
        enableUnit = true
        enableUi = true
    }

    /** Enables unit-test dependencies. */
    fun unit() {
        enableUnit = true
    }

    /** Enables Compose UI test dependencies. */
    fun ui() {
        enableUi = true
    }
}
