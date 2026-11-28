# Security Policy

## Supported versions

This is a side-project Android app distributed as source. Only the latest commit on `master` is
supported; there are no maintained release branches.

## Reporting a vulnerability

**Do not open a public issue for a security problem.**

Use GitHub's private vulnerability reporting on this repository:

1. Go to <https://github.com/anangkur/budget-ku-public/security/advisories/new>.
2. Describe the issue, the affected version or commit, and the steps to reproduce.

You can expect an acknowledgement within a week and a decision on a fix timeline after that. Please
give us a reasonable window to ship a fix before publishing details.

## Threat model — what this app can and cannot protect

Budget Ku is a **client-side Android app**. It has no server component of its own: data lives in
the user's Firebase project and in the device's Room database.

In scope — please report:

- **Credential leakage in the source tree.** Committed API keys, signing material, or service
  account credentials are treated as compromised and must be rotated by the maintainer.
- **Cleartext or downgraded traffic.** The app disables cleartext HTTP
  (`android:usesCleartextTraffic="false"`); a code path that bypasses this is a bug.
- **Injection and data exposure in the app process** — for example a `WebView` or `Intent` handler
  that lets another app read budget data, exported components that should not be exported, or
  file access outside the app sandbox.
- **Dependency vulnerabilities** with a realistic exploit path in this app.

Out of scope — not vulnerabilities of this project:

- **The Firebase client API key baked into an APK.** Google's Android API keys are identifiers, not
  secrets; every install of every Firebase Android app ships one. Protection comes from the API
  restrictions configured in the owner's Google Cloud project, not from hiding the key. Missing or
  wrong restrictions are worth reporting as a configuration issue, not as a leaked secret.
- **Attacks that require a rooted device or physical access with an unlocked bootloader.** The app
  does not claim to defend against a compromised OS.
- **The security of a self-hosted Firebase project.** Firestore and Storage security rules live in
  the Firebase console, not in this repository. If you self-host, review your own rules.
- **The news feed's third-party content** ([NewsAPI](https://newsapi.org)) and the accuracy of the
  articles it returns.

## What the project does to keep secrets out

- `google-services.json`, keystores (`*.jks`, `*.keystore`), Play signing exports (`*.pepk`),
  built bundles (`*.aab`, `*.apk`) and `local.properties` are gitignored.
- API keys are read at build time from `local.properties` and exposed through `BuildConfig`; no key
  is hardcoded in source.
- Firebase plugins are applied only when a developer supplies their own `google-services.json`.

## If you are forking or self-hosting

You must supply your own Firebase project and your own NewsAPI key. Do not reuse credentials you
find anywhere in this repository's history — anything that ever reached a public commit should be
assumed public and rotated.
