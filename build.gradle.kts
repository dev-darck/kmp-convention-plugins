plugins {
    alias(libs.plugins.convention.project.dsl) apply false
    alias(libs.plugins.convention.desktop.app) apply false
    alias(libs.plugins.convention.android.app) apply false
    alias(libs.plugins.convention.module.api) apply false
    alias(libs.plugins.convention.module.impl) apply false
    id("convention-build")
}
