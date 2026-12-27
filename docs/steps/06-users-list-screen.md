# Step 6: First Compose screen: Users list

## Goal

Replace `Text(state.toString())` with a real screen:

- **Loading** → a centered progress indicator
- **Success** → a scrolling list of user cards (name, job title, email, an "Inactive" label)
- **Error** → a centered error message (Retry comes in Step 7)
- `@Preview`s for every state, shown **without running the app**

## Concepts

### Views vs Compose, the mental shift
| XML / Views | Compose |
|---|---|
| Inflate a layout once, then **mutate** it (`setText`, `isVisible`) | Call functions that **describe** the UI for the current state |
| `fragment_users.xml` + `UsersFragment` | `@Composable fun UsersScreen(state)` |
| `RecyclerView` + `Adapter` + `ViewHolder` + `DiffUtil` | `LazyColumn { items(users) { UserItem(it) } }` |
| `item_user.xml` | `@Composable fun UserItem(user)` |
| `LinearLayout vertical / horizontal`, `FrameLayout` | `Column`, `Row`, `Box` |
| `layout_width`, `padding`, `background`, `onClick` attributes | a `Modifier` chain |
| `progress.isVisible = loading` | `when (state) { Loading -> CircularProgressIndicator() … }` |

When the state changes, Compose **re-runs** (recomposes) the composables that read it. There's no "update the view" code.

### Composable functions
- Annotated with `@Composable`, named in **PascalCase** (they're UI elements, not actions), return `Unit`.
- Can only be called from other composables.
- Should be **side-effect free**: no network calls, no writing to state. They can run often and in any order.

### Modifier
An ordered chain of decorations:
```kotlin
Modifier
    .fillMaxWidth()          // layout_width="match_parent"
    .padding(16.dp)          // order matters!
    .clickable { … }
```
- **Order matters:** `.padding(16.dp).background(Color.Red)` puts the padding *outside* the red area (like a margin);
  `.background(Color.Red).padding(16.dp)` puts it *inside*. There is no separate "margin".
- Convention: every reusable composable takes `modifier: Modifier = Modifier` as its **first optional parameter**
  and applies it to its root element, so callers can position it.

### State hoisting: Route vs Screen
```kotlin
@Composable
fun UsersRoute(viewModel: UsersViewModel = hiltViewModel()) {   // knows the ViewModel (stateful)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    UsersScreen(state = state)
}

@Composable
fun UsersScreen(state: UsersUiState) { … }                      // knows only data (stateless)
```
- `UsersScreen` gets plain data, so it's trivial to **preview** and **UI-test** with fake states.
- `UsersRoute` is the thin glue to the ViewModel. In Step 8, navigation will point at it.
- Events go **up** as lambdas (`onRetry: () -> Unit` in Step 7); state comes **down** as parameters.

### `hiltViewModel()`
Gets (or creates) the `@HiltViewModel` scoped to the current screen, from inside a composable. It's the Compose
counterpart of `by viewModels()`. Needs the `androidx.hilt:hilt-lifecycle-viewmodel-compose` library.

### LazyColumn
- Only composes the **visible** items, like RecyclerView, without the boilerplate.
- `items(users, key = { it.id }) { user -> UserItem(user) }`: a stable `key` lets Compose keep item state and
  animate correctly when the list changes (what `DiffUtil` + stable IDs did).
- `contentPadding` = padding around the whole list (scrolls with the content);
  `verticalArrangement = Arrangement.spacedBy(8.dp)` = space between items.

### Material 3 theming
Use the theme instead of hard-coded values:
- Text styles: `MaterialTheme.typography.titleMedium`, `bodyMedium`, `bodySmall`
- Colors: `MaterialTheme.colorScheme.primary`, `onSurfaceVariant`, `error`, `errorContainer`
These adapt to dark mode and dynamic color automatically.

### Handling the nullable fields (Step 3 decision)
`User.avatarUrl` and `User.jobTitle` are nullable, so the UI decides:
- `jobTitle ?: "No job title"`
- avatar: show the user's **initials** in a colored circle (images with Coil are an optional bonus)

### @Preview
- Annotate a **parameterless** `@Composable` with `@Preview(showBackground = true)` and call your composable with
  fake data, wrapped in `CleanArchitectureJetpackTheme { }`.
- Shown in the **Split/Design** view of the editor. No emulator, no Mockoon, no Hilt.
- Previews are why the stateless `UsersScreen(state)` matters: you can't preview `UsersRoute` (it needs Hilt).

## Tasks

File: `presentation/users/UsersScreen.kt` (one file for this screen; split later if it grows).

### 1. Dependency for `hiltViewModel()`
- Catalog: `androidx-hilt-lifecycle-viewmodel-compose = { group = "androidx.hilt", name = "hilt-lifecycle-viewmodel-compose", version.ref = "hiltAndroidx" }`
  with `hiltAndroidx = "1.3.0"` (or newer if Android Studio suggests it).
- `implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)` → Sync.
- Import: `androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel`.

### 2. `UsersRoute(modifier: Modifier = Modifier, viewModel: UsersViewModel = hiltViewModel())`
Collects the state and calls `UsersScreen(state, modifier)`.

### 3. `UsersScreen(state: UsersUiState, modifier: Modifier = Modifier)`
`when (state)`:
- `Loading` → `Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }`
- `Success` → `UsersList(state.users, modifier)`
- `Error` → a centered `Text(state.message)` in `MaterialTheme.colorScheme.error`

Note: inside `when (state) { is UsersUiState.Success -> … }`, Kotlin **smart-casts** `state`, so `state.users` works.

### 4. `UsersList(users: List<User>, modifier: Modifier = Modifier)`
`LazyColumn` with `contentPadding = PaddingValues(16.dp)`, `verticalArrangement = Arrangement.spacedBy(8.dp)`,
`items(users, key = { it.id }) { UserItem(it) }`.

### 5. `UserItem(user: User, modifier: Modifier = Modifier)`
```
Card (full width)
└── Row (padding 16.dp, vertically centered, spacedBy 16.dp)
    ├── Avatar (initials circle)
    └── Column (weight 1f)
        ├── fullName           titleMedium
        ├── jobTitle ?: "No job title"   bodyMedium, onSurfaceVariant
        ├── email              bodySmall
        └── "Inactive"         labelSmall, error color, only if !isActive
```
- `Modifier.weight(1f)` on the Column = "take the remaining width" (like `layout_weight="1"`). It's only available
  inside a `Row`/`Column` scope.

### 6. `UserAvatar(user: User, modifier: Modifier = Modifier)` (private)
- `Box(Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center)`
- Inside: `Text` with the initials: first letter of `firstName` + first letter of `lastName`
  (hint: `firstName.take(1)`, which is safe on empty strings, unlike `first()`).

### 7. Previews (bottom of the file)
- A `private val previewUsers = listOf(...)` with 3 users: one inactive, one with `jobTitle = null`.
- `UserItemPreview`, `UsersScreenSuccessPreview`, `UsersScreenLoadingPreview`, `UsersScreenErrorPreview`.
- Make previews `private`. They're for the IDE, not the app.

### 8. `MainActivity`
- Remove `by viewModels()` (the Route gets the ViewModel now), `Greeting`, `GreetingPreview` and unused imports.
- `Scaffold { innerPadding -> UsersRoute(modifier = Modifier.padding(innerPadding)) }`

### 9. Run and verify
- Mockoon running → spinner briefly, then 5 cards; Eleni (inactive) last with the "Inactive" label.
- Mockoon stopped → red error text, no crash.
- Rotate → list stays, no new request.
- Open `UsersScreen.kt` in **Split** view → all previews render.

### Bonus (optional): real avatars with Coil
Add `io.coil-kt.coil3:coil-compose` + `coil-network-okhttp`, show `AsyncImage(model = user.avatarUrl, …)` when
`avatarUrl` isn't null/blank, initials otherwise. (pravatar.cc is HTTPS, so no cleartext config is needed.)
Watch the Kotlin version alignment lesson from Step 2 when picking the Coil version.

### 10. Commit
`Step 6: Users list screen`

## Files touched
- `presentation/users/UsersScreen.kt` (new)
- `MainActivity.kt`
- `gradle/libs.versions.toml`, `app/build.gradle.kts` (hilt-lifecycle-viewmodel-compose)

## Mockoon routes
| Method | Path | Response |
|--------|------|----------|
| GET | `/api/users` | `docs/mockoon/users.json` (unchanged) |

Tip: to test the null handling for real, change one user's `job_title` to `null` in Mockoon.

## What I learned / notes
_(fill in after finishing the step)_

## Review notes (Claude)
- ✅ Route/Screen split: `UsersRoute` is the only composable that knows the ViewModel (`hiltViewModel()` as a default
  parameter + `collectAsStateWithLifecycle()`); `UsersScreen(state)` is stateless and previewable.
- ✅ Exhaustive `when (state)` with no `else`, smart casts for `state.users` / `state.message`.
- ✅ Every root element (`Box` for Loading/Error, `LazyColumn`, `Card`) applies the caller's `modifier`, so the
  Scaffold's `innerPadding` reaches the screen in every state.
- ✅ `LazyColumn` + `items(users, key = { it.id })`, Modifier order in `UserAvatar` (`size → clip → background`),
  nullable `jobTitle` handled with `?:`, "Inactive" label emitted only when needed.
- ✅ Previews for Item, List, Loading, Success and Error.
- ✅ `MainActivity` is just a host: theme + Scaffold + `UsersRoute`; `by viewModels()` and `Greeting` removed.

### Pitfalls hit in this step
- **"Argument type mismatch: actual type is 'List<User>', but 'Int' was expected"** on `items(users, …)`: missing
  `import androidx.compose.foundation.lazy.items`. Without it, Kotlin only sees the member `items(count: Int, …)`;
  the `List<T>` overload is an extension function that must be imported (and the IDE often won't suggest it).
- **`Modifier.fillMaxSize()` instead of `modifier.fillMaxSize()`** in `UsersList`: the caller's modifier is silently
  ignored, so with edge-to-edge the content would go under the status bar. No compiler error.
- **The Error branch was a bare `Text`** with no `modifier`: drawn top-left, under the status bar. Each `when`
  branch that renders the screen must apply `modifier` to its root.
- **Edits not saved / not applied** before asking for review: check the file on disk (or Ctrl+S) first.

### Open follow-ups
- [ ] `MainActivity`: remove unused imports (Ctrl+Alt+O); `padding((innerPadding))` → one pair of parentheses.
- [ ] `UsersScreen.kt`: unused `focusModifier` import; `PaddingValues(26.dp)` → `16.dp`; braces on `if (!user.isActive)`;
      `showBackground = true` on the Loading preview; Ctrl+Alt+L.
- [ ] `UsersUiState.kt`: unused `android.os.Message` import (from Step 5).
- [ ] `.gitignore`: `.kotlin/`, `/.idea/androidTestResultsUserPreferences.xml`, `/.idea/deploymentTargetSelector.xml`.
