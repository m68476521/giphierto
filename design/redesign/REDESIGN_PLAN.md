# Giphierto redesign: API audit, design system and phased plan

> Status: **proposal for review**. No app code has been changed yet.
> Mocks: open `design/redesign/index.html` in a browser, or open any `mocks/*.svg` directly
> (Android Studio, a browser, Figma import and Finder Quick Look all work).
> Regenerate the mocks with `python3 design/redesign/tools/gen_mocks.py design/redesign/mocks`.

---

## 1. API audit

### 1.1 Endpoints the app calls today (`MainAPIInterface` / `MainSDK2`)

| Method | Endpoint | Used by | Notes |
|---|---|---|---|
| `getTrending` | `GET /v1/gifs/trending` | Home (`HomePagingSource`) | `offset`, `limit`, `rating` |
| `search2` | `GET /v1/gifs/search` | Search (`SearchPagingSource`) | `q`, `offset`, `limit`, `rating`, `lang` |
| `getCategories` | `GET /v1/gifs/categories` | Categories | Not paged by the API (the paging source wraps one call) |
| `getSubCategories` | `GET /v1/gifs/categories/{category}` | SubCategories | Legacy endpoint that is no longer in the public docs. **Verify it still responds before you design around it.** |
| `getRelated` | `GET /v1/gifs/related?gif_id=` | Detail ("Related") | Undocumented and not guaranteed. Fallback: search by the GIF's first tag/title |

### 1.2 Bugs found in the API layer (fix these in Phase 0, because the redesign depends on them)

1. **`type` is sent as the rating.** `MainSDK2.kt:57` calls `GetTrendingEvents(type, offset, limit)` positionally,
   but the first constructor parameter is `rating`. As a result, the trending `rating` param carries the `type` string.
2. **Rating is never applied.** `NetworkHomeRepository.kt:28,70` and `NetworkSearchRepository.kt:57` pass `rating = ""`.
   Rating should come from user settings (see Settings screen).
3. **Query params are duplicated as HTTP headers.** `GetSearchImages.kt:25` and `GetTrendingEvents.kt:26`
   send `q`, `offset` and so on as both headers and query params. Remove the `headers` overrides.
4. **`GetRelated` has the wrong declared type.** It is declared `Request<SubCategoryDataResponse>` but decodes `RelatedData`
   (`GetRelated.kt:12`). The unchecked cast hides the mismatch. Its path also lacks the leading `/`, unlike every other request.
5. **The `Image` model is too thin for the new UI.** It has no `rating`, no `user` (avatar, display name, verified),
   no `source_tld`, no `import_datetime`, and **no `width`/`height`** on any rendition. Without dimensions, the
   staggered grid reflows as GIFs load. Add the fields with defaults so Room favorites and nav args stay compatible.
6. HTTP logging is `LogLevel.ALL` in every flavor (`NetworkingModule.kt:46`). Gate it to debug, because it logs the `api_key` query param.

### 1.3 GIPHY endpoints we are *not* using that unlock new features

| Endpoint | Feature it enables | Screen |
|---|---|---|
| `GET /v1/stickers/trending`, `/v1/stickers/search` | GIFs / Stickers toggle | Home, Search results |
| `GET /v1/trending/searches` | "Trending searches" chips | Home, Search idle |
| `GET /v1/gifs/search/tags?q=` | Autocomplete suggestions | Search autocomplete |
| `GET /v1/tags/related/{term}` | "Related" refinement chips | Search autocomplete and results |
| `GET /v1/gifs/{gif_id}` | Refresh a single GIF (Detail deep link, stale favorite) | Detail |
| `GET /v1/gifs?ids=a,b,c` | Batch-refresh favorites metadata | Saved |
| `GET /v1/gifs/random` | "Shuffle / surprise me" | Explore |
| `GET /v1/gifs/translate?s=` | Optional: "Phrase → GIF" mode | Search (later) |
| `GET /v1/randomid` + `random_id` param | Personalised results (search already sends a fresh UUID per page, which defeats the purpose) | All feeds |

GIPHY's API terms require visible **"Powered by GIPHY"** attribution. The new design puts it in Settings and, optionally, at the end of feeds.

---

## 2. UX audit of the current screens

| Area | Problem |
|---|---|
| Navigation | The bottom bar's `selectedScreen` never changes (`MainActivity.kt:80`), so "Home" always looks selected. The Categories tab is labelled **"Search"** (`MainActivity.kt:180`). Tab taps push onto the back stack instead of switching tabs (no `popUpTo`/`launchSingleTop`/state restore). |
| Search | There is **no search input**. Users can reach Search only by tapping a subcategory. |
| Grids | Rectangle cards with elevation 12 in a 3-column staggered grid, no gutters, a full-screen spinner while loading, and no error or empty states. |
| Categories | Labels sit directly on busy GIFs with no scrim, so they're often unreadable. Paddings are inconsistent (16dp on Categories, 0 on Home). |
| Detail | Thin layout: a "Related Gifts" typo, a "Copy" button that does nothing (`DetailScreen.kt:143`), and 100dp related thumbnails. |
| Preview | `GiphDialog` is a fixed 90%×50% box that crops the GIF, and it's duplicated across 3 screens. |
| Theme | The orange/brown M3 baseline is only half-mapped. The dark scheme sets `onBackground = background`, `surfaceContainer` uses an `on*` colour, and roughly 20 roles fall back to defaults. |

---

## 3. Design direction: "Neon Pop"

**Principles**
1. **Content is the colour.** GIFs are loud, so the chrome is calm: tinted neutrals and one accent (violet). The brand
   gradient appears only on the wordmark and in moments of delight, never behind text.
2. **Every element earns its pixels.** Use 2-column grids with 8dp gutters and 14dp radius, and keep the fixed header short.
3. **No dead ends.** Every empty, error and offline state offers a next action.
4. **Thumb-first.** Primary actions sit in the bottom half. Long-press opens a quick preview, and tap opens detail.
5. **Accessible by default.** Text and UI meet 4.5:1 / 3:1 contrast. Labels are never on raw media without a scrim. Touch targets are at least 48dp, and every GIF has a `contentDescription` that comes from its title.

### 3.1 Colour tokens (Material 3 roles)

| Role | Light | Dark |
|---|---|---|
| primary / onPrimary | `#6A3DE8` / `#FFFFFF` | `#CBBEFF` / `#2D0A8C` |
| primaryContainer / on | `#E9DDFF` / `#22005D` | `#4A23C4` / `#E9DDFF` |
| secondary / onSecondary | `#C2185B` / `#FFFFFF` | `#FFB1C8` / `#650033` |
| secondaryContainer / on | `#FFD9E2` / `#3E0019` | `#8E1550` / `#FFD9E2` |
| tertiary / onTertiary | `#00687A` / `#FFFFFF` | `#54D7F3` / `#003640` |
| tertiaryContainer / on | `#A9EDFF` / `#001F26` | `#004E5C` / `#A9EDFF` |
| error / onError | `#BA1A1A` / `#FFFFFF` | `#FFB4AB` / `#690005` |
| errorContainer / on | `#FFDAD6` / `#410002` | `#93000A` / `#FFDAD6` |
| background = surface / onSurface | `#FCF8FF` / `#1C1B20` | `#0F0D15` / `#E6E1E9` |
| onSurfaceVariant | `#49454F` | `#CAC4CF` |
| surfaceContainerLowest | `#FFFFFF` | `#0A0910` |
| surfaceContainerLow | `#F6F2FA` | `#17151D` |
| surfaceContainer | `#F1ECF4` | `#1C1A22` |
| surfaceContainerHigh | `#EBE6EE` | `#26242D` |
| surfaceContainerHighest | `#E5E1E9` | `#312F38` |
| outline / outlineVariant | `#7A757F` / `#CAC4CF` | `#948F99` / `#49454F` |
| inverseSurface / inversePrimary | `#313036` / `#CBBEFF` | `#E6E1E9` / `#6A3DE8` |

**Brand gradient** (not an M3 role, exposed as `GiphiertoBrand.gradient`): `#7C4DFF → #FF4D8D → #FFB547`.

The dark theme uses a violet-tinted near-black (`#0F0D15`) instead of pure black. This keeps GIF edges visible and
avoids OLED smearing. Surfaces get lighter as they get closer to the user (containers step up by about 4% luminance).

**Dynamic colour** stays available as an opt-in, but the default is off so the brand stays consistent.

### 3.2 Type, shape and spacing

* **Type:** Plus Jakarta Sans is proposed (OFL licence, bundled in `res/font`, so no new Gradle dependency). The fallback is the system font.
  Scale: Display S 36/44 ExtraBold, Headline M 28/36 ExtraBold, Title L 22/28 Bold, Title M 16/24 Bold,
  Body L 16/24, Body M 14/20, Label L 13/18 SemiBold. *Decision needed: bundle the font, or stay on Roboto.*
* **Shape:** XS 4 · S 8 · **M 14 (GIF tiles)** · **L 20 (cards)** · **XL 28 (sheets)** · full (chips, buttons).
* **Spacing:** 4dp grid. Screen margin 16, grid gutter 8, section gap 24.
* **Motion:** 200ms standard and 300ms emphasized easing. Shared-element transition from tile to Detail
  (`SharedTransitionLayout`, available in Compose 1.11, which is already on the classpath). Skeleton shimmer runs at 1.2s per loop.

### 3.3 Proposed `Colors.kt` (drop-in for Phase 1)

```kotlin
// :app ui/theme/Colors.kt (or move to :core:ui as part of Phase 1)
val LightColors = lightColorScheme(
    primary = Color(0xFF6A3DE8), onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE9DDFF), onPrimaryContainer = Color(0xFF22005D),
    secondary = Color(0xFFC2185B), onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFD9E2), onSecondaryContainer = Color(0xFF3E0019),
    tertiary = Color(0xFF00687A), onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFA9EDFF), onTertiaryContainer = Color(0xFF001F26),
    error = Color(0xFFBA1A1A), onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFCF8FF), onBackground = Color(0xFF1C1B20),
    surface = Color(0xFFFCF8FF), onSurface = Color(0xFF1C1B20),
    surfaceVariant = Color(0xFFE7E0EB), onSurfaceVariant = Color(0xFF49454F),
    surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFF6F2FA),
    surfaceContainer = Color(0xFFF1ECF4), surfaceContainerHigh = Color(0xFFEBE6EE),
    surfaceContainerHighest = Color(0xFFE5E1E9),
    outline = Color(0xFF7A757F), outlineVariant = Color(0xFFCAC4CF),
    inverseSurface = Color(0xFF313036), inverseOnSurface = Color(0xFFF4EFF7),
    inversePrimary = Color(0xFFCBBEFF), scrim = Color(0xFF000000),
)

val DarkColors = darkColorScheme(
    primary = Color(0xFFCBBEFF), onPrimary = Color(0xFF2D0A8C),
    primaryContainer = Color(0xFF4A23C4), onPrimaryContainer = Color(0xFFE9DDFF),
    secondary = Color(0xFFFFB1C8), onSecondary = Color(0xFF650033),
    secondaryContainer = Color(0xFF8E1550), onSecondaryContainer = Color(0xFFFFD9E2),
    tertiary = Color(0xFF54D7F3), onTertiary = Color(0xFF003640),
    tertiaryContainer = Color(0xFF004E5C), onTertiaryContainer = Color(0xFFA9EDFF),
    error = Color(0xFFFFB4AB), onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0F0D15), onBackground = Color(0xFFE6E1E9),
    surface = Color(0xFF0F0D15), onSurface = Color(0xFFE6E1E9),
    surfaceVariant = Color(0xFF49454F), onSurfaceVariant = Color(0xFFCAC4CF),
    surfaceContainerLowest = Color(0xFF0A0910), surfaceContainerLow = Color(0xFF17151D),
    surfaceContainer = Color(0xFF1C1A22), surfaceContainerHigh = Color(0xFF26242D),
    surfaceContainerHighest = Color(0xFF312F38),
    outline = Color(0xFF948F99), outlineVariant = Color(0xFF49454F),
    inverseSurface = Color(0xFFE6E1E9), inverseOnSurface = Color(0xFF313036),
    inversePrimary = Color(0xFF6A3DE8), scrim = Color(0xFF000000),
)
```

---

## 4. Screen inventory

| # | Screen | Mock | Status | Data |
|---|---|---|---|---|
| 00 | Design system | `00-design-system.svg` | new | n/a |
| 01 | Home / Trending | `01-home-trending.svg` | redesign | trending, stickers/trending, trending/searches |
| 02 | Explore (Categories) | `02-explore-categories.svg` | redesign | categories, random |
| 03 | Category → Subcategories | `03-category-detail.svg` | redesign | categories/{cat} |
| 04 | Search, idle | `04-search-idle.svg` | **new** | trending/searches, local recents |
| 05 | Search, autocomplete | `05-search-suggestions.svg` | **new** | search/tags, tags/related |
| 06 | Search results | `06-search-results.svg` | redesign | search, stickers/search |
| 07 | GIF Detail | `07-gif-detail.svg` | redesign | route arg, gifs/{id}, related |
| 08 | Quick preview sheet | `08-quick-preview-sheet.svg` | replaces `GiphDialog` | n/a |
| 09 | Saved (Favorites) | `09-saved-favorites.svg` | redesign | Room |
| 10 | Settings | `10-settings.svg` | **new** | local prefs |
| 11 | System states | `11-states.svg` | **new** | Paging `LoadState` |

**Navigation model.** There are 4 top-level tabs: **Home · Explore · Search · Saved**. Category, Results, Detail and
Settings are pushed destinations. Detail and Settings hide the bottom bar. Tabs use
`popUpTo(startDestination) { saveState = true }; launchSingleTop = true; restoreState = true`, and the selected
state is derived from `currentBackStackEntry.destination.hasRoute<…>()`.

New routes in `Screen`: `Settings`, `SearchResults(query: String, type: MediaType)`. `Search` becomes the
idle/autocomplete tab with no args. `DetailItem` stays as it is.

---

## 5. Reusable components (in `:core:ui`, `com.morozco.core.ui.components`)

| Component | Replaces / used by |
|---|---|
| `GiphiertoTheme` + `GiphiertoBrand` (gradient, wordmark) | moves out of `:app` so `:presentation` previews can use it |
| `GifTile(image, onClick, onLongClick, badge)`: aspect-ratio-aware, 14dp radius, Coil placeholder in `surfaceContainerHigh` | the 4 copy-pasted `Card + AsyncImage` blocks |
| `GifStaggeredGrid(items: LazyPagingItems<Image>, …)`: includes the append-loading and append-error footer | Home, Results, Category, Saved, Detail "More like this" |
| `CategoryCard(title, subtitle, media, featured)` | Explore, Category, Search idle |
| `FilterChipRow`, `MediaTypeToggle`, `RatingChip` + `RatingSheet` | Home, Results, Settings |
| `GiphiertoSearchBar` (field + suggestions slot) | Home (entry), Search |
| `GifQuickPreviewSheet` (ModalBottomSheet) | replaces `GiphDialog` |
| `EmptyState(icon, title, body, action)`, `SkeletonGrid`, `ErrorState` | all lists |
| `PoweredByGiphy` | Settings, feed footer |

Every component gets `@Preview`s in light and dark, plus a font-scale-1.5 variant.

---

## 6. Phased plan

Each phase is shippable on its own, ends with `assembleLocalDebug` + `ktlintCheck` + `detekt` green, and is one PR.
Sizes: S ≈ ½–1 day, M ≈ 2–3 days, L ≈ 4–5 days.

### Phase 0: Foundations and API fixes (M)
* Fix the API bugs in §1.2: the `type`/`rating` mix-up, the header duplication, the `GetRelated` type, and debug-only logging.
* Extend the models: `Image` gets `rating`, `user` (`username`, `display_name`, `avatar_url`, `is_verified`), `source_tld`,
  and `width`/`height` on `fixed_width`, `fixed_height` and `original`. Add `fixed_width` and `fixed_width_still` renditions.
  Use defaults everywhere so existing favorites still decode.
* Room: bump `AppDatabase` to v2 with a migration that adds `width`, `height`, `rating` and `savedAt` columns to `ImageEntity`.
* Add `MediaType { GIFS, STICKERS }`, and route `type` to `/v1/{gifs|stickers}/…`.
* **Acceptance:** trending honours rating, the grid has no reflow (tiles are sized from dimensions), and existing favorites survive the upgrade.

### Phase 1: Design system (M)
* New colour schemes (§3.3) with every M3 role mapped. Typography, shapes and the `GiphiertoBrand` gradient.
* Move the theme to `:core:ui` (Java 17 module, `src/main/java`) and keep `:app` as a thin caller.
* Build the component library in §5 with previews. No screen changes yet.
* **Acceptance:** previews render in light and dark, all text roles pass contrast checks, and the Detekt `FunctionNaming` suppressions follow the existing pattern.

### Phase 2: App shell and navigation (S)
* 4-tab `NavigationBar` with the correct selected state and state restoration. Per-screen top bars move into the screens.
  Edge-to-edge insets. The bottom bar is hidden on Detail and Settings.
* Rename the legacy `giphierApp`/`giphierTopAppBar` composables to PascalCase as part of the rewrite (they're being replaced anyway).
* **Acceptance:** back-stack behaviour per tab works, rotation keeps scroll position, and no duplicate destinations appear on repeated tab taps.

### Phase 3: Home (M)
* Header, search entry pill, GIFs/Stickers toggle, rating chip + sheet, trending-search chips, and the 2-column grid with skeleton, error and footer states.
* New: `TrendingSearchesUseCase` (`/v1/trending/searches`), cached in the ViewModel.
* `DashboardUIState` drops the unused `listOfCategories` and gains `mediaType`, `rating` and `trendingSearches`.

### Phase 4: Search (L)
* New Search tab: focused field, local recents, trending chips and a category carousel.
* Autocomplete: debounce 300ms on a `StateFlow<String>`, with `flatMapLatest` → `/v1/gifs/search/tags`. Related tags come from `/v1/tags/related`.
* Results screen: query bar, filters, total count, related chips and a shared grid.
* Recent searches need storage. Use a small Room table (no new dependency, recommended) or DataStore (new dependency, needs approval).

### Phase 5: Explore and Category (M)
* Featured card plus a 2-column card grid with a scrim. Shuffle uses `/v1/gifs/random` → Detail.
* Category screen: collapsing hero (`LargeTopAppBar` + `exitUntilCollapsedScrollBehavior`), filter chips and a 3-column tile grid.
* Investigate first: does `/v1/gifs/categories/{cat}` still return data? If not, the Category screen uses
  `subcategories` from the `/categories` payload (already in `Data.subcategories`) plus `search` for tile media.

### Phase 6: Detail and quick preview (M)
* Immersive media header, rating and type badges, creator row, actions (Save, Share, **Copy link** to the clipboard
  with a snackbar, Open source), tag chips and a "More like this" grid.
* Shared-element transition from the tile.
* `GifQuickPreviewSheet` replaces `GiphDialog` in Home, Results and Saved. Delete `GiphDialog` once nothing references it.

### Phase 7: Saved (S)
* Count badge, sort (Recent, Oldest, A–Z, which needs `savedAt`), heart badges, a long-press sheet with Remove + undo snackbar, and an empty state.
* Optional: refresh stale metadata via `/v1/gifs?ids=`.

### Phase 8: Settings (M)
* Theme (System, Light, Dark), content rating, autoplay, data saver, clear history, licences, version, and "Powered by GIPHY".
* Needs a persisted preferences store. **DataStore is not in the catalog, so it needs your approval.**
  The alternative is a Room `settings` table or `SharedPreferences` behind a `SettingsRepository` interface in `:domain`.
* Rating and media type flow into every repository call through a `SettingsRepository.observe()`.

### Phase 9: Polish and quality (M)
* Motion pass, haptics on save, and a predictive back gesture.
* Accessibility: TalkBack labels, a 200% font-scale pass, and a reduced-motion setting that stops autoplay.
* Performance: Coil memory/disk cache sizing, `fixed_width_downsampled` in grids and `original` only in Detail, and stable keys in lazy grids.
* Tests (JUnit 4, already on the classpath): ViewModel unit tests with fake repositories, plus Compose UI tests for
  empty, error and loading states. Turbine, MockK and AssertK are **not** added unless you approve.

---

## 7. Decisions needed from you

1. **Palette:** keep "Neon Pop" violet, or try another accent? The tokens are isolated, so a swap is cheap.
2. **Font:** bundle Plus Jakarta Sans in `res/font`, or stay on Roboto?
3. **Preferences storage:** approve DataStore as a new dependency, or use Room/SharedPreferences?
4. **Stickers:** include the GIFs/Stickers toggle in v2, or defer it?
5. **App name and wordmark:** the code says "Giphiertwo" and the repo says "Giphierto". The mocks use **giphierto**.

## 8. Risks

* **Legacy endpoints:** `categories/{cat}` and `related` are undocumented, so §6 Phase 5/6 includes fallbacks.
* **GIPHY rate limits:** beta keys allow about 100 calls/hour. Autocomplete debounce and in-memory caching of trending searches and categories are mandatory.
* **No CI build or test gate:** CI runs only `ktlintCheck`. Each phase must be verified locally (`assembleLocalDebug`, `test`, `detekt`).
