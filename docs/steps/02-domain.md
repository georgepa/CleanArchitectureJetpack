# Step 2: Domain layer (Users)

## Goal

Create the **domain layer** for the Users feature:
- a `User` model
- a `UserRepository` **interface**
- a `GetUsersUseCase` with one small business rule
- a **unit test** proving the use case works, with no network, emulator or Android involved

The app UI doesn't change in this step. The proof that it works is a green unit test.

## Concepts

### What you probably did before (classic MVVM)

```
Fragment → ViewModel → UserRepository (class) → Retrofit ApiService
```
The ViewModel depends on a **concrete** repository, which depends on Retrofit. Every layer
knows the one below it, all the way down to the network library.

### Clean Architecture

```
presentation ──► domain ◄── data
```
- **domain** is the center: *what* the app does (business models and rules), in pure Kotlin.
- **data** knows *how* to get the data (Retrofit, Room, …).
- **presentation** knows *how* to show it (Compose, ViewModels).

The domain **does not depend on anything**: no Retrofit, no Compose, no Android SDK.

### Dependency inversion: the key trick

The domain needs data, but must not depend on the data layer. So:
1. The **domain declares an interface**: `UserRepository` ("I need someone who can give me users").
2. The **data layer implements it**: `UserRepositoryImpl` (Step 3) using Retrofit.

The interface lives in domain, and the implementation lives in data. The arrow points **into** the domain:
`data → domain`. That's the "inversion".

What you gain:
- You can swap Retrofit for Room, or for a fake, without touching domain or presentation.
- You can test the domain with a fake repository in milliseconds (you'll do that in this step).

### Domain model vs DTO

`User` (domain) is **not** the JSON shape. The JSON has `first_name` and `avatar_url`. That's the
backend's naming, and it belongs to a DTO in the data layer (Step 3). The domain model is
shaped for **your app**: idiomatic Kotlin names and types, with no `@Serializable` or `@SerializedName`.
If the backend renames a field, only the DTO and mapper change. `User` stays the same.

### Use case

One class = one action the app can perform: `GetUsersUseCase`, later `GetUserByIdUseCase`,
`CreateUserUseCase`…
- It holds **business rules** that don't belong in the UI or in the repository.
- Convention: expose it with `operator fun invoke()`, so calling it looks like a function:
  `getUsersUseCase()` instead of `getUsersUseCase.execute()`.
- In small apps many use cases just pass calls through to the repository. That's fine, because they give the
  ViewModel a stable, intention-revealing API. Ours will have one real rule so it's not empty.

### `Result<T>` for errors

Network calls fail. Instead of throwing exceptions up to the UI, the repository returns Kotlin's
built-in `Result<T>`: either `Result.success(value)` or `Result.failure(exception)`.
Useful functions: `map { }`, `onSuccess { }`, `onFailure { }`, `getOrNull()`, `fold()`.

## Tasks

Create these packages under `com.example.cleanarchitecturejetpack`:

```
domain/
├── model/        User.kt
├── repository/   UserRepository.kt
└── usecase/      GetUsersUseCase.kt
```

### 1. `User` (domain/model)
A `data class` with: `id`, `firstName`, `lastName`, `email`, `avatarUrl`, `jobTitle`, `isActive`.
- Pick sensible Kotlin types.
- Add a **computed property** `fullName` (hint: a `val` with a custom getter, *not* a constructor parameter).

### 2. `UserRepository` (domain/repository)
An **interface** with one function that returns the list of users, wrapped in `Result`.
- It must be `suspend`. Why? Fetching takes time, and suspend lets callers wait without blocking a thread.

### 3. `GetUsersUseCase` (domain/usecase)
- Receives a `UserRepository` through its **constructor** (constructor injection, so no creating it inside).
- `suspend operator fun invoke(): Result<List<User>>`
- **Business rule:** return users with **active users first**, then **sorted by last name** within each group.
  - Hint: `Result.map { list -> ... }`, and `sortedWith(compareBy(...))`. `compareBy` accepts several selectors.
  - Careful: `false < true` in Kotlin. Think about what that means for "active first".

### 4. Unit test (`app/src/test/.../domain/usecase/GetUsersUseCaseTest.kt`)
- Write a `FakeUserRepository` (in the test folder) that implements `UserRepository` and returns
  a hard-coded `Result`, using a list *you* control, deliberately out of order.
- Test 1: the success case returns users in the correct order.
- Test 2: when the repository returns `Result.failure(...)`, the use case also returns a failure.
- Calling a `suspend` function from a JUnit test: wrap the test body in `runBlocking { }`
  (`kotlinx.coroutines.runBlocking`, already on the classpath through lifecycle).
- Run it with the green ▶ next to the test class.

### 5. Self-check: the domain rule
Open every file in `domain/` and check the imports. Allowed: `kotlin.*`, `java.*` basics, and your own
`domain` classes. **Not allowed:** `android.*`, `androidx.*`, `retrofit2.*`, `kotlinx.serialization.*`.

### 6. Commit
`Step 2: Domain layer (Users)`

## Files touched
- `app/src/main/java/.../domain/model/User.kt` (new)
- `app/src/main/java/.../domain/repository/UserRepository.kt` (new)
- `app/src/main/java/.../domain/usecase/GetUsersUseCase.kt` (new)
- `app/src/test/java/.../domain/usecase/GetUsersUseCaseTest.kt` (new)
- `app/src/test/java/.../domain/usecase/FakeUserRepository.kt` (new, or inside the test file)

## Mockoon routes
None in this step. The domain doesn't know Mockoon exists.

## What I learned / notes
_(fill in after finishing the step)_

## Review notes (Claude)
- ✅ `User` uses Kotlin naming, no serialization annotations, and a derived `fullName` property in the class body.
- ✅ `UserRepository` is a domain interface: `suspend`, returning `Result<List<User>>`.
- ✅ `GetUsersUseCase` uses constructor injection, `operator invoke`, and `Result.map` + `compareBy({ !it.isActive }, { it.lastName })`.
- ✅ Two unit tests (sorting rule + failure pass-through) with a hand-written `FakeUserRepository`, no mocking library.
- ⚠️ Remove the unused `import android.util.Log` from `GetUsersUseCase`; the domain must have no Android imports.

### Pitfalls hit in this step (worth remembering)
- **`onSuccess` vs `map`:** `onSuccess` is for side effects and returns the original `Result`; `map` transforms the value.
  `sortedBy` returns a *new* list; it does not sort in place.
- **Kotlin lambda syntax:** `{ x -> { ... } }` is a lambda that *returns* a lambda (the inner one never runs).
  The Java habit `x -> { ... }` doesn't translate directly.
- **Calling suspend functions in tests:** wrap the body in `= runBlocking { }` (later: `runTest`).
- **JUnit imports:** use `org.junit.Assert.*`, not `junit.framework.TestCase.*` (JUnit 3).
- **`compileSdk` vs `targetSdk`:** libraries (core-ktx 1.19, lifecycle 2.11, OkHttp 5.5) required `compileSdk 37`.
  Raising `compileSdk` is safe; `targetSdk` changes runtime behavior and is raised deliberately.
- **Kotlin version alignment:** `kotlinx-serialization 1.13.0` pulled in `kotlin-stdlib 2.4.10`, which the Kotlin 2.2
  compiler can't read ("incompatible version of Kotlin"). Downgraded to `1.9.0`. Kotlin compiler, compiler plugins
  and `kotlinx-*` libraries must stay aligned. Diagnose with
  `./gradlew :app:dependencyInsight --dependency org.jetbrains.kotlin:kotlin-stdlib --configuration debugCompileClasspath`.
