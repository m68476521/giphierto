# Giphierto (Android)

Giphy GIF browser. Multi-module Kotlin/Compose app. **Trust this file and the code — the
README is stale** (it still describes Glide/Retrofit/RxJava, which are legacy or gone).

## Build & test

```bash
./gradlew assembleLocalDebug          # Build the default (local) flavor — use this for a quick check
./gradlew assembleDebug               # Builds all 3 debug flavors (slower, rarely what you want)
./gradlew installLocalDebug           # Build + install on a device/emulator
./gradlew test                        # All unit tests across all modules
./gradlew :app:testLocalDebugUnitTest # :app unit tests (see flavor note below)
./gradlew :presentation:testDebugUnitTest   # Library modules have no flavors
./gradlew ktlintCheck                 # Lint — the only thing CI runs
./gradlew ktlintFormat                # Auto-fix formatting
./gradlew detekt                      # Static analysis (config/detekt/detekt.yml, maxIssues = 0)
```

Run a single test (library module): `./gradlew :presentation:testDebugUnitTest --tests "com.morozco.presentation.search.SearchViewModelTest"`

**Flavor note:** `:app` has product flavors `dev`/`prod`/`local` (dimension `environment`,
`local` is the default), so **`:app:testDebugUnitTest` does not exist** — the real tasks are
`testLocalDebugUnitTest`, `testDevDebugUnitTest`, `testProdDebugUnitTest`. Library modules
(`:presentation`, `:domain`, `:data`, `:core:*`) have no flavors and do use `testDebugUnitTest`.

**CI** (`.github/workflows/main_ci.yml`) runs `ktlintCheck` only, on push/PR to `master`.
There is no build or test gate — so verify builds and tests locally before pushing.

## Stack

- Kotlin only, no Java sources. Jetpack Compose for all new UI.
- **DI: Dagger Hilt** (`@HiltAndroidApp`, `@AndroidEntryPoint`, `@HiltViewModel`, `hiltViewModel<>()`).
  Modules live in `app/src/main/kotlin/.../di/module/`. **Not Koin.**
- **Networking: Ktor** (`MainAPIInterface` / `MainSDK2` in `:core:networking`) + kotlinx.serialization,
  wrapped in the project's own `NetworkResult<T>` sealed class (`.toResult()` bridges to `kotlin.Result`).
- **Persistence: Room** (`AppDatabase`, `ImageDao`, `ImageEntity` in `:data`).
- **Paging 3** `PagingSource` for trending / search / categories / subcategories.
- **Images: Coil 3** (`AsyncImage` + `coil-gif`). Not Glide.
- **Navigation: Compose Navigation**, type-safe `@Serializable` routes in the `Screen` sealed class
  (`com.morozco.core.model.Screen` in `:core:models`).
- Coroutines/Flow for async. Never block the main thread.
- Dependencies are declared in `gradle/libs.versions.toml` (version catalog) — never inline a coordinate.
- **Java target differs per module:** 17 for `:app` and `:core:ui`, 11 for everything else. Match the module you're editing.

## Architecture

Clean Architecture, module-per-layer (not package-per-feature):

```
:app           → entry point, Hilt modules, MainActivity + NavHost, theme, legacy fragments/XML
:presentation  → Compose screens + ViewModels, one package per feature
:domain        → repository interfaces, use cases, Navigator abstraction
:data          → repository impls, Room, PagingSources
:core:models   → Screen routes, Image model
:core:networking → Ktor client, request/response types, NetworkResult
:core:ui       → shared UI utilities (Dialog, ShareUtils)
```

Dependency direction: `:app` → `:presentation` → `:domain` + `:core:*`; `:data` implements `:domain`
interfaces and is wired in `:app`. Never make `:domain` depend on Android UI or on `:data`.

### The Presentation-interface pattern (follow this for every new screen)

This project is MVVM with an explicit interface seam — **not** MVI (no `Action` sealed interface,
no `Event` channel). Each feature in `:presentation/<feature>/` has four pieces:

```kotlin
// 1. FooPresentation.kt — the contract the screen sees
interface FooPresentation : FooUIActions, FooUIStateProvider
interface FooUIActions { fun navigateBack(); fun updateSelectedItem(item: Image) }
interface FooUIStateProvider { val uiState: StateFlow<FooUIState> }
data class FooUIState(val isLoading: Boolean = false, val error: String? = null, /* ... */)

// 2. FooViewModel.kt
@HiltViewModel
class FooViewModel @Inject constructor(
    private val useCase: FooUseCase,
    savedStateHandle: SavedStateHandle,   // route args via savedStateHandle.toRoute<Screen.Foo>()
) : ViewModel(), FooPresentation {
    private val _uiState = MutableStateFlow(FooUIState(...))
    override val uiState: StateFlow<FooUIState> = _uiState
}

// 3. FooScreen.kt — stateless, takes the interface, never the ViewModel type
@Composable
fun FooScreen(presentation: FooPresentation = hiltViewModel<FooViewModel>()) {
    val state by presentation.uiState.collectAsState()
}

// 4. domain/FooUseCase.kt — feature use case, injected into the ViewModel
```

Then register the route in `Screen` (`:core:models`) and add a `composable<Screen.Foo>` entry to the
`NavHost` in `MainActivity`. Cross-screen navigation goes through the injected `Navigator`
(`:domain/navigation`), which emits `NavigationEvent`s collected in `MainActivity`.

## Conventions

- Composables are stateless; hoist state to the ViewModel and pass the `*Presentation` interface.
- Name composables in **PascalCase** (`FooScreen`). The lowercase ones in `MainActivity`
  (`giphierApp`, `giphierTopAppBar`) are legacy — don't copy that style.
- 4-space indent, LF, trailing newline (`.editorconfig`). Wildcard imports are allowed; the
  ktlint function-naming rule is disabled for `@Composable`. Run `ktlintFormat` before committing.
- **Dual package roots:** `com.m68476521.*` is the old namespace (`:app`, `:core:networking`),
  `com.morozco.*` is the current one (everything else). **New code goes in `com.morozco.*`** — don't
  add new `com.m68476521` packages, and don't mass-rename existing ones without being asked.
- Source dirs are `src/main/kotlin` in most modules but `src/main/java` in `:core:ui`; put new files
  wherever the module already keeps its sources.
- Secrets: `apiKey`, `storePassword`, `keyAlias`, `keyPassword` are read from **`gradle.properties`**
  (yes — `app/build.gradle.kts` has a function named `getLocalProperties()` that actually reads
  `gradle.properties`; the `API_KEY` in `local.properties` is vestigial). That file is committed with
  empty values — keep it that way: never write a real key, keystore password, or token into any
  tracked file, and never add a new secret to the build.
- Exposed to code as `BuildConfig.API_KEY` / `BuildConfig.BASE_URL`.

## Legacy / dead code — leave it alone

A lot of this repo is mid-migration. Before editing a file, check for `@Deprecated` or
commented-out bodies:

- Retrofit + RxJava + OkHttp path (`app/.../api/GiphyApi.kt`, `GiphyService.kt`, `ApiHelper.kt`,
  `core/networking/MainAPI.kt`, `MainSDK.kt`, `data/TrendingPaginationSource.kt`) is deprecated or
  fully commented out. Don't extend it, don't "fix" it, don't delete it unless asked.
- `:app` still has XML layouts, `dataBinding`/`viewBinding` enabled, `ImagesAdapter`, `BaseFragment`,
  RecyclerView/ConstraintLayout deps from the pre-Compose version. New UI is Compose only; no new XML.
- `println("MKE...")` markers are personal debug traces. Don't add more; don't do a cleanup sweep
  unless asked.
- Room uses `allowMainThreadQueries()` — a known shortcut, not a pattern to repeat in new code.
- Tests are skeletons only (`ExampleUnitTest`/`ExampleInstrumentedTest`, empty or commented out).
  **There is no real test suite yet.** Test stack available today is JUnit 4 + Espresso +
  `compose-ui-test-junit4`; Turbine, AssertK, MockK and JUnit 5 are **not** on the classpath.

## Installed skills vs this project

`.claude/skills/` in this repo is a distributable bundle of generic Android/KMP architecture skills.
Several of them prescribe stacks this project does **not** use — Koin for DI, MVI
(`Action`/`Event`/`Channel`), JUnit 5 + Turbine + AssertK, convention plugins in `build-logic`,
package-per-feature modules. When a skill and this file disagree, **this file wins**: use Hilt, the
`*Presentation` interface + `StateFlow` pattern, JUnit 4, and the existing module layout. Flag the
mismatch instead of silently introducing a second DI framework or test stack.

## Don't

- Don't add new dependencies, Gradle plugins, or catalog entries without asking.
- Don't edit anything under `*/build/`, or generated sources (Hilt/Room/KSP output, `BuildConfig`).
- Don't commit secrets, keystores, or a populated `gradle.properties`/`local.properties`.
- Don't introduce Koin, MVI, XML layouts, RxJava, Retrofit, or Glide into new code.
- Don't bump `compileSdk`/`targetSdk`/library versions as a side effect of another task.
- Don't commit or push unless asked.
