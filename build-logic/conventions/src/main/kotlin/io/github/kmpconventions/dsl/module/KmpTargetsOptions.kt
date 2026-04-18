package io.github.kmpconventions.dsl.module

import io.github.kmpconventions.ProjectDsl

/** Configures which KMP targets should be created for a library module. */
@ProjectDsl
class KmpTargetsOptions internal constructor() {
    internal var enableJvm: Boolean = true
    internal var enableAndroid: Boolean = true
    internal var enableIos: Boolean = true
    internal var enableWasmJs: Boolean = false
    internal var enableGenericJvmUsage: Boolean = true
    internal var enableDesktopUsage: Boolean = false
    internal var enableBackendUsage: Boolean = false

    /** Restores the default shared-library matrix: JVM + Android + iOS. */
    fun defaults() {
        enableJvm = true
        enableAndroid = true
        enableIos = true
        enableWasmJs = false
        enableGenericJvmUsage = true
        enableDesktopUsage = false
        enableBackendUsage = false
    }

    /** Enables every supported target and every JVM usage alias. */
    fun all() {
        enableJvm = true
        enableAndroid = true
        enableIos = true
        enableWasmJs = true
        enableGenericJvmUsage = true
        enableDesktopUsage = true
        enableBackendUsage = true
    }

    /** Disables every target and JVM usage alias so the matrix can be rebuilt explicitly. */
    fun none() {
        enableJvm = false
        enableAndroid = false
        enableIos = false
        enableWasmJs = false
        enableGenericJvmUsage = false
        enableDesktopUsage = false
        enableBackendUsage = false
    }

    /** Keeps only the generic JVM target enabled. */
    fun onlyJvm() {
        none()
        jvm()
    }

    /** Keeps only the Android target enabled. */
    fun onlyAndroid() {
        none()
        android()
    }

    /** Keeps only the iOS target family enabled. */
    fun onlyIos() {
        none()
        ios()
    }

    /** Keeps only the Wasm/JS target enabled. */
    fun onlyWasmJs() {
        none()
        wasmJs()
    }

    /** Enables the generic JVM target and its shared `jvmMain`/`jvmTest` source sets. */
    fun jvm() {
        enableJvm = true
        enableGenericJvmUsage = true
    }

    /** Marks the module as consumed by desktop code while still using the JVM target. */
    fun desktop() {
        enableJvm = true
        enableDesktopUsage = true
    }

    /** Marks the module as consumed by backend code while still using the JVM target. */
    fun backend() {
        enableJvm = true
        enableBackendUsage = true
    }

    /** Enables the Android target. */
    fun android() {
        enableAndroid = true
    }

    /** Enables the iOS target family. */
    fun ios() {
        enableIos = true
    }

    /** Convenience alias for enabling both Android and iOS. */
    fun mobile() {
        enableAndroid = true
        enableIos = true
    }

    /** Enables the Wasm/JS target. */
    fun wasmJs() {
        enableWasmJs = true
    }

    /** Disables the JVM target and every JVM usage alias. */
    fun withoutJvm() {
        enableJvm = false
        enableGenericJvmUsage = false
        enableDesktopUsage = false
        enableBackendUsage = false
    }

    /** Disables the Android target. */
    fun withoutAndroid() {
        enableAndroid = false
    }

    /** Disables the iOS target family. */
    fun withoutIos() {
        enableIos = false
    }

    /** Disables the Wasm/JS target. */
    fun withoutWasmJs() {
        enableWasmJs = false
    }

    internal fun hasAnyTarget(): Boolean =
        enableJvm || enableAndroid || enableIos || enableWasmJs

    internal fun hasJvmCompatibleTarget(): Boolean = enableJvm

    internal fun hasUiCapableTarget(): Boolean =
        enableAndroid || enableIos || enableWasmJs || enableGenericJvmUsage || enableDesktopUsage
}
