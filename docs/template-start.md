# Template Start Guide

Use this path when you want this repository to be the starting point of a new KMP project.

## 1. Keep the starter shape or adapt it intentionally

The repository already models a small but complete starter layout:

```text
android-app/
desktop-app/
core/
  greeting/
    api/
    impl/
build-logic/
config/
docs/
```

You can keep this shape exactly or expand it with more roots such as `feature/`, but do it intentionally. The conventions expect module roots to be declared in `gradle.properties`, not hardcoded in `settings.gradle.kts`.

## 2. Keep the root build wiring

If you started from this repository, the root files are already wired correctly. If you are copying the starter into another repo, keep these two files aligned with the template.

### `settings.gradle.kts`

```kotlin
pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "your-project"

plugins {
    id("convention-settings")
}
```

### `build.gradle.kts`

```kotlin
plugins {
    alias(libs.plugins.convention.project.dsl) apply false
    alias(libs.plugins.convention.desktop.app) apply false
    alias(libs.plugins.convention.android.app) apply false
    alias(libs.plugins.convention.module.api) apply false
    alias(libs.plugins.convention.module.impl) apply false
    id("convention-build")
}
```

## 3. Set module discovery for your actual layout

The starter defaults are:

```properties
convention.module.roots=core,android-app,desktop-app
```

If you later add more top-level groups, extend the list explicitly:

```properties
convention.module.roots=core,feature,android-app,desktop-app
```

If your repo is flat and modules live directly under the root, use:

```properties
convention.module.roots=.
```

## 4. Set project defaults

Recommended first edits in `gradle.properties`:

```properties
android.namespace=com.yourcompany
android.compileSdk=35
android.minSdk=24
android.targetSdk=35
convention.android.lint.abortOnError=true
```

Recommended first edits in `version.properties`:

```properties
version.major=0
version.minor=1
version.patch=0
version.build=1
```

`version.build` is also the default Android `versionCode`. The resolved root version becomes the default Android `versionName`.

## 5. Replace the reference modules with your own

The starter modules are real modules, not a detached demo. Replace them gradually:

- rename `com.example.*` packages
- replace `core/greeting/api` with your first public shared module
- replace `core/greeting/impl` with the corresponding implementation module
- point `android-app` and `desktop-app` at your real shared modules

## 6. Create modules with the DSL

### Shared public API

```kotlin
moduleApi {
    module {
        targets {
            defaults()
        }
    }
    dependencies {
        lib.kotlinx.coroutines.core.commonImpl
    }
}
```

### Shared implementation

```kotlin
moduleImpl {
    module {
        features {
            logger()
            tests()
        }
        android {
            lint {
                warningsAsErrors(true)
            }
        }
    }
    dependencies {
        projects.core.auth.api.commonImpl
    }
}
```

`logger()` uses a shared Kermit logger API from `commonMain`, so it stays valid when the module later grows Android, iOS, backend, or Wasm targets.

The default JVM level for Android, desktop, and JVM/KMP compilation comes from `convention.jvm.toolchain` in `gradle.properties`. Override it per shared module only when a module really needs a different bytecode level:

```kotlin
moduleImpl {
    module {
        jvmToolchain(17)
    }
}
```

### Customized target matrix

```kotlin
moduleImpl {
    module {
        targets {
            none()
            android()
            ios()
            backend()
            wasmJs()
        }
        features {
            serialization()
        }
    }
    dependencies {
        impl("wasmJsMain", lib.kotlinx.coroutines.core)
    }
}
```

### Android app

```kotlin
androidApp {
    features {
        logger()
    }
    android {
        namespace = "com.yourcompany.android"
        applicationId = "com.yourcompany.android"
        flavors {
            dimension("environment")
            flavor("dev") {
                applicationIdSuffix = ".dev"
                versionNameSuffix = "-dev"
            }
            flavor("prod")
        }
        lint {
            warningsAsErrors(true)
        }
    }
    dependencies {
        projects.core.auth.api.implementation
    }
}
```

### Desktop app

```kotlin
desktopApp {
    application {
        mainClass = "com.yourcompany.desktop.MainKt"
    }
    features {
        resources()
        tests()
    }
    buildConfig {
        packageName = "com.yourcompany.desktop"
    }
    dependencies {
        projects.core.auth.api.jvmImpl
    }
}
```

For the full DSL surface, use [DSL Reference](dsl-reference.md).

## 7. Validate early

Run:

```powershell
.\gradlew build
```

If the codebase is still moving, you can temporarily reduce rollout pressure with:

```properties
convention.detekt.enforceOnCheck=false
```

If Android lint needs project-specific exceptions, keep them in properties or typed Android DSL:

```properties
convention.android.lint.disable=OldTargetApi
```
