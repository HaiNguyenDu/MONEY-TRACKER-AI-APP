# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

---

## Quick Reference

**Project**: Money Tracker Ai — AI-powered personal finance Android app  
**Language**: Kotlin  
**UI Framework**: Jetpack Compose + Material 3  
**Architecture**: Clean Architecture light (feature-first)  
**Package**: `com.example.moneytrackerai`  
**App Class**: `MoneyTrackerAiApplication` / `MoneyTrackerAiApp`

For detailed rules, roles, architecture, and design system guidance, **always read `AGENTS.md` first**.

---

## Essential Build & Validation Commands

```bash
# Compile Kotlin (fastest check)
./gradlew :app:compileDebugKotlin

# Assemble debug APK
./gradlew :app:assembleDebug

# Run all tests
./gradlew :app:test

# Full build
./gradlew build

# Lint check
./gradlew lint
```

**Preferred workflow**:
1. Make code changes
2. Run `./gradlew :app:compileDebugKotlin` to verify syntax
3. If large feature: run `./gradlew :app:assembleDebug`
4. Update `docs/codex/PROJECT_MEMO.md` with changes and validation results

---

## Project Structure Quick Map

```
app/src/main/java/com/example/moneytrackerai/
├── app/                              # Application, MainActivity
├── core/
│   ├── di/                          # Hilt modules (Network, DataStore, Repository, Dispatcher)
│   ├── network/                     # Retrofit, OkHttp, Auth interceptor, TokenProvider
│   ├── datastore/                   # DataStore session/prefs
│   ├── designsystem/                # MtTheme, MtColors, typography, Mt* components
│   ├── common/                      # AppError, AppResult, shared models
│   ├── model/                       # Shared domain models
│   ├── navigation/                  # AppNavHost, navigation setup
│   └── device/                      # Device utilities
├── feature/                         # Feature modules (auth, wallet, category, transaction, report, home, etc.)
├── shared/                          # Reusable UI components (CategoryPickerBottomSheet, etc.)
└── [Resources: drawables, strings, values, animations]
```

**Key directories for common tasks**:
- **Add UI**: `feature/<feature>/presentation/` or `shared/component/`
- **Add domain logic**: `feature/<feature>/domain/`
- **Add API/data**: `feature/<feature>/data/`
- **Design system**: `core/designsystem/`
- **Network setup**: `core/network/`
- **DI bindings**: `core/di/`

---

## Key Files to Know

| File | Purpose |
|------|---------|
| `AGENTS.md` | Rules, architecture, design system (THE AUTHORITY) |
| `docs/codex/PROJECT_MEMO.md` | Session notes, status, known issues, API contracts |
| `app/build.gradle.kts` | Gradle config (do not modify `android {}` without permission) |
| `core/di/NetworkModule.kt` | Retrofit, OkHttp, auth interceptor setup |
| `core/designsystem/MtTheme.kt` | Color tokens, typography, shapes, spacing |
| `core/navigation/AppNavHost.kt` | App-level navigation graph |
| `app/src/main/AndroidManifest.xml` | App manifest |

---

## Architecture Pattern (Clean Architecture Light)

**Data flow**:
```
Composable Screen → Route → ViewModel → UseCase → Repository → Data Source → Retrofit API
```

**Layer separation**:
- **presentation**: Compose UI, Route, ViewModel, UiState, UiEvent, UiEffect
- **domain**: Models, repository interfaces, usecases
- **data**: Retrofit API, DTOs, mappers, repository implementations, data sources
- **core**: Shared infrastructure (DI, network, datastore, design system)

**Non-negotiable rules** (from AGENTS.md):
1. UI does NOT call Retrofit directly
2. ViewModel does NOT depend on DTO or Retrofit API
3. Every backend call goes through repository
4. Every DTO must be mapped to domain model
5. Use design system tokens, not hardcoded colors

---

## Common Development Tasks

### Adding a New Feature Screen

1. Create `feature/<feature>/presentation/` with:
   - `<Feature>Route.kt` — owns ViewModel, handles navigation
   - `<Feature>Screen.kt` — stateless UI
   - `<Feature>ViewModel.kt` — state & business logic
   - `<Feature>UiState.kt`, `<Feature>UiEvent.kt`, `<Feature>UiEffect.kt`

2. Create `feature/<feature>/domain/` with:
   - Domain models
   - Repository interface

3. Create `feature/<feature>/data/` with:
   - API / Retrofit interface
   - DTOs
   - Mapper
   - Repository implementation

4. Add to `core/di/RepositoryModule.kt`:
   ```kotlin
   @Binds
   fun bindXyzRepository(impl: XyzRepositoryImpl): XyzRepository
   ```

5. Add navigation to `core/navigation/AppNavHost.kt`

6. Update `docs/codex/PROJECT_MEMO.md` with:
   - Files created/modified
   - API contract
   - Any new design-system components added

### Adding UI Components

- **Reusable across features** → `shared/component/`
- **Design-system primitive** → `core/designsystem/`
- **Feature-specific only** → `feature/<feature>/presentation/component/`

Always use design-system tokens from `MtTheme` — no hardcoded colors.

### Updating State Management

Use:
- `StateFlow<UiState>` for persistent screen state
- `SharedFlow` or `Channel` for one-time events (navigation, snackbar, dialog)

Do NOT put one-time events in `UiState` unless there's a reset mechanism.

---

## Design System Quick Start

### Colors
```kotlin
MtColors.primary           // #8E54E9 (purple)
MtColors.secondaryAccent   // #FF5A96 (pink)
MtColors.accentBlue        // #4776E6
MtColors.background        // #11122C
MtColors.surfaceCard       // #272A5C
MtColors.success           // #00E676
MtColors.danger            // #FF4B4B
MtColors.textPrimary       // #FFFFFF
MtColors.textSecondary     // #B8B9D9
```

### Reusable Mt* Components
```kotlin
MtButton, MtOutlinedButton, MtGhostButton
MtTextField, MtSearchBar
MtCard, MtWalletCard, MtTransactionRow
MtEmptyState, MtLoadingOverlay, MtErrorState
```

### Spacing & Shapes
```kotlin
MtSpacing.xs (4), MtSpacing.sm (8), MtSpacing.md (12), MtSpacing.lg (16), MtSpacing.xl (20), MtSpacing.xxl (24)
MtShapes.small (8dp), MtShapes.medium (12dp), MtShapes.large (16dp), MtShapes.xl (24dp)
```

### Brand Assets
```
res/drawable/img_mascot_stand.webp      // Default mascot
res/drawable/img_mascot_sitdown.webp    // Sitting mascot
res/drawable/img_mascot_like.webp       // Success/thumbs-up
res/drawable/img_mascot_scan_bill.webp  // Bill scanning
res/drawable/img_logo.webp              // Logo transparent
res/drawable/img_logo_with_background.webp // Logo + background
```

Use `painterResource(id = R.drawable.img_mascot_stand)` in Compose.

---

## Dependency Injection (Hilt)

**Required annotations**:
- `@HiltAndroidApp` on `MoneyTrackerAiApplication`
- `@AndroidEntryPoint` on `MainActivity`
- `@HiltViewModel` on ViewModels

**DI module pattern**:
```kotlin
@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    @Singleton
    @Binds
    fun bindXyzRepository(impl: XyzRepositoryImpl): XyzRepository
}
```

Always use constructor injection in ViewModels.

---

## Network & Backend Integration

- **Retrofit setup**: `core/network/`
- **Base URL**: Centralized in `core/network/` (do not hardcode)
- **Auth**: Interceptor injects token from session
- **Token refresh**: Handled by interceptor
- **Safe API calls**: Wrapped in `AppResult<T>` / `AppError`

**DTO/Mapper pattern**:
```
LoginResponseDto → (mapper) → User (domain model)
```

Never expose DTOs to UI or ViewModel.

---

## Session Storage (DataStore)

Use DataStore for lightweight preferences:
- Access token
- Refresh token
- User ID
- Default wallet ID
- App settings

**Rules**:
- Never access DataStore directly from UI
- Centralize in `core/datastore/SessionDataStore.kt`
- TokenProvider reads from session
- Clear session on logout

---

## When to Update PROJECT_MEMO.md

After **every meaningful** coding task, add a session note:

```markdown
- YYYY-MM-DD: Brief summary. Files changed: `...`. Validation: `./gradlew :app:compileDebugKotlin` passed. Next: `...`.
```

Include:
- What was implemented/fixed
- Files changed
- Any new API contracts, design-system components, or architectural decisions
- Build/test results
- Known issues or blockers
- Next recommended task

---

## Common Gotchas

1. **Don't modify `android { }` in `app/build.gradle.kts`** — ask permission first
2. **Don't hardcode colors** — use `MtColors` from design system
3. **Don't put DTOs in UI** — they leak data-layer implementation
4. **Don't call Retrofit directly from ViewModel** — go through repository
5. **Don't create reusable components in feature folders** — move to `shared/component/`
6. **Don't forget to map DTOs** — every response must have a mapper
7. **Don't use raw `val state: MutableState`** — use `StateFlow` for ViewModel
8. **Don't expose mutable state** — use `StateFlow<T>`, not `MutableStateFlow<T>` in UI

---

## Quick Navigation Reference

- Auth screens: `feature/auth/presentation/`
- Wallet screens: `feature/wallet/presentation/`
- Transaction screens: `feature/transaction/presentation/`
- Category picker: `shared/component/CategoryPickerBottomSheet.kt`
- Design tokens: `core/designsystem/`
- App navigation: `core/navigation/AppNavHost.kt`
- Main app entry: `app/MoneyTrackerAiApplication.kt`

---

## Getting Help

1. **Architecture questions** → Read `AGENTS.md` first
2. **Project context** → Read `docs/codex/PROJECT_MEMO.md`
3. **Design questions** → Inspect `core/designsystem/` and existing screens
4. **API contracts** → Check `PROJECT_MEMO.md`, then ask backend team
5. **Dependencies** → Check `app/build.gradle.kts`

---

**Last Updated**: 2026-05-10  
**Authority**: `AGENTS.md` + `docs/codex/PROJECT_MEMO.md`
