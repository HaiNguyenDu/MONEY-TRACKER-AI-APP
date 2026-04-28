# Money Tracker Ai - Project Memo

## Current Status

This Android project is **Money Tracker Ai**, an AI-powered personal finance app built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Hilt**, **Retrofit/OkHttp**, **Coroutines/Flow**, and **DataStore**.

The Android source has already been initialized. Do not treat this as a brand-new empty project unless explicitly requested.

The app should be developed incrementally using **Clean Architecture light** and feature-first package organization.

Main persistent memory file:

```text
docs/codex/PROJECT_MEMO.md
```

Startup context order for future coding sessions:

1. `AGENTS.md`
2. `docs/codex/PROJECT_MEMO.md`
3. Relevant docs under `docs/codex/`
4. Relevant source files

---

## Project Identity

```text
Project name: Money Tracker Ai
Namespace: com.example.moneytrackerai
Application ID: com.example.moneytrackerai
Base package: com.example.moneytrackerai
Application class: MoneyTrackerAiApplication
Main composable: MoneyTrackerAiApp
```

---

## Non-Negotiable Project Rules

- Preserve existing Gradle `android { ... }` configuration unless explicitly permitted.
- Do not change namespace/applicationId/SDK versions/JVM target without explicit permission.
- Use Kotlin + Jetpack Compose + Material 3.
- Use Hilt for dependency injection.
- Use Retrofit + OkHttp for backend calls.
- Use DataStore for session/preferences.
- Use Coroutines + Flow/StateFlow.
- Use Clean Architecture light.
- UI must not call Retrofit directly.
- ViewModel must not depend on DTO or Retrofit API.
- DTOs must not leak to UI/domain.
- Every backend call should go through repository/usecase flow.
- Every DTO should map to domain model.
- Update this memo after every meaningful coding task.

---

## Recommended Architecture

Preferred flow:

```text
Composable Screen
→ Route
→ ViewModel
→ UseCase
→ Repository interface
→ Repository implementation
→ Remote/Local data source
→ Backend API / DataStore
```

Layer ownership:

```text
presentation = Compose UI, Route, ViewModel, UiState, UiEvent, UiEffect
domain       = model, repository interface, usecase
data         = Retrofit API, DTO, mapper, repository implementation, data source
core         = shared infrastructure, design system, network, datastore, navigation, utilities
```

Recommended package layout:

```text
app/src/main/java/com/example/moneytrackerai/
├── app/
├── core/
│   ├── common/
│   ├── model/
│   ├── network/
│   ├── datastore/
│   ├── designsystem/
│   ├── navigation/
│   └── di/
├── feature/
│   ├── auth/
│   ├── profile/
│   ├── wallet/
│   ├── category/
│   ├── transaction/
│   ├── transaction_item/
│   ├── bill_ai/
│   ├── budget_report/
│   ├── ai_chat/
│   └── location/
└── shared/
```

---

## Product Scope

Money Tracker Ai should support:

1. Auth and profile
2. Wallet management
3. Category management
4. Transaction CRUD
5. Transaction items
6. Uploads / attachments
7. AI bill scanning
8. Budgets
9. Reports
10. AI financial chat
11. Locations / places
12. Exchange rates
13. Dashboard / home insights

Recommended feature order:

1. Foundation verification
2. Auth
3. Profile
4. Wallets
5. Categories
6. Transactions
7. Transaction Items
8. Uploads / Attachments
9. AI Bill Scan
10. Budgets
11. Reports
12. AI Chat
13. Locations / Places
14. Exchange Rates
15. Dashboard

---

## Backend Context

Backend is expected to be a NestJS API for a personal finance app.

Android integration rules:

- Use stable JSON response shapes.
- Use ISO-8601 strings for timestamps.
- Use string IDs.
- Keep API models predictable for Kotlin serialization/Moshi/Gson.
- Use `Authorization: Bearer <accessToken>` for protected APIs.
- Keep tokens in DataStore/session source.
- Do not hardcode production backend URLs in random files.
- Use centralized Retrofit/OkHttp configuration.
- Map network errors to app-level errors before UI.

Suggested app result/error model:

```kotlin
sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Error(val error: AppError) : AppResult<Nothing>
}

sealed interface AppError {
    data object Network : AppError
    data object Unauthorized : AppError
    data object Forbidden : AppError
    data object NotFound : AppError
    data class Validation(val message: String?) : AppError
    data class Server(val code: Int, val message: String?) : AppError
    data class Unknown(val throwable: Throwable?) : AppError
}
```

---

## Design System Memory

The app must follow a premium dark FinTech design system based on the user-provided reference image.

### Visual Direction

The UI should feel:

```text
premium, clean, dark, modern, financial, calm, AI-powered, consistent
```

Use:

- Dark navy/purple background
- Purple primary actions
- Pink secondary accent
- Blue highlights
- Green success
- Red danger
- Soft rounded cards
- Clean typography hierarchy
- Minimal borders
- Subtle gradients
- Mobile-first Jetpack Compose UI

Avoid:

- Generic Material default appearance
- Random colors
- Crowded layouts
- Harsh shadows
- Inconsistent corner radius
- Tiny touch targets
- Scattered hardcoded styling

### Core Color Tokens

Use these tokens in `core/designsystem`:

```text
Background        #11122C
SurfaceCard       #272A5C
SurfaceCardAlt    #1B1D3E
Primary           #8E54E9
SecondaryAccent   #FF5A96
AccentBlue        #4776E6
Success           #00E676
Danger            #FF4B4B
Muted             #313469
TextPrimary       #FFFFFF
TextSecondary     #B8B9D9
TextMuted         #8D8FB3
Stroke            #3A3D73
```

Usage:

- `Background`: app screen background
- `SurfaceCard` / `SurfaceCardAlt`: card and panel surfaces
- `Primary`: primary CTA, focus border, selected state
- `SecondaryAccent`: secondary CTA, accent progress, emphasis
- `AccentBlue`: info/action icons
- `Success`: income/success
- `Danger`: expense/error
- `Muted`: disabled or secondary surface
- `TextPrimary`: main text
- `TextSecondary` / `TextMuted`: descriptions, metadata, captions
- `Stroke`: subtle border

### Typography

Target typography scale:

```text
Display Large      48sp / Bold
Display Medium     40sp / SemiBold
Heading 1          32sp / Medium or SemiBold
Heading 2          24sp / Medium
Body Large         18sp / Regular
Body Medium        16sp / Regular
Caption            14sp / Regular
Small Caption      12sp / Regular
```

Rules:

- Financial numbers can use large strong text.
- Metadata uses captions.
- Avoid text smaller than 12sp unless necessary.
- Maintain high contrast on dark surfaces.

### Shape Tokens

```text
Small    8dp
Medium   12dp
Large    16dp
XLarge   24dp
Pill     50%
```

Rules:

- Buttons: pill or 16dp+
- Cards: 20dp to 24dp
- Inputs: 16dp to 24dp
- Bottom sheets/dialogs: 24dp top corners
- Transaction rows: 16dp to 20dp

### Spacing

Use 8dp spacing scale:

```text
4, 8, 12, 16, 20, 24, 32, 40
```

Rules:

- Screen horizontal padding: 20dp or 24dp
- Card padding: 16dp to 24dp
- Row vertical padding: 12dp to 16dp
- Minimum touch target: 48dp

### Compose Component Naming

Reusable design system composables should use `Mt` prefix:

```text
MtTheme
MtColors
MtTypography
MtSpacing
MtShapes
MtButton
MtOutlinedButton
MtGhostButton
MtTextField
MtSearchBar
MtCard
MtInsightCard
MtWalletCard
MtTransactionRow
MtCategoryChip
MtEmptyState
MtLoadingOverlay
MtErrorState
MtSuccessSnackBar
```

### Component Rules

Buttons:

- Primary button: purple `Primary`, white text, pill shape, 52-56dp height.
- Secondary button: `SecondaryAccent`, white text, pill shape.
- Outlined/card button: dark surface fill, subtle stroke.
- Ghost button: transparent, accent text, no heavy border.

Inputs:

- Dark card surface.
- Rounded pill/large radius.
- Focused border uses `Primary`.
- Error border uses `Danger`.
- Placeholder uses `TextSecondary`.
- Supporting/error text below input.

Cards:

- Rounded 20dp to 24dp.
- Dark elevated surface.
- Optional subtle border.
- Optional gradient for wallet/hero cards.
- Content padding 16dp to 24dp.
- Avoid harsh shadows.

Rows:

- Transaction row: icon/avatar left, title/subtitle, amount right.
- Expense amount should visually indicate negative/danger.
- Income amount should visually indicate success.
- Bill item row supports editable item details.
- AI chat bubble uses soft purple/card tint.

States:

- Create consistent empty/loading/error/success state components.
- AI scanning/loading state should feel polished but not distracting.
- Empty state should include icon, title, description, optional CTA.

Implementation:

- Prefer Material 3 underneath custom components.
- Do not scatter raw hex values in feature screens.
- Keep design system components small and reusable.
- Feature screens should import `core.designsystem`.
- Do not add visual dependencies unless explicitly needed.

---

## Compose Screen Pattern

Each feature screen should usually include:

```text
FeatureRoute.kt
FeatureScreen.kt
FeatureViewModel.kt
FeatureUiState.kt
FeatureUiEvent.kt
FeatureUiEffect.kt
```

Rules:

- Route collects state and effects.
- Screen is as stateless as possible.
- State goes down.
- Events go up.
- Use `collectAsStateWithLifecycle`.
- Do not pass `NavController` deep into screens.
- Use `StateFlow` for persistent UI state.
- Use `SharedFlow`/Channel/UiEffect for one-time events.

---

## Network / Session Notes

Network layer should include:

```text
core/network
core/datastore
core/di
```

Recommended pieces:

- Retrofit provider
- OkHttp provider
- Auth interceptor
- Token provider
- Safe API call helper
- Error mapper
- Session DataStore

DataStore may store:

- Access token
- Refresh token
- User ID
- Default wallet ID
- App settings

Never log tokens, passwords, refresh tokens, or sensitive user data.

---

## Current Completed Work

- Project memory initialized.
- Android project rules documented.
- Design system memory created from the provided reference image.
- Recommended architecture and package structure established.
- Compose design system implemented under `core/designsystem` with `MtTheme`, color/typography/shape/spacing/gradient tokens, and reusable Material 3 based components.
- `MtTheme` is applied at the app root via `MoneyTrackerAiApp`; legacy `MoneyTrackerAiTheme` and `App*` components now delegate to the `Mt*` design system for compatibility.
- Polished Sign In and Sign Up Compose UI screens implemented from the provided visual references using the app design system, `img_logo.webp`, and existing `ic_google.webp`.
- Sign In/Sign Up ViewModels use `StateFlow` for form state, `Channel` effects for navigation/placeholders, local field validation, password visibility toggles, and placeholder submit behavior only. No API integration was added.
- Navigation now includes `signin` and `signup` routes; splash enters `signin`, switching between auth screens is wired, and successful placeholder auth navigates to the existing home placeholder.
- Nimbus Sans typography system is wired into the design system. `NimbusSans` uses local font resources `font_nimbussan_light.otf`, `font_nimbussan_regular.otf`, and `font_nimbussan_bold.otf`; `MoneyTrackerTypography` exposes reusable text tokens and `MoneyTrackerMaterialTypography` is used by `MtTheme`.
- Sign In/Sign Up screens and auth presentation components now use `MoneyTrackerTypography` tokens directly for titles, subtitles, captions, action text, field labels, Google button text, password toggle text, and primary button text through `MtButton`.
- Sign In/Sign Up UI has been adjusted closer to the provided references: full-screen purple/blue gradient background, standalone pill inputs with leading icons, password eye toggle icons, larger centered header typography, reference-style auth copy, uppercase divider text, and no form card wrapper.
- Typography vertical alignment has been normalized for Nimbus Sans. `MoneyTrackerTypography` now applies explicit line heights and consistent Android font padding, `MtTextField` no longer forces `lineHeight = 0.sp`, and Google auth button text uses the shared button typography.

---

## In-Progress Work

- Foundation/design system setup is complete enough for incremental feature screen migration.

---

## Pending Modules

- Foundation verification
- Design system implementation
- Auth
- Profile
- Wallets
- Categories
- Transactions
- Transaction Items
- Uploads / Attachments
- AI Bill Scan
- Budgets
- Reports
- AI Chat
- Locations / Places
- Exchange Rates
- Dashboard

---

## Validation Commands

Use the narrowest useful validation command first:

```bash
./gradlew :app:compileDebugKotlin
```

Then, when needed:

```bash
./gradlew :app:assembleDebug
./gradlew test
./gradlew lint
./gradlew build
```

Record command results in this memo after meaningful changes.

---

## Known Issues

- No known source-code issue has been recorded yet.
- `PROJECT_MEMO.md` was initially empty before this memory bootstrap.
- Existing feature screens still use some compatibility `App*` wrappers; migrate screens incrementally when working on each feature.
- Sign In/Sign Up submit and Google auth actions are placeholders only; backend auth and Google auth SDK integration are not connected yet.
- Forgot password currently emits a route callback but has no destination screen yet.
- Sign Up currently follows the provided reference with full name, email, and password fields only; the previous confirm-password state/event remains in code for future use but is not shown or required by the current UI.

---

## Next Recommended Task

Implement real auth integration for the polished Sign In flow, or add a matching forgot-password placeholder screen before backend auth wiring. When polishing screens, use `MoneyTrackerTypography`/`MtTypography` tokens instead of hardcoded text styles.

---

## Prompt for Next Codex Task

```text
Read AGENTS.md and docs/codex/PROJECT_MEMO.md first. Implement the Money Tracker Ai Compose design system under core/designsystem based on the design-system memory. Create theme tokens and reusable components only; do not refactor feature screens yet unless needed for compile. Preserve existing Gradle android config. Use Material 3, Kotlin, Compose, clean small files, and run ./gradlew :app:compileDebugKotlin if possible. Update docs/codex/PROJECT_MEMO.md after changes.
```

---

## Session Notes

- 2026-04-27: Bootstrapped project memory for Android app. Added architecture rules, design system memory, package structure, validation commands, and next recommended task. Files to add/update: `AGENTS.md`, `docs/codex/PROJECT_MEMO.md`. Commands run: not run yet. Next: implement `core/designsystem`.
- 2026-04-27: Implemented the Money Tracker Ai Compose design system. Files changed: `app/src/main/java/com/example/moneytrackerai/core/designsystem/MtColors.kt`, `MtTypography.kt`, `MtShapes.kt`, `MtSpacing.kt`, `MtGradient.kt`, `MtTheme.kt`, `component/MtButton.kt`, `MtTextField.kt`, `MtCard.kt`, `MtChip.kt`, `MtTransactionRow.kt`, `MtWalletCard.kt`, `MtInsightCard.kt`, `MtState.kt`, compatibility files under `core/designsystem/theme` and `core/designsystem/component/App*.kt`, and `app/MoneyTrackerAiApp.kt`. Commands run: `./gradlew :app:compileDebugKotlin`. Result: passed. Known issues: current feature screens are not fully migrated and still use compatibility wrappers. Next: polish splash/login with brand assets and `Mt*` components.
- 2026-04-27: Implemented polished Sign In and Sign Up UI from provided references. Files changed: `feature/auth/presentation/signin/*`, `feature/auth/presentation/signup/*`, `feature/auth/presentation/component/AuthHeader.kt`, `AuthPasswordTextField.kt`, `AuthDivider.kt`, `GoogleAuthButton.kt`, `AuthBottomSwitchText.kt`, `AuthScreenBackground.kt`, `AuthFieldLabel.kt`, `core/navigation/AppRoute.kt`, `core/navigation/AppNavHost.kt`, `core/designsystem/component/MtTextField.kt`, `core/designsystem/component/MtButton.kt`. UI/assets used: `img_logo.webp` for auth header and existing `ic_google.webp` for Google auth button. Commands run: `./gradlew :app:compileDebugKotlin`. Result: passed. Known issues: submit/Google/forgot-password are placeholder effects only. Next: connect auth backend or add forgot-password screen.
- 2026-04-27: Created shared Nimbus Sans typography system. Files changed: `core/designsystem/MtFontFamily.kt`, `core/designsystem/MtTypography.kt`, `core/designsystem/MtTheme.kt`, `core/designsystem/theme/Type.kt`, `docs/codex/PROJECT_MEMO.md`. Font files used: `res/font/font_nimbussan_light.otf`, `font_nimbussan_regular.otf`, `font_nimbussan_bold.otf`. Theme wiring: `MtTheme` now uses `MoneyTrackerMaterialTypography`; `MtTypography.*` remains as compatibility access to the same tokens. Commands run: `./gradlew :app:compileDebugKotlin`. Result: passed. Known issues: none for typography. Next: use typography tokens while integrating/polishing auth and future screens.
- 2026-04-27: Applied the new Nimbus Sans typography tokens to Sign In/Sign Up UI and auth components. Files changed: `feature/auth/presentation/signin/SignInScreen.kt`, `feature/auth/presentation/signup/SignUpScreen.kt`, `feature/auth/presentation/component/AuthBottomSwitchText.kt`, `AuthFieldLabel.kt`, `AuthDivider.kt`, `AuthPasswordTextField.kt`, `GoogleAuthButton.kt`, `core/designsystem/component/MtButton.kt`, `core/designsystem/component/MtTextField.kt`, `docs/codex/PROJECT_MEMO.md`. Commands run: `./gradlew :app:compileDebugKotlin`. Result: passed. Known issues: auth actions remain placeholders. Next: add forgot-password screen or connect auth backend.
- 2026-04-27: Revised Sign In/Sign Up to more closely match the provided `SignIn.png` and `SignUp.png` references. Files changed: `feature/auth/presentation/signin/SignInScreen.kt`, `feature/auth/presentation/signup/SignUpScreen.kt`, `feature/auth/presentation/signup/SignUpViewModel.kt`, `feature/auth/presentation/component/AuthHeader.kt`, `AuthIcon.kt`, `AuthPasswordTextField.kt`, `AuthScreenBackground.kt`, `core/designsystem/component/MtTextField.kt`, drawable icons `ic_auth_mail.xml`, `ic_auth_lock.xml`, `ic_auth_person.xml`, `ic_auth_eye.xml`, `ic_auth_eye_off.xml`, `docs/codex/PROJECT_MEMO.md`. Commands run: `./gradlew :app:compileDebugKotlin`. Result: passed. Known issues: auth actions remain placeholders; Sign Up confirm-password is not shown to match the current reference. Next: visual QA on device/emulator, then connect auth backend or add forgot-password screen.
- 2026-04-28: Fixed global text vertical alignment issue caused by Nimbus Sans metrics plus inconsistent text style configuration. Files changed: `core/designsystem/MtTypography.kt`, `core/designsystem/component/MtTextField.kt`, `feature/auth/presentation/component/GoogleAuthButton.kt`, `docs/codex/PROJECT_MEMO.md`. Commands run: `./gradlew :app:compileDebugKotlin` first failed in sandbox because Gradle could not create wrapper lock files under `C:\Users\CodexSandboxOffline\.gradle`; reran with approval and it passed. Result: passed. Next: visually verify Sign In/Sign Up on emulator/device.
