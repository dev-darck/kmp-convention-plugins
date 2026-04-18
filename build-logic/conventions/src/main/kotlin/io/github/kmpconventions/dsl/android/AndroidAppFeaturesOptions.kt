package io.github.kmpconventions.dsl.android

import io.github.kmpconventions.ProjectDsl

/** Optional feature toggles for Android application modules. */
@ProjectDsl
class AndroidAppFeaturesOptions internal constructor() {
    internal var enableLogger: Boolean = false

    /** Enables or disables the shared Kermit logger setup for Android-only code. */
    fun logger(enabled: Boolean = true) {
        enableLogger = enabled
    }
}
