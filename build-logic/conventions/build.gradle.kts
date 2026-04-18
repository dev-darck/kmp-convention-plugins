plugins {
    `kotlin-dsl`
    `kotlin-dsl-precompiled-script-plugins`
}

dependencies {
    /**
     * workaround to make version catalog accessible in convention plugins
     * https://github.com/gradle/gradle/issues/15383
     */
    implementation(files(libs.javaClass.superclass.protectionDomain.codeSource.location))

    implementation(gradleApi())
    implementation(localGroovy())
    implementation(libs.gradle.agp)
    implementation(libs.gradle.kotlin)
    implementation(libs.gradle.kotlin.serialization.plugin)
    implementation(libs.gradle.compose.plugin)
    implementation(libs.gradle.detekt.plugin)
    implementation(libs.gradle.compose.compiler)
}
