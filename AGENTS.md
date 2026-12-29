# AGENTS.md

## What this repo is

Morphe patch repository (Kotlin patches built with Gradle).

- Patches: `patches/src/main/kotlin/**`
- Built bundle: `patches/build/libs/patches-*.mpp`
- Compatibility metadata: `patches/src/main/kotlin/**/shared/Constants.kt`
- Build metadata: `patches/build.gradle.kts`

## Basic workflow

1. Inspect the APK (`aapt dump badging`, `unzip -l`). Record package name, version name, version code, and file type.
2. Find the code that implements the target behavior:
   - Smali/dex: use fingerprints or smali patches.
   - `assets/index.android.bundle`: read `.agents/skills/react-native-hermes/SKILL.md` first.
   - Server-side checks: stop; local patching usually cannot unlock them.
3. Prefer upstream app source to identify the exact gate/function names and expected behavior. Never guess names or offsets.
4. Implement the smallest reliable patch. Parse structured formats; never hardcode offsets from one APK.
5. Build and apply the patch to the APK. Verify the patched output, not just compilation.
6. Remove example/template patches and update compatibility metadata for the app.

## Build and test commands

```bash
GRADLE_USER_HOME=$PWD/tmp/gradle-home ./gradlew buildAndroid
```

Use `GRADLE_USER_HOME=$PWD/tmp/gradle-home` only if the default Gradle home is not writable.

Apply a built patch with Morphe Desktop CLI:

```bash
java -jar morphe-desktop.jar patch \
  -p patches/build/libs/patches-1.0.0.mpp \
  -o tmp/patched.apk --unsigned -f app.apk
```

Install/test the patched APK on a device or emulator with `adb install -r tmp/patched.apk`.

## Repo and release workflow

- Develop on the `dev` branch. Commits with `feat:` or `fix:` publish a prerelease; `chore:` does not.
- Use semantic commit messages (`feat:`, `fix:`, `chore:`); release automation depends on them.
- For a stable release, merge `dev` into `main` (merge commit, do not squash). Let `.github/workflows/release.yml` publish; do not manually upload releases.
- Do not force-push semantic release commits. If a release is broken, publish a new release instead of rewriting it.
- Do not modify existing release scripts unless needed; modify `release.yml`/`.releaserc` instead of creating new scripts.
- Optional release signing: run `./gradlew generateSigningKey`, commit `morphe-signing.pub`, and add `morphe-signing.key` as the `MORPHE_SIGNING_KEY` GitHub Actions secret. Never commit the private key.

## Rules

- Do not manually edit generated files (`patches-list.json`, `patches-bundle.json`, `PATCHES.md`, `CHANGELOG.md`) except when the repo workflow explicitly says to generate them.
- Patches must fail with a clear error if the target cannot be found.
- Keep patches version-scoped unless a version-independent fingerprint or parser is proven safe.
- Put scratch files in `tmp/` (ignored by git).
