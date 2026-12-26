# CLAUDE.md

## Purpose of this project

This is a **learning project**. The owner is an experienced Android developer (XML layouts,
Activities/Fragments, ViewModel + LiveData) who is learning **Jetpack Compose** and
**Clean Architecture**. The app consumes fake REST APIs served locally by **Mockoon**.

## How to teach (important)

- **The user writes the code.** Do not write feature code (domain, data, ViewModels, composables)
  unless explicitly asked. Instead: explain the concept, describe what to build, give small hints
  or signatures, then **review** what they wrote.
- Claude may write: Mockoon route JSON, documentation, and (only if asked) Gradle boilerplate.
- Explain new ideas by comparing them to what the user already knows
  (LiveData → StateFlow, RecyclerView/Adapter → LazyColumn, Fragment + XML → @Composable, etc.).
- Skip Android basics. Focus on the *why* of each architectural decision.
- One concept per step. Every step should end with the app building and running.
- When reviewing, point out issues and explain why, but let the user apply the fixes.

## Documentation to keep updated

- `docs/ROADMAP.md`: step list with checkboxes. Tick a step when it is done.
- `docs/steps/NN-name.md`: one file per step: goal, concepts, tasks, files, Mockoon routes,
  and a "What I learned / notes" section filled in after the step.
- `docs/mockoon/`: Mockoon route bodies and the exported environment JSON.

At the start of a session, read `docs/ROADMAP.md` to see where we are.

## Git

- One commit per completed step (e.g. `Step 2: Users list screen`), made by the user or on request.

## Architecture (target)

Single `app` module for now, layered by package:

```
com.example.cleanarchitecturejetpack
├── data/          remote (Retrofit ApiService, DTOs), mapper, repository implementations
├── domain/        model, repository interfaces, use cases  (pure Kotlin, no Android imports)
├── presentation/  feature packages: ViewModel, UiState, Screen composables
└── di/            Hilt modules (NetworkModule, RepositoryModule)
```

Dependency rule: `presentation → domain ← data`. Domain depends on nothing.

## Tech notes

- AGP 9.x (Kotlin built in, no `kotlin-android` plugin), Kotlin 2.2, Compose BOM, Material3.
- Version catalog: `gradle/libs.versions.toml`.
- Emulator reaches Mockoon on the host via `http://10.0.2.2:3004/` (Mockoon environment port is **3004**; Retrofit base URL must match).
