# Budget Ku — Budget Management & Money Tracker

[![CI](https://github.com/anangkur/budget-ku-public/actions/workflows/ci.yml/badge.svg)](https://github.com/anangkur/budget-ku-public/actions/workflows/ci.yml)
![Platform](https://img.shields.io/badge/platform-Android-green)
![Kotlin](https://img.shields.io/badge/kotlin-2.4.21-purple)
![License](https://img.shields.io/badge/license-MIT-blue)

<p align="center">
  <img src="app/src/main/res/drawable/budgetku_logo_512.png" alt="Budget Ku logo" width="100" height="100">
</p>

## What it is

Budget Ku is an open-source Android app for planning a budget as one or more **projects**, logging
**spending by category**, and keeping an eye on how much of each project is left — plus a feed of
business news. It is built as a multi-module Clean Architecture project, with accounts, cloud sync
and push notifications on Firebase.

## Why it exists

Most money-tracking apps ask you to log every transaction against a single monthly total. Budget Ku
is built the other way round: you define throwaway **budget projects** (a holiday, a renovation, a
month), give each project categories with their own limit, and then log spends against those
categories. The dashboard answers one question at a glance — how much of this project is left.

It is also a reference codebase: a deliberately explicit, framework-light Android app (XML +
ViewBinding, manual dependency injection, no Compose, no DI framework) whose module boundaries are
enforced by Gradle, not by convention.

## Features

- **Budget projects** — create projects with a title and a date range; each project tracks its own
  total.
- **Category budgets** — give every project categories (food, transport, …) with an amount limit.
- **Spend logging** — record a spend against a category; a built-in calculator handles the amount
  and the input is masked to Rupiah formatting.
- **Progress at a glance** — the dashboard shows remaining budget and a percentage per project.
- **News feed** — browse business/finance articles from [NewsAPI](https://newsapi.org).
- **Accounts** — email/password and Google Sign-In, profile editing, password reset (Firebase Auth).
- **Cloud sync** — budgets and images stored in Firebase Firestore and Storage, cached locally in
  Room so the app works offline.
- **Push, remote config, crash reporting** — Firebase Cloud Messaging, Remote Config, Analytics and
  Crashlytics.

## Screenshots

| Splash | Sign in | Home |
|---|---|---|
| <img src="screenshots/budgetku_splash.png" width="180"> | <img src="screenshots/budgetku_signin.png" width="180"> | <img src="screenshots/budgetku_home.png" width="180"> |

| New project | Project detail | New spend |
|---|---|---|
| <img src="screenshots/budgetku_add_project.png" width="180"> | <img src="screenshots/budgetku_detail_budget.png" width="180"> | <img src="screenshots/budgetku_add_spend.png" width="180"> |

## Install and run

Budget Ku is distributed as source, so installing it means building it from a fresh clone. You need
a device or emulator on Android 7.0 (API 24) or newer.

```bash
git clone https://github.com/anangkur/budget-ku-public.git
cd budget-ku-public
cp local.properties.example local.properties   # then set sdk.dir, see Local setup
./gradlew :app:installDebug                    # build and install on the connected device
```

The first build downloads Gradle and all dependencies and takes 6-10 minutes; later builds are
much faster. To build without installing, use `./gradlew :app:assembleDebug`; the APK lands in
`app/build/outputs/apk/debug/`.

Every file you have to supply yourself — the SDK path, the news API key, and the optional Firebase
configuration — is described in [Local setup](#local-setup).

## How to use it

1. **Sign in** with email/password or Google (needs your own `google-services.json`).
2. **Create a project** from the dashboard: title plus a start and end date.
3. **Add categories** to the project, each with a spending limit.
4. **Log a spend**: pick a category, type the amount (the calculator and Rupiah masking help), and
   optionally attach a photo of the receipt.
5. **Watch the dashboard**: remaining budget and percentage are recalculated from the categories.
6. **Read the news tab** for business and finance articles.

## Project structure

`rootProject.name = 'Budget Ku'`. The Gradle module graph is the architecture; each module has one
job and may only depend on the modules below it.

| Module | Responsibility |
|---|---|
| `:app` | Application entry point: splash, base activities/fragments/adapters, manual injection wiring, ViewModel factory, app-level mappers, utilities, calculator dialog and currency input. |
| `:features:dashboard` | Home screen with the list of budget projects. |
| `:features:budget` | Budget screens: add project, detail project, select category, detail spend. |
| `:features:auth` | Sign in, sign up, edit profile, forgot password. |
| `:features:news` | News list and detail. |
| `:presentation` | ViewModels for every screen plus the `*View` display models. |
| `:domain` | Domain models (`Project`, `CategoryProject`, `Spend`, `Article`, `User`), repository interfaces (`BudgetRepository`, `AuthRepository`, `ArticleRepository`) and the `resultLiveData` local-vs-remote read helper. |
| `:data` | Repository implementations (`BudgetDataRepository`, `AuthDataRepository`, `ArticleDataRepository`) plus the source contracts they fuse (`BudgetLocal`/`BudgetRemote`, `AuthLocal`/`AuthRemote`, `ArticleLocal`/`ArticleRemote`) and the `*DataStoreFactory` that picks a source. |
| `:local` | Room database, DAO, local entities, mappers, and the `*LocalRepository` implementations of the `:data` source contracts. |
| `:remote` | Retrofit services, DTOs, mappers, and the `*RemoteRepository` implementations of the `:data` source contracts (Firebase + REST), with `BaseDataSource` handling requests. |

The four feature modules are Android **dynamic features** of `:app`.

## Architecture

Features depend on `:presentation`, `:presentation` and `:data` depend on `:domain`, and `:data`
fuses the `:local` (Room) and `:remote` (Retrofit + Firebase) implementations behind the `:domain`
repository interfaces. The full design — every pattern, library and convention — is in
[docs/engineering/technical-spec.md](docs/engineering/technical-spec.md).

### Data flow

```
features/*  ──▶  presentation (ViewModels)  ──▶  domain (models + repository interfaces)
                                                      ▲
                                                      │ implements
                                                  data (repository implementations,
                                                        DataStore factories, fusion)
                                                    ▲                       ▲
                                                   │                       │
                              local (Room) ────────┘        remote (Retrofit + Firebase)
                              implements the source contracts in :data
```

`:local` and `:remote` depend on `:data` because `:data` owns the `*Local`/`*Remote` source
interfaces they implement; `:data` depends on `:domain` because it implements the repository
contracts. A feature never talks to `:local` or `:remote` directly — it only sees a `domain`
repository, wired up in `:app/injection`.

Three mapping layers are kept separate on purpose:

```
remote DTO / local entity  ──▶  domain model  ──▶  presentation *View model  ──▶  UI
```

Rules the code follows, and pull requests are expected to keep:

- A feature or ViewModel talks to a **`domain` repository interface** only. It never imports
  `:local` or `:remote`.
- All data access goes through a **`:data`** repository, which decides whether to read local or
  remote (`SingleSourceOfTruth`, `BaseDataSource`).
- Entity and DTO types never reach a view: they are mapped to a domain model, then to a `*View`
  display model.
- `:domain` holds models and contracts and has no UI or Android-view imports, **but** it is not yet
  framework-free: it currently depends on `androidx.lifecycle` (LiveData) and on the Firebase Auth,
  Firestore and Storage SDKs, and it owns the `resultLiveData` helper that performs the network
  call. That is a known deviation from the layering rule above, not a design goal — moving those
  calls into `:data` is tracked as follow-up work.
- Dependency injection is manual (`:app/injection`, `Injection.kt`, `ViewModelFactory`). No Hilt,
  Dagger or Koin.

## Local setup

### Requirements

| Tool | Version | Notes |
|---|---|---|
| JDK | 17 | The build targets Java 17; that is the highest target the Android toolchain accepts. |
| Android SDK | Platform 37, build-tools 37 | `compileSdk`/`targetSdk` are 37. |
| Android device/emulator | API 24+ | `minSdk` is 24. |
| Android Studio | current stable | Optional, but the easiest way to get the SDK. |
| Gradle | — | Use the wrapper (`./gradlew`); Gradle 9.9.2 is pinned with a SHA-256 checksum. |

### Files you supply

Everything machine- or account-specific is supplied by you and is gitignored.

| Setting | Where it goes | Required | What it enables |
|---|---|---|---|
| `sdk.dir` | `local.properties` (copy `local.properties.example`) | yes | Points Gradle at your Android SDK. |
| `NEWS_API_KEY` | `local.properties` | for the news feed | Read at build time and exposed as `BuildConfig.NEWS_API_KEY`; register at <https://newsapi.org/register>. Empty means the news screen shows a configuration error instead of calling the API. |
| Firebase project config | `app/google-services.json` (copy `app/google-services.json.example`) | for accounts, sync, push, analytics | Supplying the file applies the `google-services` and Crashlytics Gradle plugins and generates the Firebase resources. |
| Signed release | — | not needed to build | Release builds are unsigned and this repository ships no signing config: `./gradlew :app:assembleRelease` produces an unsigned APK, which is what CI builds. Add your own `signingConfig` in `app/build.gradle` locally if you need a signed build — no keystore or signing material is in this repository. |

Firebase is optional at build time: without `app/google-services.json` the app still compiles and
runs, but sign-in, cloud sync, push and analytics are disabled. Because the value of `NEWS_API_KEY`
is compiled into `BuildConfig`, rebuild after changing it.

`local.properties`, `app/google-services.json`, keystores (`*.jks`, `*.keystore`, `*.pepk`,
`*.p12`) and built artifacts (`*.aab`, `*.apk`) are listed in `.gitignore`. Do not commit them.

### Commands

From a fresh clone, with the files above in place:

```bash
./gradlew :app:assembleDebug      # debug APK at app/build/outputs/apk/debug/
./gradlew :app:installDebug       # install on the connected device
./gradlew testDebugUnitTest       # JVM unit tests (app/src/test)
./gradlew lint                    # Android lint — the CI gate is 0 errors
./gradlew :app:assembleRelease    # what CI builds; unsigned without your own signing config
```

[CONTRIBUTING.md](CONTRIBUTING.md#setup) covers the same ground from the point of view of a change
under review; the commands above are the complete fresh-clone recipe.

## Debugging

- **Logcat:** `adb logcat --pid=$(adb shell pidof -s com.anangkur.budgetku)`.
- **Database:** use Android Studio's App Inspection → Database Inspector on a debug build; the Room
  schema lives in `:local`.
- **Layouts:** XML + ViewBinding throughout (no Compose), so Layout Inspector and the XML preview
  work as usual.
- **Without a device:** non-UI logic runs on the JVM through `./gradlew testDebugUnitTest`
  (`app/src/test`), and layouts render in the Android Studio preview. UI changes still need an
  emulator or device — there is no screenshot or instrumentation harness yet.

The remaining recipes — a missing Firebase config, an empty news feed, network logging, and how to
reproduce and isolate a failing case — are in [CONTRIBUTING.md](CONTRIBUTING.md#debugging).

## How to contribute

Issues and pull requests are welcome. Development is **trunk-based**: `master` is the trunk and must
always build and pass CI, work happens on short-lived branches, and you rebase on `master` rather
than merging it back. The full guide — setup, branch model, commit convention, PR checklist and
review expectations — is in [CONTRIBUTING.md](CONTRIBUTING.md).

1. **Create an issue** describing the bug or the proposed change, using the bug report or feature
   request template.
2. Branch from `master` (`fix/short-topic`, `feat/short-topic`).
3. Commit and title the PR with [Conventional Commits](https://www.conventionalcommits.org/)
   (`fix(budget): round remaining amount before formatting`).
4. **Create a pull request** against `master` and fill in `.github/PULL_REQUEST_TEMPLATE.md`; CI runs
   lint, the unit tests and a release build on every PR.
5. Squash-merge once a maintainer approved and CI is green, then delete the branch.

Everyone participating is expected to follow the [Code of Conduct](CODE_OF_CONDUCT.md).

## Security

Do not open a public issue for a security problem — see [SECURITY.md](SECURITY.md) for the threat
model and the private reporting channel. Firebase client API keys are identifiers, not secrets;
real protection comes from the API restrictions in the owner's Google Cloud project and from
Firestore/Storage rules, which are not part of this repository.

## Third-party notices

Bundled assets and vendored sources are attributed in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)
(Comfortaa font under the SIL Open Font License 1.1, the calculator-dialog and currency-input
sources under Apache-2.0, and the Material Design icons under Apache-2.0).

## License

[MIT](LICENSE) © Anang Kurniawan
