/**
 * # Test Configuration
 *
 * Adds test framework dependencies based on the [io.github.kmpconventions.dsl.shared.TestScope] selection.
 *
 * - **Unit:** JUnit 4, kotlin-test, kotlinx-coroutines-test, MockK
 * - **UI:** Compose UI Test (common + junit4)
 * - **`tests()`:** Enables both sets by default
 * - **`tests { }`:** Must select `unit()` and/or `ui()`
 *
 * ## Customization
 *
 * - **Add a test library:** Add it to the appropriate `dependencies` block below.
 * - **Remove MockK:** Delete the `deps.mockk` line.
 */
package io.github.kmpconventions.internal.configure.feature

import io.github.kmpconventions.dsl.shared.TestScope
import io.github.kmpconventions.internal.gradle.deps
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.invoke
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** Adds test dependencies to the KMP module based on the given [TestScope] configuration. */
internal class TestingConfigurer(
    private val project: Project,
) {
    fun apply(scope: TestScope) {
        project.extensions.configure<KotlinMultiplatformExtension> {
            sourceSets {
                if (scope.enableUi) {
                    commonTest.dependencies {
                        implementation(project.deps.compose.ui.test)
                    }
                }

                findByName("jvmTest")?.dependencies {
                    if (scope.enableUi) {
                        implementation(project.deps.compose.ui.test.junit4)
                    }
                    if (scope.enableUnit) {
                        implementation(project.deps.junit)
                        implementation(project.deps.kotlinx.coroutines.test)
                        implementation(project.deps.kotlin.test)
                        implementation(project.deps.kotlin.testJunit)
                        implementation(project.deps.mockk)
                    }
                    implementation(project.deps.junit.platform.launcher)
                }
            }
        }
    }
}
