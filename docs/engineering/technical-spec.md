# Budget Ku — Technical Specification

**Status:** Active · **Module:** `Budget Ku` (Android) · **Updated:** See git history

This is the authoritative technical reference for the Budget Ku codebase — architecture, technical standards, design patterns, and the languages/frameworks/third-party libraries used. AI agents: read **AGENTS.md** first, then use this spec to reason about any change.

---

## 1. Overview

Budget Ku is an Android **budget & money-tracking** app. Users create budget projects, log spending by category, and read business news — with authentication, cloud sync, remote config, and push notifications delivered through **Firebase**. The codebase is organized as a **multi-module Clean Architecture** build with a strict separation between `presentation`, `domain`, and `data` (remote + local).

## 2. Module Architecture

The Gradle build (`rootProject.name = 'Budget Ku'`) splits code into focused modules to enforce boundaries.

| Module | Responsibility |
|--------|----------------|
| `:app` | Android entry point: splash, `BaseActivity`, injection wiring, utilities, calculator dialog + currency helper, mappers. |
| `:presentation` | View/ViewModel layer. Contains `presentation/features/*` (dashboard, budget, news) with their `{Screen}ViewModel`, plus `*View` display models. |
| `:features:dashboard` | Home/dashboard feature. |
| `:features:budget` | Budget screens: `DetailProject`, `AddProject`, `SelectCategory`, `DetailSpend`. |
| `:features:auth` | Auth screens: sign in/up, edit profile, forgot password. |
| `:features:news` | News feed feature. |
| `:domain` | Domain models (`Budget`, `Project`, `Category`, `Spend`, `Article`, `User`), `domain/repository/*` interfaces. No Android UI imports, but it does depend on LiveData (`resultLiveData`) and the Firebase Auth/Firestore/Storage SDKs today — a known deviation from strict purity, see §2 dependency rule. |
| `:data` | Data facade: implements repository interfaces by fusing remote + local sources (`BudgetDataRepository`, `AuthDataRepository`, `ArticleDataRepository`) with `BaseResultEntity` wrappers. |
| `:local` | Room persistence: `AppDatabase`, `AppDao`, `*LocalDataStore`, local entities/mappers. |
| `:remote` | Network layer: `remote/BaseDataSource.kt`, repository impls (`BudgetRemoteRepository`, `AuthRemoteRepository`, `NewsRemoteRepository`), DTO models. |

### Dependency / layering rule

```
features/*  ──▶  presentation (ViewModels)
presentation ──▶  domain (repository interfaces + models)
data ──▶  domain (implements the repository interfaces)
local ──▶  data (implements the *Local source contracts)   ·   remote ──▶  data (implements the *Remote source contracts)
```

- **`domain` owns models + repository interfaces** and the `resultLiveData` helper that performs the
  network call and emits local data. It has no Android UI imports, but it currently depends on
  LiveData and the Firebase SDKs — that is a known layering deviation, not a design goal.
- **`data` implements `domain` interfaces** and composes the `*Local`/`*Remote` source contracts it
  declares, through `*DataStoreFactory`, exposing `BaseResultEntity` (success/loading/error)
  outcomes.
- **`local` and `remote` implement the source contracts declared in `:data`**, which is why they
  depend on `:data` rather than the other way round.
- **`presentation` and `features` depend on `domain`**, mapping domain models → `*View` display
  models, never touching sockets/db directly.
- **`:injection`** (in `:app`) wires the graph; a manual DI approach (no Hilt/Dagger/Koin).

## 3. Design Patterns

| Pattern | Where | Notes |
|---------|-------|-------|
| **Clean Architecture** | Module split (presentation/domain/data/local/remote) | Enforced by Gradle module boundaries + dependency rule above. |
| **MVVM** | `presentation/features/*/{Screen}ViewModel` + Activities | ViewModels expose `LiveData`; views observe. E.g. `HomeViewModel`, `DetailProjectViewModel`. |
| **Repository** | `:data`, `:remote/:local` repository impls | Domain interfaces implemented across remote/local. |
| **Single source of truth** | `domain/SingleSourceOfTruthStrategy.kt` (`resultLiveData`) + `:data` `*DataStoreFactory` | `resultLiveData` performs the call and emits local data; the factory decides whether a read goes to the remote or the local source. |
| **DataStore** | `:data/source/budget/*LocalDataStore`, `*RemoteDataStore` | Concrete access to each data source. |
| **Mapper** | `:remote`, `:local`, `:presentation`, `:app` mappers | DTO/entity → domain → view-model mapping layers. |
| **Base class reuse** | `base/` (app), `BaseDataSource`, `BaseResult*` | Shared scaffolding and standardized request/result handling. |
| **Singleton (Firebase)** | Firebase SDK singletons | Direct SDK usage; no DI framework. |
| **Service (REST)** | `:remote` Retrofit services | Network endpoints. |
| **ViewBinding** | All XML screens | `viewBinding` enabled. |

> **No DI framework.** Wiring is manual via an injection package. Introducing Hilt/Koin would be a deliberate architectural decision requiring discussion.

## 4. Language & Framework Configuration

- **Language:** Kotlin `2.4.21` (built-in Kotlin support in AGP 9 — the `kotlin-android` plugin is no longer applied).
- **Android Gradle:** AGP `9.5.2`, Gradle `9.9.2` via the wrapper (distribution SHA-256 pinned in `gradle-wrapper.properties`).
- **SDK levels:** `minSdk 24`, `compileSdk 37`, `targetSdk 37` (per `Config` in `buildSrc`). `minSdk 24` is the floor declared by `androidx.navigation` 2.10.
- **JVM target:** Java 17 — the highest target the Android toolchain (D8/R8) accepts today.
- **Annotation processing:** KSP `2.3.14` (Room compiler). kapt is not used; Jetifier is gone.
- **ViewBinding:** enabled across modules.
- **Google/Firebase plugins:** `com.google.gms.google-services` `4.6.0` and `com.google.firebase:firebase-crashlytics-gradle` `3.0.8`, both applied **only when `app/google-services.json` exists**, so a clean clone builds without Firebase config.
- **UI paradigm:** XML layouts + Activities/fragments. *No Jetpack Compose.*
- **Reactive state:** LiveData + ViewModel + Lifecycle (`lifecycle` 2.11.1).
- **Navigation:** AndroidX Navigation Component `2.10.2`.
- **Version catalog:** centralized in `buildSrc/.../Depedencies.kt` as `Versions`/`Deps` constants (referenced as `Deps.*` / `Config.*`).

## 5. Third-Party Libraries

Versions are declared once in `buildSrc/src/main/java/Depedencies.kt` (`Versions` + `Deps`) and
referenced as `Deps.*` from module build files. There is no `libs.versions.toml`.

### Networking
| Library | Version | Purpose |
|---------|---------|---------|
| Retrofit (`retrofit`, `converter-gson`) | 3.0.0 | REST client for the news API. |
| OkHttp (`okhttp`, `logging-interceptor`) | 5.5.1 | HTTP engine + debug logging. |

### Persistence & Storage
| Library | Version | Purpose |
|---------|---------|---------|
| Room (`room-ktx`, `room-compiler` via KSP) | 2.8.5 | Local database in `:local`. |
| Firebase Firestore | from `firebase-bom` 35.2.0 | Cloud document store. |
| Firebase Storage | from `firebase-bom` 35.2.0 | Cloud media storage. |

### Firebase / Cloud Services
Versions come from the Firebase BOM `35.2.0`, except the Gradle plugins.

| Library | Version | Purpose |
|---------|---------|---------|
| firebase-analytics | BOM | Analytics. |
| firebase-auth | BOM | Authentication (email + Google). |
| firebase-messaging | BOM | Push notifications. |
| firebase-config | BOM | Remote config. |
| firebase-crashlytics (Gradle plugin `firebase-crashlytics-gradle`) | 3.0.8 | Crash reporting. |
| play-services-auth (`googleAuth`) | 21.0.0 | Google Sign-In. 22.0.0 removes the legacy `GoogleSignIn` API this app uses; migrating to Credential Manager is a separate change. |

In-App Messaging was dropped: the app never called it.

### Image Loading & UI
| Library | Version | Purpose |
|---------|---------|---------|
| Coil | 2.7.0 | Compose-free image loading (`imageView.load(...)`). |
| Glide | 5.0.10 | AndroidX Glide, substituted for the Glide 4.9 that imagepicker 2.2.0 still declares. |
| circleimageview | 3.1.0 | Circular avatars. |
| Android Image Picker | 2.2.0 | Pick images (JitPack publishes no artifact for 3.x). |
| Android Image Cropper | 4.5.0 | Crop picked images. |
| Material Calendar View | 1.9.2 | Date selection. |
| ExpandableLayout | 2.9.2 | Expandable sections (JitPack serves it by tag only). |
| Material-Loading-Button | 0.0.1 | Loading-state buttons. |
| androidx material | 1.14.0 | Material components. |
| Calculator dialog / Currency EditText | vendored source | `app/.../calcDialog` and `app/.../currencyEditText`, attributed in `THIRD_PARTY_NOTICES.md`. |

### AndroidX / Architecture
| Library | Version | Purpose |
|---------|---------|---------|
| appcompat | 1.8.0 | Support. |
| constraintlayout | 2.2.2 | Layout. |
| swiperefreshlayout | 1.2.0 | Pull-to-refresh. |
| lifecycle (`runtime-ktx`, `viewmodel-ktx`, `livedata-ktx`) | 2.11.1 | ViewModel + LiveData. |
| navigation (`fragment-ktx`, `ui-ktx`) | 2.10.2 | Navigation (in `:features:news`). |
| kotlinx-coroutines (`core`, `android`) | 1.11.0 | Async work. |

### Testing
| Library | Version | Purpose |
|---------|---------|---------|
| junit | 4.13.2 | JVM unit tests (`app/src/test`). |
| androidx.test (`runner`, `rules`) | 1.7.0 | Instrumented tests. |
| espresso-core | 3.7.0 | UI assertions. |

## 6. Data Sources

| Source | Responsibility |
|--------|----------------|
| **Firebase Auth + Google Sign-In** | Identity & login. |
| **Firebase Firestore / Storage** | Cloud-synced budget, user, and media data. |
| **REST services** (`:remote`) | Business/news data via Retrofit. |
| **Room local DB** (`:local`) | Offline cache + single source of truth store. |

## 7. Testing Strategy

- **Unit tests** for pure logic that does not need a device (JUnit 4, `app/src/test`). Currently
  the mappers, e.g. `ProjectMapperTest` over budget totals, remaining amount and progress.
- **Instrumented tests** with AndroidX Test + Espresso for UI flows (dependency and
  `androidTest` source sets are wired; no suites are committed yet).
- **CI** (`.github/workflows/ci.yml`) runs `lint`, `testDebugUnitTest` and `assembleRelease` on every
  push to `master` and every pull request.
- **Firebase-backed flows** handled via SDK; keep keys/`google-services.json` out of VCS.

## 8. Conventions & Standards

- **Package root:** `com.anangkur.budgetku`.
- **Module-per-layer boundaries must be respected** — feature changes should not reach into `:local`/`:remote` directly; go through `:domain` interfaces + `:data`.
- **Display models** (`*View` in `:presentation`) are distinct from domain models — preserve the mapper boundaries.
- **Add library versions to `buildSrc/.../Deps.kt`** and the root build; don't inline versions.
- **Never commit `google-services.json` or API keys.**
- **No direct pushes to `master`:** feature branch → PR → CI green → merge. See `CONTRIBUTING.md`.

## 9. Build Commands

```bash
./gradlew :app:assembleDebug     # build debug APK
./gradlew :app:installDebug      # install to connected device
./gradlew testDebugUnitTest      # run unit tests
./gradlew lint                   # Android lint (gate: 0 errors)
./gradlew :app:assembleRelease   # release build, as built in CI (unsigned without a signing config)
```

## 10. Related Documents

- [../README.md](../../README.md) — project overview, screenshots, license.
- [../AGENTS.md](../../AGENTS.md) — mandatory agent onboarding.
