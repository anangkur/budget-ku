# Contributing to Budget Ku

Thanks for taking the time to contribute. This document covers what you need to build the app,
how to get a change merged, and what a reviewer will look for. The project overview — what the app
is, what it does and how to install it — is in [README.md](README.md).

By participating you agree to follow our [Code of Conduct](CODE_OF_CONDUCT.md).

## Ways to contribute

- **Report a bug** — open an issue with the
  [bug report template](.github/ISSUE_TEMPLATE/bug_report.yml). Include the Android version, device,
  and the exact steps that reproduce it.
- **Propose a feature** — open an issue with the
  [feature request template](.github/ISSUE_TEMPLATE/feature_request.yml) before writing code, so we
  can agree on scope first.
- **Send a pull request** — fixes and small improvements are welcome without a prior issue.
- **Report a vulnerability** — do **not** open a public issue. Follow [SECURITY.md](SECURITY.md).

## Opening an issue

Use one of the two templates in `.github/ISSUE_TEMPLATE/`:

| Template | File | Use for |
|---|---|---|
| Bug report | `bug_report.yml` | something in the app does not work as expected |
| Feature request | `feature_request.yml` | a change or a new capability |

Blank issues are disabled in `.github/ISSUE_TEMPLATE/config.yml`, and that config routes security
reports to a private advisory instead. One issue per problem; a bug report should say what you did,
what happened, what you expected, and your Android version and device.

## Opening a pull request

1. Branch from `master` (see the branching model below).
2. Push the branch and open a PR against `master`. A draft PR is fine while the work is in progress.
3. Fill in `.github/PULL_REQUEST_TEMPLATE.md`: what changed, why, and how you verified it. Link the
   issue with `Closes #123` when there is one.
4. Make sure CI is green — it runs lint, the unit tests and a release build on every pull request.
5. Request review. A maintainer approves the PR; review comments are addressed on the same branch
   with additional commits, not a new PR.

## Setup

Requirements, the files you have to create, and the fresh-clone build commands are in
[README.md → Local setup](README.md#local-setup); that table is the single source of truth for
`sdk.dir`, `NEWS_API_KEY`, `app/google-services.json` and signing. What is specific to a change
under review is below.

### Build and test

Run the build, test and lint commands from
[README.md → Commands](README.md#local-setup); they are the complete recipe and are not repeated here.

What matters for a change under review:

- The build has to work on a fresh clone with only `local.properties` filled in — no local state, no
  `app/google-services.json` checked in.
- `./gradlew lint` is a CI gate and must report **0 errors**.
- CI (`.github/workflows/ci.yml`) runs lint, `testDebugUnitTest` and `assembleRelease` on every pull
  request, so all three have to pass before merge.
- A cold build takes 6-10 minutes; later builds are much faster.

### Debugging

- **Logcat** — filter on the package name: `adb logcat --pid=$(adb shell pidof -s com.anangkur.budgetku)`.
- **Layout issues** — enable `Layout Inspector` in Android Studio; every screen uses XML +
  ViewBinding, no Compose.
- **Firebase flows** — run against your own Firebase project. Check `google-services.json` was
  actually picked up: the `google-services` Gradle task only runs when the file exists, so a
  missing file silently disables auth/sync/push rather than failing the build.
- **Empty news feed** — `NEWS_API_KEY` was empty in `local.properties` at build time; the value is
  compiled into `BuildConfig`, so rebuild after setting it.
- **Network** — `:remote` adds an OkHttp `HttpLoggingInterceptor` at `Level.BODY` in
  `ApiService` (`remote/src/main/java/com/anangkur/budgetku/remote/ApiService.kt`). It is not gated
  on build type, so release builds log request and response bodies too — treat captured logs as
  sensitive. Response DTOs are mapped to domain models before reaching a ViewModel, so log at the
  repository boundary.
- **Room** — the database is created in `:local` (`AppDatabase`, `AppDao`); use Android Studio's
  App Inspection → Database Inspector against a debug build.
- **Without a device** — non-UI code runs on the JVM: `./gradlew testDebugUnitTest` picks up
  `app/src/test` (see `mapper/ProjectMapperTest.kt`), so a mapper or repository logic problem can be
  reproduced and fixed without installing the app. Layouts render in the Android Studio preview;
  there is no screenshot or instrumentation harness yet, so UI work needs an emulator.
- **Reproducing a failing case** — reproduce on a debug build first, capture the logcat run from app
  start (not just the failing screen), and check whether `app/google-services.json` and
  `NEWS_API_KEY` were present in that particular build before blaming the code path.

## Branching model — trunk-based

`master` is the trunk and must always build and pass CI.

1. Branch from `master` and keep the branch short-lived (days, not weeks).
2. Rebase on `master` rather than merging it back in — a linear history keeps review readable.
3. Open a pull request early; a draft PR is fine while the work is in progress.
4. Merge with a squash merge once CI is green and a maintainer approved. The PR title becomes the
   commit message, so it must follow the convention below.
5. Delete the branch after merging.

Branch naming: `<type>/<short-topic>`, e.g. `fix/spend-rounding`, `feat/category-filter`,
`docs/readme-rewrite`.

## Commit and PR titles — Conventional Commits

Commit messages and PR titles follow [Conventional Commits](https://www.conventionalcommits.org/):

```
<type>(<optional scope>): <subject in the imperative mood>
```

| Type | Use for |
|---|---|
| `feat` | a user-visible feature |
| `fix` | a bug fix |
| `docs` | documentation only |
| `refactor` | behaviour-preserving restructure |
| `test` | tests only |
| `build` / `ci` | Gradle, dependencies, workflows |
| `chore` | maintenance with no production effect |

Scopes match the module or area: `app`, `domain`, `data`, `local`, `remote`, `presentation`,
`features/budget`, `build`, `ci`, `docs`.

Example: `fix(budget): round remaining amount before formatting`.

## Pull request checklist

Before you request review, confirm:

- [ ] The change is one logical unit and stays inside its stated scope.
- [ ] Module boundaries hold: features talk to `:domain` interfaces, never to `:local`/`:remote`
      directly; all data access goes through a `:data` repository.
- [ ] `./gradlew :app:assembleDebug` and `./gradlew testDebugUnitTest` pass locally.
- [ ] `./gradlew lint` reports no **errors** (warnings are triaged, not required to be zero).
- [ ] New library versions are added to `buildSrc/src/main/java/Depedencies.kt`, not inline.
- [ ] No secrets, `google-services.json`, keystores, or built artifacts are staged
      (`git status` before you commit).
- [ ] Docs (`README.md`, `docs/engineering/technical-spec.md`) are updated if behaviour or setup
      changed.
- [ ] The PR description says what changed and how you verified it.

## Review and merge

CI runs `lint`, unit tests and a release build on every pull request; a red CI run is not
reviewable. A maintainer reviews the diff, and once the PR is approved and CI is green it is
squash-merged into `master` and the branch deleted. Approvals are not carried over a force-push —
if you rebase, expect the review to be re-confirmed.

## Related documents

- [README.md](README.md) — what the app is, how to install and use it, project structure.
- [docs/engineering/technical-spec.md](docs/engineering/technical-spec.md) — architecture, patterns,
  libraries and conventions in detail.

## License

By contributing you agree that your contributions are licensed under the [MIT License](LICENSE).
