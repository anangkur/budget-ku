## What changed

<!-- One or two sentences. Link the issue: "Closes #123". -->

## Why

<!-- The problem this solves. -->

## How it was verified

<!-- Commands you ran and what they returned. Example:
./gradlew testDebugUnitTest  -> BUILD SUCCESSFUL, 4 tests
./gradlew lint               -> 0 errors
./gradlew :app:assembleDebug -> BUILD SUCCESSFUL
-->

## Checklist

- [ ] Scope is a single logical change; no unrelated edits.
- [ ] Module boundaries respected (features → `:domain` only; data access through `:data`).
- [ ] `./gradlew :app:assembleDebug` and `./gradlew testDebugUnitTest` pass.
- [ ] `./gradlew lint` reports no errors.
- [ ] New dependency versions added to `buildSrc/src/main/java/Depedencies.kt`.
- [ ] No secrets, `google-services.json`, keystores or built artifacts staged.
- [ ] Docs updated if behaviour or setup changed.
- [ ] PR title follows Conventional Commits (`feat(scope): subject`).
