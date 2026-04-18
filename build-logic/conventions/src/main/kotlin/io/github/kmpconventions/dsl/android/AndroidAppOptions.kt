package io.github.kmpconventions.dsl.android

import com.android.build.api.dsl.ApplicationExtension
import io.github.kmpconventions.ProjectDsl

/** Android application-specific configuration layered on top of the convention defaults. */
@ProjectDsl
class AndroidAppOptions internal constructor() {
    var namespace: String? = null
    var applicationId: String? = null
    var versionCode: Int? = null
    var versionName: String? = null

    internal val lintOptions = AndroidLintOptions()
    internal val flavorOptions = AndroidFlavorOptions()
    internal val configureBlocks = mutableListOf<ApplicationExtension.() -> Unit>()

    /** Overrides Android lint settings for this app module. */
    fun lint(block: AndroidLintOptions.() -> Unit = {}) {
        lintOptions.apply(block)
    }

    /** Declares typed Android product flavors for this app module. */
    fun flavors(block: AndroidFlavorOptions.() -> Unit) {
        flavorOptions.apply(block)
    }

    /** Gives direct access to the underlying AGP `ApplicationExtension`. */
    fun configure(block: ApplicationExtension.() -> Unit) {
        configureBlocks += block
    }
}
