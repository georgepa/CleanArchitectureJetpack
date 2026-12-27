# Learning Roadmap: Jetpack Compose + Clean Architecture

Each step is one concept, ends with a running app, and gets its own note in `docs/steps/`
and its own git commit.

| # | Step | Main concepts | Status |
|---|------|---------------|--------|
| 0 | Project setup + git + docs | Repo, docs structure | ✅ |
| 1 | [Networking setup + Mockoon](steps/01-setup.md) | Version catalog, Retrofit, kotlinx.serialization, cleartext config, Mockoon | ✅ |
| 2 | [Domain layer: Users](steps/02-domain.md) | Models, repository interface, use case, dependency inversion | ✅ |
| 3 | [Data layer: Users](steps/03-data.md) | DTO, ApiService, mapper, repository implementation, `Result` | ✅ (follow-ups open) |
| 4 | [Dependency injection with Hilt](steps/04-hilt-di.md) | @HiltAndroidApp, modules (@Provides, @Binds), @Inject, first real call from the app | ✅ |
| 5 | [ViewModel + UiState](steps/05-viewmodel-uistate.md) | @HiltViewModel, StateFlow vs LiveData, sealed UiState, viewModelScope, UDF | ✅ |
| 6 | [First Compose screen: Users list](steps/06-users-list-screen.md) | Composables, Modifier, LazyColumn, state hoisting, Preview | ✅ |
| 7 | Loading / error / retry | Rendering by state, events up / state down | ⬜ |
| 8 | Detail screen + Navigation Compose | Type-safe routes, arguments, back stack | ⬜ |
| 9 | Search & user input | TextField, remember, debounce with Flow operators | ⬜ |
| 10 | Create item (POST) + forms | Form state, validation, one-off events | ⬜ |
| 11 | ~~Hilt~~ | Merged into Step 4 | ➖ |
| 12 | Room cache (offline-first) | Single source of truth, Flow from DB | ⬜ |
| 13 | Testing | Fake repositories, ViewModel tests, Compose UI tests | ⬜ |
| 14 | Multi-module | `:domain`, `:data`, `:app`, enforced dependency rule | ⬜ |

The roadmap can change as we go.
