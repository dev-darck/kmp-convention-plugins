package io.github.kmpconventions.dsl.android

import com.android.build.api.dsl.ApplicationProductFlavor
import io.github.kmpconventions.ProjectDsl

/** Typed product-flavor DSL for Android application modules. */
@ProjectDsl
class AndroidFlavorOptions internal constructor() {
    internal val dimensions = linkedSetOf<String>()
    internal val flavors = linkedMapOf<String, AndroidFlavorSpec>()

    /** Declares an Android flavor dimension. */
    fun dimension(name: String) {
        val value = name.trim()
        require(value.isNotEmpty()) {
            "android.flavors.dimension(...) must not be blank"
        }
        dimensions += value
    }

    /** Creates or updates a typed Android product flavor. */
    fun flavor(
        name: String,
        block: AndroidFlavorSpec.() -> Unit = {},
    ) {
        val flavorName = name.trim()
        require(flavorName.isNotEmpty()) {
            "android.flavors.flavor(...) must not be blank"
        }
        val spec = flavors.getOrPut(flavorName) { AndroidFlavorSpec(flavorName) }
        spec.apply(block)
    }
}

/** Typed configuration for a single Android product flavor. */
@ProjectDsl
class AndroidFlavorSpec internal constructor(
    internal val name: String,
) {
    var dimension: String? = null
    var applicationId: String? = null
    var applicationIdSuffix: String? = null
    var versionCode: Int? = null
    var versionName: String? = null
    var versionNameSuffix: String? = null

    internal val configureBlocks = mutableListOf<ApplicationProductFlavor.() -> Unit>()

    /** Gives direct access to the underlying AGP `ApplicationProductFlavor`. */
    fun configure(block: ApplicationProductFlavor.() -> Unit) {
        configureBlocks += block
    }
}
