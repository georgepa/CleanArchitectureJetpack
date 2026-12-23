# Step 3: Data layer (Users)

## Goal

Implement the domain's `UserRepository` using Retrofit + kotlinx.serialization, so the app can
fetch real data from Mockoon:

- `UserDto`: the JSON shape
- `UserApiService`: the Retrofit interface
- `UserDto.toDomain()`: the mapper (DTO → domain `User`)
- `UserRepositoryImpl`: implements `UserRepository` and turns exceptions into `Result.failure`
- **Tests:** mapper + repository unit tests (fake API), and one **integration test** that calls
  the real Mockoon server from the JVM

The UI still doesn't change. The ViewModel and screen come in Steps 4–6.

## Concepts

### The data layer's job
The domain said: *"I need someone who gives me `Result<List<User>>`."*
The data layer answers: *"I'll get it over HTTP, parse the JSON and translate it into your model."*

```
UserRepositoryImpl ──implements──► UserRepository (domain)
       │
       ├── UserApiService (Retrofit)  →  HTTP GET /api/users  →  Mockoon
       └── UserDto.toDomain()         →  User (domain)
```
Dependency direction: `data → domain`. The domain still knows nothing about any of this.

### DTO (Data Transfer Object)
A class that mirrors the **backend's JSON exactly**, in its naming, types and nullability. It's the
backend's contract, not yours.

```
JSON  {"first_name": "Maria", "avatar_url": null}
DTO   UserDto(firstName = "Maria", avatarUrl = null)    ← @SerialName maps names; nullable where the API may send null
User  User(firstName = "Maria", avatarUrl = "")          ← your app's rules, applied by the mapper
```

Compared to what you know: the same idea as a Gson model with `@SerializedName`. Before, though, you
probably used that class all the way up to the Adapter. Now it **stops at the data layer**.

### kotlinx.serialization essentials
- `@Serializable` on the class: the compiler plugin generates the parser (no reflection).
- `@SerialName("first_name")` maps a JSON key to a Kotlin property.
- `Json { ignoreUnknownKeys = true }`: **important.** By default, an unknown JSON key throws an
  exception. If the backend adds a field tomorrow, your app shouldn't crash.
- Nullable property with a default (`val jobTitle: String? = null`) means the field can be missing or `null`
  in the JSON.

### Mapper
An **extension function** `fun UserDto.toDomain(): User` in the data layer.
- This is where the data layer applies your app's rules: default values for nulls, unit conversions,
  formatting, and so on.
- Why an extension function? It reads naturally (`dto.toDomain()`, `dtos.map { it.toDomain() }`) and
  keeps `User` (domain) unaware that DTOs exist.

### Repository implementation and error handling
`UserRepositoryImpl` is the **boundary** where exceptions (no network, HTTP 500, bad JSON)
become `Result.failure`. Nothing above this layer needs `try/catch`.

**Coroutine pitfall: `CancellationException`.** When a coroutine is cancelled (for example the user leaves
the screen and `viewModelScope` is cleared), Kotlin throws `CancellationException` inside it. If you
catch *all* exceptions and turn them into `Result.failure`, cancellation silently stops working.
So:
- catch `Exception`,
- but **rethrow** `CancellationException`.

(This is also why `runCatching { }` is risky inside coroutines: it catches everything,
including cancellation.)

### Do we need `withContext(Dispatchers.IO)`?
Not for Retrofit. Retrofit's `suspend` functions are **main-safe**: they already run the request on
OkHttp's background threads. You'd need `Dispatchers.IO` for blocking work you write yourself (file I/O,
`Thread.sleep`, Java blocking APIs).

### Unit test vs integration test
- **Unit test:** one class, with dependencies faked. Fast and always runs. (Mapper, repository with fake API.)
- **Integration test:** real pieces working together. Here that's Retrofit + OkHttp + JSON + Mockoon. It needs
  Mockoon running, and it proves your DTO really matches the server's JSON.
  From a JVM test, Mockoon is at `http://localhost:3004/` (no emulator, so not `10.0.2.2`).

## Tasks

Packages under `com.example.cleanarchitecturejetpack`:

```
data/
├── remote/
│   ├── UserApiService.kt
│   └── dto/UserDto.kt
├── mapper/UserMapper.kt
└── repository/UserRepositoryImpl.kt
```

### 1. `UserDto` (data/remote/dto)
- `@Serializable data class UserDto(...)` with all 7 JSON fields.
- Use `@SerialName` for the snake_case keys (`first_name`, `last_name`, `avatar_url`, `job_title`, `is_active`).
- Make `avatarUrl` and `jobTitle` **nullable with default `null`**. Treat them as optional in the API
  contract, so the mapper has a real decision to make.

### 2. `UserApiService` (data/remote)
- A Retrofit interface with one function: `@GET("api/users")`, `suspend`, returning `List<UserDto>`.
- No leading `/` in the path. The base URL will end with `/`, and Retrofit joins them.

### 3. Mapper (data/mapper)
- `fun UserDto.toDomain(): User`
- Rules: `avatarUrl` null → `""`; `jobTitle` null → `"Unknown"`. (Hint: `orEmpty()`, `?:`.)

### 4. `UserRepositoryImpl` (data/repository)
- Constructor: `private val api: UserApiService`
- Implements `UserRepository`.
- `getUsers()`: call the API, map the DTOs to domain users, and return `Result.success(...)`.
  On exception, return `Result.failure(e)`, **except** `CancellationException`, which must be rethrown.
- Hint: `try { … } catch (e: CancellationException) { throw e } catch (e: Exception) { … }`.
  Order matters: `CancellationException` is a subclass of `Exception`, so it must come first.

### 5. Tests (`app/src/test/java/.../data/`)

**a) `UserMapperTest`** (unit)
- A DTO with all fields → `User` with the same values.
- A DTO with `avatarUrl = null`, `jobTitle = null` → `""` and `"Unknown"`.

**b) `UserRepositoryImplTest`** (unit)
- Write a `FakeUserApiService` that implements `UserApiService`. Make it either return a list or
  throw an exception (for example a constructor parameter `shouldFail: Boolean`).
- Test: success → `Result.success` with mapped users.
- Test: the API throws `IOException` → `Result.failure` containing that exception.

**c) `UserApiIntegrationTest`** (integration, needs Mockoon running on 3004)
- Build Retrofit in the test:
  - base URL `http://localhost:3004/`
  - converter: a `Json { ignoreUnknownKeys = true }` instance, turned into a converter factory with
    `asConverterFactory("application/json".toMediaType())`
    (imports: `retrofit2.converter.kotlinx.serialization.asConverterFactory`,
    `okhttp3.MediaType.Companion.toMediaType`)
  - `retrofit.create(UserApiService::class.java)`
- Call `getUsers()` and assert you get 5 users, with the first one's `firstName == "Maria"`.
- Stop Mockoon and run it again. What error do you get? (Note it in "What I learned". You'll handle it in Step 7.)

In Step 4 you'll move the Retrofit construction into an `AppContainer`. Building it in the test first
shows you exactly which pieces are needed.

### 6. Self-check
- Nothing in `domain/` imports from `data/`. (Data imports domain, never the reverse.)
- `UserDto` is never used outside `data/`.

### 7. Commit
`Step 3: Data layer (Users)`

## Files touched
- `data/remote/dto/UserDto.kt`, `data/remote/UserApiService.kt`, `data/mapper/UserMapper.kt`,
  `data/repository/UserRepositoryImpl.kt` (new)
- `test/.../data/UserMapperTest.kt`, `test/.../data/UserRepositoryImplTest.kt`,
  `test/.../data/UserApiIntegrationTest.kt` (new)

## Mockoon routes
| Method | Path | Response |
|--------|------|----------|
| GET | `/api/users` | `docs/mockoon/users.json` (unchanged) |

## What I learned / notes
_(fill in after finishing the step)_

## Review notes (Claude)
- ✅ `UserRepositoryImpl` is the error boundary: `CancellationException` rethrown first, other exceptions → `Result.failure`.
- ✅ `FakeUserApiService` + repository tests (success mapping, failure pass-through).
- ✅ `UserApiService`: `suspend`, returns DTOs, no leading `/` in the path.
- ✅ Layer boundaries: `domain/` imports nothing from `data/`; `UserDto` is used only inside `data/`.
- **Decision:** `User.avatarUrl` and `User.jobTitle` are **nullable** in the domain (the mapper passes nulls through).
  The UI (Step 6) must handle missing values. Alternative: non-null with defaults applied in the mapper.

### Open follow-ups (deferred to move on)
- [ ] **`UserDto` is missing `@Serializable`**: real JSON parsing fails with
      "Serializer for class 'UserDto' is not found". **Will block Step 4.**
- [ ] Integration test lives in `androidTest` with a hard-coded `172.31.x.x` IP: blocked by the cleartext config
      (only `10.0.2.2` allowed) and never run with the unit tests. Suggested: move to `src/test`, use `http://localhost:3004/`.
- [ ] `UserMapperTest`: use `org.junit.Assert` (not `junit.framework`), assert `avatarUrl`/`jobTitle`, add a null-value test.
- [ ] `UserRepositoryImplTest`: `okio.IOException` → `java.io.IOException`; `var result` → `val`.
- [ ] Add per-user IDE files to `.gitignore`: `.idea/androidTestResultsUserPreferences.xml`, `.idea/deploymentTargetSelector.xml`.
- [ ] Formatting (Ctrl+Alt+L).
