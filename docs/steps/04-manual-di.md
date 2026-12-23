# Step 4: Manual dependency injection

## Goal

Wire all the layers together **by hand**, with no Hilt or Koin, and make the **first real call from
the app** to Mockoon:

- `AppContainer`: one place that creates Retrofit, the API service, the repository and the use case
- `CleanArchApp`: a custom `Application` that owns the container
- A **temporary** call in `MainActivity` that runs the use case and logs the result to Logcat

In Step 5 the temporary call moves into a ViewModel. This step is about **who creates what**.

## Concepts

### The problem DI solves
Every class so far receives its dependencies through its constructor:
```
GetUsersUseCase(repository: UserRepository)
UserRepositoryImpl(api: UserApiService)
```
None of them creates its own dependencies. That's what made them easy to test with fakes. But
*someone* has to create the real objects and connect them. That someone is the
**composition root**: the one place in the app that knows the concrete classes.

```
Json, OkHttpClient ─► Retrofit ─► UserApiService ─► UserRepositoryImpl ─► GetUsersUseCase
                                                    (as UserRepository)
```

### Manual DI = a plain Kotlin class
```kotlin
class AppContainer {
    val something: Something by lazy { Something(dependency) }
}
```
- `by lazy { }` creates the object the first time it's used, then reuses the same instance.
  That gives you an app-wide **singleton**, without the `object` keyword or static state.
- Expose the **interface type** (`val userRepository: UserRepository`), not `UserRepositoryImpl`.
  Code outside the container never knows the implementation.

This is exactly what Hilt generates for you (Step 11). Writing it by hand first shows you that a DI
framework is just a generated factory.

### Why the `Application` class?
The container must live as long as the app, survive Activity recreation (rotation), and be reachable
from anywhere that has a `Context`. `Application` is created once per process, before any Activity,
so it's the natural owner. You've probably done this before, for example to initialize an analytics SDK.

### Base URL: `10.0.2.2`, not `localhost`
In the app (emulator), Mockoon is at `http://10.0.2.2:3004/`. This is also the only host your
network security config allows over plain HTTP.

### OkHttp logging interceptor
`HttpLoggingInterceptor` with level `BODY` prints every request and response (URL, status, JSON) to
Logcat. It's very useful while learning. In a real app, enable it only for debug builds.

## Tasks

### 1. `di/AppContainer.kt`
Create package `di` and a class `AppContainer` with these `by lazy` properties, in dependency order:

| Property | Type | Built from |
|----------|------|------------|
| `json` | `Json` | `Json { ignoreUnknownKeys = true }` |
| `okHttpClient` | `OkHttpClient` | `OkHttpClient.Builder()` + `HttpLoggingInterceptor` (level `BODY`) |
| `retrofit` | `Retrofit` | base URL `http://10.0.2.2:3004/`, `okHttpClient`, kotlinx converter (same as your integration test) |
| `userApiService` | `UserApiService` | `retrofit.create(...)` |
| `userRepository` | **`UserRepository`** (interface!) | `UserRepositoryImpl(userApiService)` |
| `getUsersUseCase` | `GetUsersUseCase` | `GetUsersUseCase(userRepository)` |

- Put the base URL in a `private const val BASE_URL` (in a `companion object`, or top-level `private`).
- Make the infrastructure (`json`, `okHttpClient`, `retrofit`, `userApiService`) **`private`**. Only the
  repository and use case need to be visible outside.

### 2. `CleanArchApp.kt` (root package)
- `class CleanArchApp : Application()`
- A property `lateinit var container: AppContainer` (or `val container by lazy { AppContainer() }`)
- In `onCreate()`, create the container (if you used `lateinit`)
- Register it in the manifest: `<application android:name=".CleanArchApp" ...>`

### 3. Temporary call in `MainActivity` (will be deleted in Step 5)
In `onCreate`, after `setContent { ... }`:
- Get the container: `(application as CleanArchApp).container`
- `lifecycleScope.launch { ... }`: call `getUsersUseCase()` and log the result:
  - `onSuccess { users -> Log.d("UsersTest", "Got ${users.size} users: ${users.map { it.fullName }}") }`
  - `onFailure { e -> Log.e("UsersTest", "Failed", e) }`

`lifecycleScope` is the Activity's coroutine scope (from `lifecycle-runtime-ktx`, already in the project).
It's fine for this temporary test. In Step 5 you'll see why `viewModelScope` is the right home.

### 4. Run and verify
1. Mockoon running, then run the app on the emulator.
2. Logcat, filter `UsersTest`: you should see 5 names, **active users first, sorted by last name**
   (that's your use case working end to end).
3. Filter `okhttp`: you should see the HTTP request and the JSON response.
4. Stop Mockoon and relaunch: you should see the `Failed` log with the exception, and **no crash**.
   That's your repository's error boundary working.

If you see `Serializer for class 'UserDto' is not found` → that's the missing `@Serializable` (Step 3 follow-up).
If you see `CLEARTEXT communication ... not permitted` → check the base URL is `10.0.2.2`.

### 5. Commit
`Step 4: Manual dependency injection`

## Files touched
- `di/AppContainer.kt` (new)
- `CleanArchApp.kt` (new)
- `AndroidManifest.xml` (`android:name`)
- `MainActivity.kt` (temporary test call)

## Mockoon routes
| Method | Path | Response |
|--------|------|----------|
| GET | `/api/users` | `docs/mockoon/users.json` (unchanged) |

## What I learned / notes
_(fill in after finishing the step)_
