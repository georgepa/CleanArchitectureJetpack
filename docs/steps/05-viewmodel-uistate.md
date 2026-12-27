# Step 5: ViewModel + UiState

## Goal

Move the temporary call out of `MainActivity` into a proper **presentation layer**:

- `UsersUiState`: a `sealed interface` with `Loading`, `Success(users)` and `Error(message)`
- `UsersViewModel`: a `@HiltViewModel` that calls `GetUsersUseCase` and exposes `StateFlow<UsersUiState>`
- `MainActivity` gets the ViewModel and shows the **current state as plain text**, the smallest possible Compose UI
  (the real list screen is Step 6)

## Concepts

### What you did before (LiveData)
```kotlin
class UsersViewModel(private val repo: UserRepository) : ViewModel() {
    private val _users = MutableLiveData<List<User>>()
    val users: LiveData<List<User>> = _users
    private val _loading = MutableLiveData<Boolean>()
    private val _error = MutableLiveData<String?>()
    ...
}
// Fragment
viewModel.users.observe(viewLifecycleOwner) { adapter.submitList(it) }
viewModel.loading.observe(viewLifecycleOwner) { progress.isVisible = it }
```
Three separate streams mean **impossible states are possible**: `loading = true` *and* `error = "…"`
*and* a list, all at the same time. The Fragment has to work out what to show.

### One state object
```kotlin
sealed interface UsersUiState {
    data object Loading : UsersUiState
    data class Success(val users: List<User>) : UsersUiState
    data class Error(val message: String) : UsersUiState
}
```
The screen is **always in exactly one** of these states. The compiler knows all cases, so a
`when (state)` without `else` is exhaustive: add a new state, and every `when` that doesn't handle it fails to compile.

- `sealed interface`: a closed set of subtypes, all declared in this file.
- `data object`: a singleton with a readable `toString()` ("Loading"), for states without data.
- `data class`: for states that carry data.

### StateFlow vs LiveData
| | LiveData | StateFlow |
|---|---|---|
| Library | Android (`androidx.lifecycle`) | Kotlin coroutines (pure Kotlin, testable on the JVM) |
| Initial value | optional (can be `null`) | **required** (`MutableStateFlow(Loading)`) |
| Emits equal values again? | yes | **no**: equal values (by `equals`) are skipped |
| Lifecycle-aware | yes, by itself | no. The collector handles it: `collectAsStateWithLifecycle()` in Compose |
| Operators | few (`map`, `switchMap`) | the full Flow API (`map`, `combine`, `debounce`, …) |

Same backing-property pattern you know:
```kotlin
private val _uiState = MutableStateFlow<UsersUiState>(UsersUiState.Loading)  // writable, private
val uiState: StateFlow<UsersUiState> = _uiState.asStateFlow()                  // read-only, public
```

### Unidirectional data flow (UDF)
```
         state (StateFlow)
 ViewModel ───────────────►  UI
     ▲                        │
     └──── events (calls) ────┘   e.g. viewModel.loadUsers() on "Retry"
```
The UI never changes state itself. It **renders** state and **sends events** to the ViewModel.

### `viewModelScope`
The coroutine scope tied to the ViewModel: it's cancelled in `onCleared()`. Unlike `lifecycleScope` in the
Activity, it **survives rotation**, so the request isn't restarted or lost when the screen rotates.
(When it is cancelled, your repository rethrows `CancellationException`, which is why that mattered in Step 3.)

### `@HiltViewModel`
```kotlin
@HiltViewModel
class UsersViewModel @Inject constructor(
    private val getUsersUseCase: GetUsersUseCase
) : ViewModel()
```
Hilt generates the `ViewModelProvider.Factory` you'd otherwise write by hand. In an Activity you get it with
`by viewModels()` (as you already know). Inside composables you'll use `hiltViewModel()` in Step 6.

### Where does the error *message* come from?
The domain gives you an exception. Turning it into text for the user is a **presentation** decision.
For now, `e.message ?: "Unknown error"` is enough. Step 7 maps exception types to proper messages.

## Tasks

Package: `presentation/users/`

### 1. `UsersUiState.kt`
The sealed interface above, with three states.

### 2. `UsersViewModel.kt`
- `@HiltViewModel` + `@Inject constructor(private val getUsersUseCase: GetUsersUseCase)`
- `private val _uiState = MutableStateFlow<UsersUiState>(UsersUiState.Loading)`
- `val uiState: StateFlow<UsersUiState> = _uiState.asStateFlow()`
- `init { loadUsers() }`
- `fun loadUsers()`:
  1. set the state to `Loading`
  2. `viewModelScope.launch { … }` → call the use case
  3. set `Success(users)` or `Error(message)`
  - Hint: `result.fold(onSuccess = { … }, onFailure = { … })` returns a value from either branch,
    so you can compute the new state in one expression and assign it once.

### 3. `MainActivity`
- **Delete** the temporary `@Inject lateinit var getUsersUseCase` and the `lifecycleScope.launch` block.
- Keep `@AndroidEntryPoint`.
- `private val viewModel: UsersViewModel by viewModels()`
- Inside `setContent { … }`, replace `Greeting(...)` with:
  ```kotlin
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  Text(text = state.toString(), modifier = Modifier.padding(innerPadding))
  ```
  - `collectAsStateWithLifecycle()` is the Compose equivalent of `observe(viewLifecycleOwner)`: it collects
    only while the screen is at least STARTED, and recomposes when the value changes.
  - `by` (property delegate) unwraps the `State<T>`, so `state` is a plain `UsersUiState`.
- Delete `Greeting` and `GreetingPreview`. They're template leftovers.

### 4. Run and verify
- Mockoon running → the screen shows `Success(users=[User(id=4, …), …])` (an ugly toString, but it proves the flow).
- Stop Mockoon → relaunch → `Error(message=Failed to connect to /10.0.2.2:3004…)`.
- With Mockoon running, **rotate the emulator** → the state stays `Success` and Logcat `okhttp` shows **no new
  request**. The ViewModel survived the configuration change.
- Optional: add a `delay(2000)` in `loadUsers()` before calling the use case to *see* `Loading` (remove it afterwards).

### 5. Commit
`Step 5: ViewModel + UiState`

## Files touched
- `presentation/users/UsersUiState.kt` (new)
- `presentation/users/UsersViewModel.kt` (new)
- `MainActivity.kt` (temporary call removed, state shown as text)

## Mockoon routes
| Method | Path | Response |
|--------|------|----------|
| GET | `/api/users` | `docs/mockoon/users.json` (unchanged) |

## What I learned / notes
_(fill in after finishing the step)_

## Review notes (Claude)
- ✅ `UsersUiState`: sealed interface, `data object Loading`, `data class Success/Error`.
- ✅ `UsersViewModel`: `@HiltViewModel`, private `MutableStateFlow` + public `asStateFlow()`, `loadUsers()` sets Loading,
  launches in `viewModelScope`, and uses `Result.fold` to produce exactly one new state.
- ✅ `MainActivity` only gets the ViewModel (`by viewModels()`) and renders state with `collectAsStateWithLifecycle()`.

### Pitfalls hit in this step
- **Autocomplete imported `android.os.Message`** for `Error(val message: Message)` → "Argument type mismatch:
  actual type is 'String', but 'Message' was expected". Always check what an auto-import brought in.
- **Forgot `: ViewModel()`** → "Unresolved reference … receiver type mismatch: val ViewModel.viewModelScope".
  `viewModelScope` is an extension property that only exists on `ViewModel` subclasses.
- **`by` + `collectAsStateWithLifecycle()`** needs `import androidx.compose.runtime.getValue`.

### Open follow-ups
- [x] Delete `Greeting` / `GreetingPreview` in `MainActivity` (done in Step 6; unused imports still open there).
- [ ] `.gitignore`: `.kotlin/`, `/.idea/androidTestResultsUserPreferences.xml`, `/.idea/deploymentTargetSelector.xml`.
