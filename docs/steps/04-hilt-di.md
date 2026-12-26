# Step 4: Dependency injection with Hilt

> Originally planned as manual DI (with Hilt in Step 11). We went straight to Hilt, so Step 11 is merged into this step.

## Goal

Wire all the layers together with **Hilt** and make the **first real call from the app** to Mockoon:

- `@HiltAndroidApp` Application
- `NetworkModule` (`@Provides`): Json, OkHttpClient, Retrofit, UserApiService
- `RepositoryModule` (`@Binds`): `UserRepository` → `UserRepositoryImpl`
- `@Inject constructor` on `UserRepositoryImpl` and `GetUsersUseCase`
- A **temporary** call in `MainActivity` (`@AndroidEntryPoint`) that logs the result. It moves into a ViewModel in Step 5.

## Concepts

### Why DI at all
Every class receives its dependencies through its constructor, which is what made the fakes in the tests possible.
Someone has to create the real objects and connect them: the **composition root**. With Hilt, that's
generated code, driven by annotations.

### Manual DI ↔ Hilt
| Need | Manual (`AppContainer`) | Hilt |
|------|-------------------------|------|
| Container owner | `Application` holds `container` | `@HiltAndroidApp` |
| Object built with code (Retrofit…) | `val x by lazy { … }` | `@Provides @Singleton fun provideX(...)` in an `object` module |
| Interface → implementation | `val repo: UserRepository = UserRepositoryImpl(api)` | `@Binds abstract fun bind(impl: UserRepositoryImpl): UserRepository` in an `abstract class` module |
| Class you own | call the constructor yourself | `@Inject constructor` |
| Use in an Activity | `(application as App).container.x` | `@AndroidEntryPoint` + `@Inject lateinit var x` |
| Use in a ViewModel | your own `ViewModelProvider.Factory` | `@HiltViewModel` + `hiltViewModel()` (Step 5) |

- `@Provides` parameters are themselves dependencies. Hilt finds and passes them, and you never call providers.
- `@InstallIn(SingletonComponent::class)` + `@Singleton` = one instance for the app's lifetime.
- The graph is checked at **compile time**: a missing binding is a build error (`[Dagger/MissingBinding]`), not a crash.

### Graph in this project
```
MainActivity
  └─ GetUsersUseCase          @Inject constructor
       └─ UserRepository       RepositoryModule @Binds
            └─ UserRepositoryImpl  @Inject constructor
                 └─ UserApiService     NetworkModule @Provides
                      └─ Retrofit      @Provides (Json, OkHttpClient)
```

### `javax.inject` in the domain?
`@Inject` on `GetUsersUseCase` comes from `javax.inject`, a tiny pure-Java library (not Android, not Hilt).
Most teams accept it in the domain; strict teams provide use cases from a module instead.
Use `javax.inject.*` consistently. Autocomplete also offers `jakarta.inject.*`; don't mix them.

### AGP 9 specifics
- kapt doesn't work with AGP 9's built-in Kotlin, so Hilt uses **KSP**: `ksp(libs.hilt.compiler)`.
- Plugins `ksp` and `hilt` are declared with `apply false` in the **root** `build.gradle.kts` and applied in `app`.

## Files
- `gradle/libs.versions.toml`, root + app `build.gradle.kts`: Hilt + KSP
- `CleanArchApp.kt` (`@HiltAndroidApp`) + `android:name=".CleanArchApp"` in the manifest
- `di/NetworkModule.kt`, `di/RepositoryModule.kt`
- `UserRepositoryImpl`, `GetUsersUseCase`: `@Inject constructor`
- `MainActivity`: `@AndroidEntryPoint`, `@Inject lateinit var getUsersUseCase`, temporary `lifecycleScope.launch` test

## Verify
- Logcat `tag:UsersTest`: `Got 5 users: [Dimitris Alexiou, Nikos Georgiou, Sofia Nikolaou, Maria Papadopoulou, Eleni Konstantinou]` ✅
- Logcat `okhttp`: request to `http://10.0.2.2:3004/api/users` + JSON body
- Mockoon stopped → `UsersTest: Failed` with `ConnectException`, no crash

## Mockoon routes
| Method | Path | Response |
|--------|------|----------|
| GET | `/api/users` | `docs/mockoon/users.json` (unchanged) |

## Review notes (Claude)
- ✅ First end-to-end call works: Hilt graph, use case sorting, repository mapping, Retrofit/OkHttp, Mockoon.
- ✅ Error boundary proven in the app: the serialization error was logged via `onFailure`, no crash.

### Pitfalls hit in this step
- **`baseUrl("localhost")`:** no scheme → `IllegalArgumentException`; and on the emulator `localhost` is the emulator itself.
  The app uses `http://10.0.2.2:3004/` (JVM tests use `http://localhost:3004/`).
- **"Unresolved reference 'client'"** was a side effect of the unresolved `BASE_URL` earlier in the call chain.
  Fix the *first* error in an expression, then recompile.
- **`Serializer for class 'UserDto' is not found`** even with `@Serializable`: the `kotlin.serialization`
  plugin had been removed from `app/build.gradle.kts`. The annotation is only a marker; the compiler plugin
  generates the serializer.
- **Logcat noise:** `Failed to mount volume … SDCARD` is the emulator OS; `DailyRefreshWorker` errors came from another
  installed app. Filter with `package:mine` (or `tag:UsersTest`).
- **Run button with no devices:** usually a missing `app` run configuration after Gradle changes → re-sync; start
  the AVD from Device Manager.

### Open follow-ups
- [ ] `RepositoryModule`: `jakarta.inject.Singleton` → `javax.inject.Singleton` (consistency).
- [ ] `.gitignore`: add `.kotlin/`, `/.idea/androidTestResultsUserPreferences.xml`, `/.idea/deploymentTargetSelector.xml`.
- [ ] Optional: `private const val BASE_URL` instead of the inline URL; remove `// ← add` comment in root Gradle file.
- [ ] Step 3 follow-ups still open (see `03-data.md`).

## What I learned / notes
_(fill in after finishing the step)_
