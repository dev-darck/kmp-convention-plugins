# Migration Guide

Use this mode when you already have a project and want to adopt the convention plugins gradually instead of rewriting everything at once.

This path is about reusing the infrastructure, not copying the starter modules. For migration, treat `build-logic/`, `config/`, and the root Gradle wiring as the reusable layer.

## Migration Strategy

The intended rollout is incremental:

1. Copy the shared build logic into the existing repo.
2. Wire root settings and version catalog.
3. Point module discovery at your current module layout.
4. Migrate one module at a time to `moduleApi`, `moduleImpl`, `androidApp`, or `desktopApp`.
5. Keep project-specific logic in `custom {}` until it can be extracted into reusable conventions.

## 1. Copy only the infrastructure

Copy these paths into the existing repo:

- `build-logic/`
- `config/detekt/`
- `gradle/libs.versions.toml`

Then merge the relevant parts of:

- `settings.gradle.kts`
- `build.gradle.kts`
- `gradle.properties`
- `version.properties`

## 2. Point discovery to your real modules

This is the key migration change. You no longer have to edit `build-logic` just to change includes.

### Common layouts

```properties
# Existing repo with conventional roots
convention.module.roots=core,feature,shared,apps

# Existing repo with modules directly under root
convention.module.roots=.

# Existing repo with a mix of roots plus a few explicit paths
convention.module.roots=core,feature,mobile
convention.module.includes=:legacy:payments,:apps:android-app
```

Notes:

- `.` scans the repository root.
- `build-logic` and `buildSrc` are skipped automatically.
- Increase `convention.module.maxDepth` if modules are nested deeper than 3 levels.

## 3. Keep quality gates rollout-friendly

On an old codebase, forcing Detekt through every `check` task on day one is usually too aggressive.

Start with:

```properties
convention.detekt.enforceOnCheck=false
```

Then re-enable it after the migrated modules are stable:

```properties
convention.detekt.enforceOnCheck=true
```

Android lint is now configured the same way for Android app modules and Android KMP targets:

```properties
convention.android.lint.abortOnError=true
convention.android.lint.disable=OldTargetApi
```

## 4. Migrate one module at a time

### Before

```kotlin
plugins {
    kotlin("multiplatform")
    id("com.android.library")
}

kotlin {
    androidTarget()
    jvm()
    iosX64()
    iosArm64()
    iosSimulatorArm64()
}
```

### After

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

If the old module does not fit the default JVM + Android + iOS preset, keep the same entry point and adjust the nested module spec:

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
        android {
            lint {
                disable("OldTargetApi")
            }
        }
    }
}
```

If something is not covered yet, keep it in `custom {}`:

```kotlin
moduleImpl {
    custom {
        tasks.register("legacyCompatibilityCheck") {
            doLast { println("still needed during migration") }
        }
    }
}
```

## 5. Pick the right convention per module

- `moduleApi`: public KMP library, explicit API enabled
- `moduleImpl`: internal KMP library
- `androidApp`: standalone Android application module
- `desktopApp`: Compose Desktop app

For the exact nested DSL surface, dependency receivers, and test toggles, use [DSL Reference](dsl-reference.md).

## 6. Namespace and app IDs

For library modules the conventions derive Android namespace from:

```properties
android.namespace=com.yourcompany
```

For Android app modules keep explicit values in the module itself:

```kotlin
androidApp {
    android {
        namespace = "com.yourcompany.android"
        applicationId = "com.yourcompany.android"
        lint {
            warningsAsErrors(true)
        }
    }
}
```

## 7. When to extract custom logic back into the template

After migrating a few modules, look for repeated `custom {}` blocks. Those are good candidates for new feature toggles in the `build-logic/conventions` sources and the typed app/module scopes.

That keeps the migration safe at the start, and the template cleaner over time.
