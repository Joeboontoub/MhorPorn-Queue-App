# AGENTS.md

Instructions for AI coding agents (Claude Code, Codex, Cursor, Copilot…) working in this repository.
Humans: start with [CONTRIBUTING.md](CONTRIBUTING.md), which covers the same ground in more detail.

## What this is

MhorPorn Queue: the patient Android app (Java) of the hospital queue system
[MhorPorn-Queue-System](https://github.com/Joeboontoub/MhorPorn-Queue-System). Patients book a queue, watch its
status live (STOMP over WebSocket) and get push alerts (Firebase Cloud Messaging) when it is nearly their turn.
Stack: Java 11 source level, Android SDK min 26 / target 37, AGP 9, Gradle (Kotlin DSL, version catalog),
Material, Retrofit + Gson, OkHttp, Firebase Messaging.

## Commands

| Task                                   | Command                                                   |
| -------------------------------------- | --------------------------------------------------------- |
| Build, unit tests, lint (what CI runs) | `./gradlew assembleDebug testDebugUnitTest lintDebug`     |
| Bilingual docs check                   | `node scripts/check-bilingual.mjs`                        |
| Phone over USB reaches the local server | `usb-connect-server.bat` (`adb reverse tcp:8080 tcp:8080`) |

Requirements: Android Studio (or the Android SDK), JDK 25 for the Gradle daemon, `app/google-services.json` from your
own Firebase project, and Node.js 24 for the docs check. Only the template unit tests exist so far; for behaviour
changes, run the app against a local server and try the flow.

## Where things live

- `app/src/main/java/com/jojocode/mhorporn/`: `MainActivity` (booking), `StatusActivity` (status), `api/` (Retrofit,
  live updates), `data/BookingStore` (keeps only the queue token), `notify/` (FCM service, notification channel).
- `app/build.gradle.kts`: reads the server URL from `server.properties` (not in git) into `BuildConfig.SERVER_URL`.
- `gradle/libs.versions.toml`: all dependency versions.

## Rules (and why)

1. **Never commit `app/google-services.json`, `server.properties`, `local.properties`, keystores or real patient
   data.** Why: the repository is public; a signing key lets anyone ship fake updates, and patient data is protected
   by law (PDPA).
2. **Store nothing personal on the phone.** `BookingStore` keeps only the random queue token. Why: a lost phone must
   reveal no more than a queue status.
3. **Keep the API in step with the server.** A change to `MhorPornApi` or a request/response class needs the matching
   change in MhorPorn-Queue-System. Why: the two are released separately.
4. **Release builds must use HTTPS** (`usesCleartext` is `false` for release). Only debug may use HTTP.
5. **Never replace `gradle/wrapper/gradle-wrapper.jar` by hand.** Use `./gradlew wrapper --gradle-version <v>`.
   Why: CI checks the jar against Gradle's official checksum for the version in `gradle-wrapper.properties`.
6. **Everything on GitHub is bilingual: Thai first, then English.**
   - README.md, CONTRIBUTING.md, SECURITY.md: one file each, English under `<a id="english"></a>`, same headings in
     both languages (`scripts/check-bilingual.mjs` enforces this in CI).
   - PR and issue bodies: Thai, `---`, English. PR/issue templates and label descriptions are bilingual.
   - PR titles and commit subjects: `English / ไทย`, imperative, under ~72 characters. If both do not fit, English
     subject and Thai as the first body line. Commit bodies: Thai, then English. PRs are squash-merged.
   - English only: branch names, label names, CI job names, code comments and this file.
     Dependabot PR titles are English only too; write bilingual comments on them.
   Why: teammates who are not strong in English must be able to follow every change; separate translations drift.
7. **Do not weaken the repository protection.** Keep CI least-privilege (`permissions: contents: read`), without
   secrets or deploy steps, keep actions pinned to full commit SHAs, keep the wrapper check, and do not remove the
   `check-build` job, which the `main` ruleset requires. Why: the repository is public.
8. **Ask the maintainer before anything hard to undo or visible to others**: publishing or sharing a build, creating
   or using a signing keystore, pushing, force-pushing, deleting files or branches, and merging pull requests.
   Explain what will happen and wait for a yes; approval for one action does not cover the next.
   Why: an installed app cannot be recalled, a lost or leaked signing key cannot be replaced for the same app, and a
   force push can lose work that no new commit brings back.

## Workflow

- Never commit to `main` (a ruleset enforces it). Branch as `feature/…`, `fix/…`, `docs/…` or `chore/…`, then open
  a pull request. PRs are squash-merged; branches are deleted after merge.
- One topic per PR. Fill in the PR template (Thai, then English).
