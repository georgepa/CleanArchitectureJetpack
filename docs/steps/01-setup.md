# Step 1: Networking setup + Mockoon

## Goal

By the end of this step:
- Mockoon serves `GET /api/users` on your PC.
- The emulator can reach it (checked in the emulator's browser).
- The project has the libraries for networking, JSON and Compose ViewModels, and still builds.

No architecture code yet. This step is the plumbing.

## Concepts

### Version catalog (`gradle/libs.versions.toml`)
You may know this already. All versions live in one file, and modules refer to them as
`libs.xxx`. Three sections:
- `[versions]`: version numbers
- `[libraries]`: `group:name` + version ref → used as `implementation(libs.some.lib)`
- `[plugins]`: Gradle plugins → used as `alias(libs.plugins.some.plugin)`

A dash in the alias becomes a dot in Kotlin: `retrofit-converter` → `libs.retrofit.converter`.

### Why kotlinx.serialization instead of Gson/Moshi?
It's Kotlin-first: it understands nullability and default values, and works by compile-time code
generation (a compiler **plugin**) instead of reflection. That's why it needs a Gradle plugin
as well as a library.

### AGP 9 note
AGP 9 has Kotlin support built in, so there's no `org.jetbrains.kotlin.android` plugin (look at
`app/build.gradle.kts`: only `android.application` and `kotlin.compose`). Kotlin compiler plugins
like serialization are still added separately, using the **same version as Kotlin** (`kotlin` in the catalog).

## Tasks

### 1. Mockoon
1. Create a new environment, e.g. `CleanArchitectureJetpack`, port **3004**.
2. Add a route: `GET /api/users`, status 200, body = contents of
   [`docs/mockoon/users.json`](../mockoon/users.json).
3. Start the environment and open `http://localhost:3004/api/users` in your PC browser.

### 2. Dependencies (`gradle/libs.versions.toml` + `app/build.gradle.kts`)
Add (Android Studio will suggest newer versions if they exist):

| What | Coordinates | Suggested version |
|------|-------------|-------------------|
| Retrofit | `com.squareup.retrofit2:retrofit` | 3.0.0 |
| Retrofit kotlinx converter | `com.squareup.retrofit2:converter-kotlinx-serialization` | same as Retrofit |
| OkHttp logging | `com.squareup.okhttp3:logging-interceptor` | 5.x |
| kotlinx JSON | `org.jetbrains.kotlinx:kotlinx-serialization-json` | 1.9.x |
| ViewModel for Compose | `androidx.lifecycle:lifecycle-viewmodel-compose` | reuse `lifecycleRuntimeKtx` |
| Lifecycle for Compose | `androidx.lifecycle:lifecycle-runtime-compose` | reuse `lifecycleRuntimeKtx` |
| **Plugin**: serialization | `org.jetbrains.kotlin.plugin.serialization` | `version.ref = "kotlin"` |

Remember: the plugin is declared in the catalog, registered in the **root** `build.gradle.kts`
with `apply false` (look at how `kotlin.compose` is done), and applied in `app/build.gradle.kts`.

### 3. Manifest + network security
1. Add the `INTERNET` permission.
2. Mockoon uses plain `http`, which Android blocks by default (since API 28). Create
   `res/xml/network_security_config.xml` that allows cleartext **only** for domain `10.0.2.2`,
   and reference it from `<application android:networkSecurityConfig="...">`.
   (Hint: `<network-security-config>` → `<domain-config cleartextTrafficPermitted="true">` → `<domain>`.)

   Why not `usesCleartextTraffic="true"`? It would allow plain HTTP to *every* host. Scoping
   it to one domain is the habit to build.

### 4. Verify
- Gradle sync + build succeeds.
- In the **emulator's Chrome**, open `http://10.0.2.2:3004/api/users` and you should see the JSON.
  (`10.0.2.2` is the emulator's alias for your PC's `localhost`. On a real device, use your PC's LAN IP
  and add that to the network config.)

### 5. Commit
`git add -A && git commit -m "Step 1: Networking setup + Mockoon"`

## Files touched
- `gradle/libs.versions.toml`
- `build.gradle.kts` (root)
- `app/build.gradle.kts`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/res/xml/network_security_config.xml` (new)

## Mockoon routes
| Method | Path | Response |
|--------|------|----------|
| GET | `/api/users` | `docs/mockoon/users.json` |

## What I learned / notes
_(fill in after finishing the step)_

## Review notes (Claude)
- ✅ Catalog, root and app Gradle files, INTERNET permission and the scoped network security config are all correct.
- ✅ Mockoon environment saved in `docs/mockoon/cleanarch-env.json`, so it is versioned with the code.
- ✅ Mockoon port is **3004** (decided to keep it; docs updated). Retrofit base URL: `http://10.0.2.2:3004/`.
- ⚠️ `kotlinxSerialization = 1.13.0` is newer than the runtime officially paired with Kotlin 2.2.10. If Step 3 fails with
  "compiled with an incompatible version of Kotlin", either lower it to 1.9.0 or upgrade Kotlin.
- Minor: leftover `// ← add` comment in root `build.gradle.kts`.
