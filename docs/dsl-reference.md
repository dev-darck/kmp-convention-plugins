# DSL Reference

This document describes the public DSL surface that module build scripts are expected to use.

## Top-Level Entry Points

| Entry point | Use for |
|---|---|
| `moduleApi` | Shared KMP library with explicit API enabled |
| `moduleImpl` | Shared KMP library without explicit API |
| `androidApp` | Android application module |
| `desktopApp` | Compose Desktop application module |

## Shared Modules

`moduleApi` and `moduleImpl` intentionally share the same shape. The difference is policy: `moduleApi` enables explicit API by default.

```kotlin
moduleApi {
    module { }
    dependencies { }
    detekt { }
    buildConfig { }
    custom { }
}
```

### `module { ... }`

Available nested blocks:

- `targets { ... }`
- `features { ... }`
- `android { ... }`
- `jvmToolchain(Int)`

### `targets { ... }`

Target controls for KMP library modules:

- `defaults()`
- `all()`
- `none()`
- `onlyJvm()`
- `onlyAndroid()`
- `onlyIos()`
- `onlyWasmJs()`
- `jvm()`
- `desktop()`
- `backend()`
- `android()`
- `ios()`
- `mobile()`
- `wasmJs()`
- `withoutJvm()`
- `withoutAndroid()`
- `withoutIos()`
- `withoutWasmJs()`

`defaults()` means JVM + Android + iOS.

`desktop()` and `backend()` do not create separate Kotlin targets. They declare JVM usage intent on top of the same JVM target, so the shared module can expose clearer dependency aliases such as `desktopImpl` and `backendImpl`.

### `features { ... }`

Shared module feature toggles:

- `compose()`
- `logger()`
- `serialization()`
- `testFixtures()`
- `tests()`
- `tests { unit() }`
- `tests { ui() }`

Behavior of `tests`:

- `tests()` enables unit + UI test dependencies
- `tests { unit() }` enables only unit tests
- `tests { ui() }` enables only UI tests
- empty `tests { }` is invalid

`logger()` adds Kermit to `commonMain`, so the same logger API can be used from shared Android, iOS, JVM, JS, and Wasm code.

### `android { ... }`

Android-specific overrides for shared library modules:

```kotlin
moduleImpl {
    module {
        android {
            lint {
                warningsAsErrors(true)
                disable("OldTargetApi")
            }
        }
    }
}
```

Available lint options:

- `abortOnError(Boolean)`
- `warningsAsErrors(Boolean)`
- `checkDependencies(Boolean)`
- `checkReleaseBuilds(Boolean)`
- `disable(vararg issueIds)`
- `enable(vararg issueIds)`
- `checkOnly(vararg issueIds)`

### `jvmToolchain(Int)`

Overrides the shared JVM level for one module only:

```kotlin
moduleImpl {
    module {
        jvmToolchain(17)
    }
}
```

If you do not override it, the conventions use `convention.jvm.toolchain` from `gradle.properties`.

### `dependencies { ... }` in shared modules

Shared modules use source-set-aware dependency receivers.

Supported project and catalog shortcuts:

- `commonImpl`
- `commonTestImpl`
- `jvmImpl`
- `jvmTest`
- `androidImpl`
- `iosImpl`
- `wasmJsImpl`
- `backendImpl`
- `desktopImpl`
- `runtimeOnly`
- `testFixturesImpl`
- `testFixturesApi`
- `jvmTestFixtures`

Generic source-set wiring is also available:

```kotlin
dependencies {
    impl("iosMain", projects.core.auth.api)
    impl("wasmJsMain", lib.kotlinx.coroutines.core)
    impl("jvmMain", lib.kotlinx.coroutines.core)
}
```

## Android Applications

```kotlin
androidApp {
    features { }
    android { }
    dependencies { }
    detekt { }
    custom { }
}
```

### `features { ... }`

Android app features:

- `logger()`

`logger()` adds Kermit to the Android app module so Android-only code can use the same logger API as shared KMP code.

### `android { ... }`

Available options:

- `namespace`
- `applicationId`
- `versionCode`
- `versionName`
- `flavors { ... }`
- `lint { ... }`
- `configure { ... }`

`lint { ... }` supports the same API as shared modules.

`configure { ... }` gives direct access to `ApplicationExtension` for project-specific Android wiring.

Version defaults are centralized:

- `version.build` from `version.properties` becomes the default Android `versionCode`
- the resolved root version becomes the default Android `versionName`
- `android.versionCode` / `android.versionName` in `gradle.properties` are optional fallbacks

### `flavors { ... }`

Typed product flavors for Android apps:

```kotlin
androidApp {
    android {
        flavors {
            dimension("environment")
            flavor("dev") {
                applicationIdSuffix = ".dev"
                versionNameSuffix = "-dev"
            }
            flavor("prod")
        }
    }
}
```

Available flavor fields:

- `dimension`
- `applicationId`
- `applicationIdSuffix`
- `versionCode`
- `versionName`
- `versionNameSuffix`
- `configure { ... }`

Rules:

- if no dimension is declared, the conventions use a single default dimension automatically
- if multiple dimensions are declared, each flavor must pick one explicitly
- a flavor cannot set both `applicationId` and `applicationIdSuffix`
- a flavor cannot set both `versionName` and `versionNameSuffix`

### `dependencies { ... }` in Android apps

Android apps use regular Gradle configurations:

- `implementation`
- `api`
- `compileOnly`
- `runtimeOnly`
- `debugImplementation`
- `releaseImplementation`
- `testImplementation`
- `androidTestImplementation`

Both property-style and function-style usage are supported:

```kotlin
dependencies {
    projects.core.auth.api.implementation
    lib.androidx.activity.compose.implementation
    debugImplementation(libs.androidx.compose.ui.tooling)
}
```

## Desktop Applications

```kotlin
desktopApp {
    application { }
    features { }
    dependencies { }
    detekt { }
    buildConfig { }
    custom { }
}
```

### `application { ... }`

Direct access to the Compose Desktop `JvmApplication` DSL, for example:

```kotlin
desktopApp {
    application {
        mainClass = "com.example.desktop.MainKt"
    }
}
```

### `features { ... }`

Desktop app features:

- `logger()`
- `resources()`
- `tests()`
- `tests { unit() }`
- `tests { ui() }`

`logger()` uses the same Kermit-based setup as shared modules.

### `dependencies { ... }` in desktop apps

Desktop apps use the same source-set-aware dependency receiver as shared modules, typically `jvmImpl`, `desktopImpl`, and `runtimeOnly`.

## `buildConfig { ... }`

Available in `moduleApi`, `moduleImpl`, and `desktopApp`.

```kotlin
buildConfig {
    packageName = "com.example.app"
    common { string("APP_NAME", "MyApp") }
    debug { string("API_URL", "https://dev.example.com") }
    release { string("API_URL", "https://api.example.com") }
}
```

The block can only be configured once per module.

Available field builders:

- `string(name, value)`
- `boolean(name, value)`
- `int(name, value)`
- `long(name, value)`

`packageName` is required.
