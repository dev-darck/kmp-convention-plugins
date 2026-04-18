# kmp-convention-plugins

Reusable multi-module project template with typed Gradle conventions for Android, desktop, and shared modules.

This repository is meant to make multi-module project setup less painful:

- shared modules use a strict KMP DSL instead of ad-hoc Gradle wiring
- Android and desktop apps get their own typed receivers instead of one generic scope
- versioning, JVM level, Android defaults, lint, and module discovery stay centralized
- the same structure works both as a starter project and as a source of reusable build logic

## What It Is

This is not a generic build framework and not a big plugin platform.

It is an opinionated template for repositories that want:

- a clean multi-module layout
- reusable Gradle conventions
- a small public DSL surface
- a migration path from manual Gradle scripts to typed conventions

## Public DSL

| Entry point | Use for |
|---|---|
| `moduleApi` | Shared KMP library with explicit API enabled |
| `moduleImpl` | Shared KMP library for internal implementation |
| `androidApp` | Android application module |
| `desktopApp` | Compose Desktop application module |

The DSL is intentionally strict:

- shared modules and apps use different receivers
- dependency scopes are typed by module family
- Android-only options stay under `android { ... }`
- project-specific escape hatches still go through `custom { ... }`

## Repository Shape

The repository itself is the template:

```text
kmp-convention-plugins/
├── android-app/
├── desktop-app/
├── core/
│   └── greeting/
│       ├── api/
│       └── impl/
├── build-logic/
├── config/
├── docs/
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── version.properties
```

The top-level modules are not a detached demo layer. They are the reference project shape.

## Centralized Defaults

The template keeps common project rules in one place instead of spreading them across modules.

### Module discovery

`gradle.properties` controls which roots are scanned:

```properties
convention.module.roots=core,android-app,desktop-app
```

### JVM level

Java, Kotlin/JVM, Android Kotlin, and desktop runtime toolchains share one default:

```properties
convention.jvm.toolchain=21
```

Shared modules can still override it per module:

```kotlin
moduleImpl {
    module {
        jvmToolchain(17)
    }
}
```

### Android app versioning

Android app defaults come from `version.properties`:

- `version.build` becomes the default Android `versionCode`
- the resolved root version becomes the default Android `versionName`
- `android.versionCode` / `android.versionName` in `gradle.properties` stay available as fallbacks

### Logging

`logger()` uses Kermit:

- in shared modules it is added to `commonMain`
- in `androidApp` it is added to the app module directly

## How To Use It

### As a starter project

Use the repository as the base for a new project:

1. rename `com.example.*` packages and app IDs
2. replace `core/greeting/*` with your real modules
3. keep the existing root wiring and conventions
4. expand the module roots only when your structure actually grows

Start here:

- [Template Start Guide](docs/template-start.md)
- [DSL Reference](docs/dsl-reference.md)

### As reusable build logic

Copy the reusable infrastructure into an existing repository:

- `build-logic/`
- `config/detekt/`
- `gradle/libs.versions.toml`
- the relevant parts of `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, and `version.properties`

Then migrate modules gradually to:

- `moduleApi`
- `moduleImpl`
- `androidApp`
- `desktopApp`

Start here:

- [Migration Guide](docs/migration-guide.md)
- [DSL Reference](docs/dsl-reference.md)

## Design Rules

- `build-logic/` is reusable infrastructure
- `core/`, `android-app/`, and `desktop-app/` are the reference template modules
- `custom {}` is allowed, but it should stay the exception, not the main API
- Android flavors belong in `androidApp { android { flavors { ... } } }`
- Android lint policy belongs in properties and typed DSL, not in hardcoded workarounds inside core conventions

## Requirements

- JDK 21
- Gradle 8.x+
- Android SDK for `android-app`
