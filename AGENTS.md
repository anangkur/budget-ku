# AGENTS.md — Budget Ku

**Mandatory onboarding for any agent working in `budget-ku`.** Read this (and the linked docs) before touching anything.

## What this project is
An Android **budget & money-tracking app**: budget projects, category spending, and a business news feed — with Firebase auth, cloud sync, push, remote config, and crash reporting. Built on a **multi-module Clean Architecture** (`app`/`presentation`/`features/*`/`domain`/`data`/`local`/`remote`).

## Non-negotiable rules
1. **No direct pushes to `master`.** Feature branch → PR → review → merge. Turn on branch protection where the hosting plan allows it; otherwise the rule is enforced by process discipline.
2. **Respect the module boundaries.** Feature/presentation code talks to `domain` interface only. Never reach from a feature directly into `:local` or `:remote`. All data access goes through `:data` repository implementations that fuse local + remote.
3. **Keep `domain` free of UI code and of new framework dependencies.** `:domain` owns the models, the repository interfaces and `SingleSourceOfTruthStrategy`, and has no Android UI imports — but it is **not** framework-free today: `domain/build.gradle` pulls in LiveData and the Firebase Auth/Firestore/Storage SDKs, and `domain/.../Const.kt` reads a `BuildConfig` field. That is a known deviation from strict purity, not a design goal (see `technical-spec.md` §2). Don't add new framework dependencies there; move an existing one into `:data` when you touch it.
4. **Preserve the mapper boundaries.** Remote DTO / local entity → domain model → `*View` display model. Don't leak entities into views or view models.
5. **Never commit `google-services.json`, Firebase keys, or credentials.** Firebase is optional at build time (copy `app/google-services.json.example`), but the real file and any keys are secrets.
6. **Add library versions to `buildSrc/src/main/java/Depedencies.kt`** (`Versions`/`Config`/`Deps`), not inline.
7. **Don't fabricate** credentials, user data, or service configuration — in code, tests, or docs.

## Quick commands
```bash
./gradlew :app:assembleDebug   # build debug APK
./gradlew :app:installDebug    # install to device
./gradlew test                 # run unit tests
```

## Repo layout (multi-module)
```
:features/dashboard   home / dashboard
:features/budget      DetailProject, AddProject, SelectCategory, DetailSpend
:features/auth        SignIn, SignUp, EditProfile, ForgotPassword
:features/news        news feed
:presentation         ViewModels + *View display models (presentation/features/*)
:domain               models, repository interfaces, SingleSourceOfTruthStrategy (LiveData + Firebase today — see rule 3)
:data                 fuses local+remote into repositories (Budget/Auth/ArticleDataRepository)
:local                Room db (AppDatabase, AppDao, local entities)
:remote               Retrofit services, DTOs, remote repositories (BudgetRemoteRepository, ...)
:app                  entry point, base classes, injection wiring, helpers
```

## Key files to know
| File | Purpose |
|------|---------|
| `domain/.../SingleSourceOfTruthStrategy.kt` | Decides local vs remote reads — central to data flow. |
| `domain/.../repository/*.kt` | Repository contracts (`BudgetRepository`, `AuthRepository`, `ArticleRepository`). |
| `data/.../*DataRepository.kt` | Implements contracts by combining local + remote. |
| `remote/.../BaseDataSource.kt` | Network request handling helper. |
| `local/.../db/AppDatabase.kt`, `dao/AppDao.kt` | Room persistence. |
| `presentation/features/*/{Screen}ViewModel.kt` | Per-screen logic. |
| `buildSrc/src/main/java/Depedencies.kt` | Central `Versions`/`Config`/`Deps` versions. |
| `app/google-services.json` | **Secrets — never commit** (expected locally; see `app/google-services.json.example`). |

## Tech stack at a glance
Kotlin 2.4.21 (AGP 9 built-in Kotlin support, the `kotlin-android` plugin is no longer applied) · AGP 9.5.2 · Gradle 9.9.2 (wrapper) · minSdk 24 / compileSdk 37 / targetSdk 37 · Java 17 · KSP 2.3.14 · ViewBinding · Retrofit 3.0.0 + OkHttp 5.5.1 · Room 2.8.5 (KSP) · Coil 2.7.0 · Glide 5.0.10 · Firebase BOM 35.2.0 (Auth, Firestore, Storage, Messaging, Analytics, Remote Config, Crashlytics) · play-services-auth 21.0.0 (Google Sign-In) · Navigation Component 2.10.2 · MVVM + LiveData + Coroutines.

## Doc map
| Area | Start here |
|---|---|
| Project overview | [README.md](README.md) |
| Architecture & libraries | [docs/engineering/technical-spec.md](docs/engineering/technical-spec.md) |
| Agent rules | AGENTS.md (this file) |

## When in doubt
- **Architecture questions** → `technical-spec.md` §2–3.
- **Which layer a change belongs to** → follow the dependency rule in `technical-spec.md` §2.
- **Adding a library** → add to `buildSrc/.../Depedencies.kt`, update spec §5, note in PR.
