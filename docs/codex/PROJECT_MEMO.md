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
- Real Sign In / Sign Up backend authentication is implemented through `LoginUseCase` / `RegisterUseCase` -> `AuthRepository` -> `AuthRemoteDataSource` -> Retrofit `AuthApi`.
- Retrofit base URL is exposed as `BuildConfig.API_BASE_URL` from `local.properties` key `API_BASE_URL`; the value is normalized with a trailing `/` before reaching Retrofit.
- Auth endpoints integrated: `POST auth/login`, `POST auth/register`, and `GET auth/me`. Auth DTOs are isolated under `feature/auth/data/remote/dto` and mapped to domain `AuthSession` / `User`.
- Successful login/register saves `accessToken`, `refreshToken`, `userId`, `email`, `username`, `firstName`, `lastName`, and `avatar` in `SessionDataStore`.
- App startup now uses an auth gate on the splash route. If DataStore has an access token, navigation goes directly to Home; otherwise it opens Sign In. Startup currently trusts the stored token and does not call `/auth/me` yet.
- Splash presentation was reviewed and cleaned: `SplashRoute` now keeps navigation as a route-level side effect with a minimum display duration and single-navigation guard, while `SplashScreen` remains UI-focused, uses design-system spacing/typography, app `BuildConfig.VERSION_NAME`, safe-area padding, and accessible loading/mascot descriptions.
- Centralized auth/network error handling now parses Retrofit `Response<T>` error bodies in `safeApiCall`, maps flexible backend error JSON into `AppError`, distinguishes network/timeout/HTTP/server/validation errors, and exposes a shared `AppError.toUserMessage()` mapper. Sign In and Sign Up now display backend messages such as `Invalid email or password` instead of always showing a generic connection message.
- Debug builds allow local cleartext HTTP via `app/src/debug/AndroidManifest.xml` only. Current `local.properties` contains `API_BASE_URL = "http://192.168.1.115:3000/api/v1"`; Gradle normalizes the trailing slash. Android Emulator should use `http://10.0.2.2:3000/api/v1/`, while a physical device should use the backend machine LAN IP.
- Login request payload now matches the backend contract: `identifier`, `password`, and `deviceId`. The presentation layer still collects the email/identifier text; data layer maps it to `identifier`, and `deviceId` is supplied through `DeviceIdProvider` using `Settings.Secure.ANDROID_ID` with a safe fallback.
- Localization support has been added for English and Vietnamese. Default strings live in `app/src/main/res/values/strings.xml`; Vietnamese strings live in `app/src/main/res/values-vi/strings.xml`. Implemented screens/components now use `stringResource`, `UiMessage` keys for ViewModel-generated static messages, and `AppError.localizedMessage()` in Compose for localized fallback errors while preserving backend/server messages as dynamic text.
- Category SVG icon integration is in place. Usable SVGs from `D:\Logo\ICON_SVG` were converted to Android VectorDrawable XML under `app/src/main/res/drawable/` with `ic_category_` resource names. `CategoryIcon` centralizes stable backend/UI icon keys, drawable resources, and localized labels; backend/API storage should use the string key such as `food_and_drinks`, `transportation`, or `salary`, never Android drawable IDs. Reusable Compose UI is available through `shared/component/CategoryIconView.kt`, plus category picker/chip components under `feature/category/presentation/component/`.
- Global in-app notification banners are implemented. `AppNotificationController` is a Hilt singleton under `core/common/notification` and emits shared notifications; `AppNotificationHost` is attached once in `MoneyTrackerAiApp` above `AppNavHost`. Banners support success/error/warning/info, optional title, optional leading icon, manual dismiss, top safe-area placement, right-to-left slide/fade animation, and auto dismiss after the notification duration. Sign In now shows a localized success banner before navigating home.
- Add Wallet foundation and first-wallet-required setup flow are implemented. Wallet backend calls go through `CreateWalletUseCase` / `HasWalletsUseCase` -> `WalletRepository` -> `WalletRemoteDataSource` -> Retrofit `WalletApi`. Auth success and splash startup now check whether the user has wallets; users with no wallet are routed to `add_wallet?setupRequired=true` and cannot use the normal back action until the first wallet is created. After successful first wallet creation, navigation goes to Home and clears setup from the back stack.
- Add Wallet UI is implemented in Compose with Money Tracker Ai design tokens: gradient dark background, live wallet preview card, localized fields, type/currency/color/icon selectors, default/exclude toggles, note field, inline server error banner, loading CTA, and success notification. Request shape sent to `POST /wallets`: `name`, `icon`, `description`, `balance`, `currencyCode`, `isDefault`, `isExcludedFromReport`. Wallet list check uses `GET /wallets?page=1&limit=1`.
- Automatic refresh token handling is implemented at the OkHttp layer. `AuthInterceptor` attaches `Authorization: Bearer <accessToken>` only for non-auth endpoints. `TokenAuthenticator` handles protected 401 responses, calls `POST auth/refresh` through a public Retrofit/OkHttp client without auth interceptor/authenticator recursion, saves rotated tokens/session data, and retries the original request with the new access token. Concurrent 401 responses are serialized with a refresh lock; requests that waited for another refresh reuse the latest token instead of refreshing again. Retry loops stop after the first retry response.
- Session expiration is app-level and UI-safe: refresh 400/401/403 or malformed refresh success clears `SessionDataStore`, emits `AuthSessionExpiredNotifier`, and `AppNavHost` navigates to Sign In while showing a localized global error banner. Network/timeout/server failures during refresh do not clear the session immediately; the original request fails through centralized error handling.
- A premium floating bottom navigation bar is implemented at the app shell. `CoinyBottomNavigationBar` lives in `shared/component`, uses design-system colors/shapes/spacing, has four side tabs (`home`, `wallet`, `transactions`, `profile`), and a larger center AI Chat action that navigates to `ai_chat`. The bar is overlaid once in `MoneyTrackerAiApp`, shown only on main tab destinations, and hidden on auth, splash, Add Wallet setup, AI Chat, and other non-main routes. Normal tab navigation uses `launchSingleTop`, `saveState`, and `restoreState`.
- The standalone Wallets List screen is implemented as `wallet_list`, separate from the bottom-tab `wallet` route so the bottom navigation is not shown on this dedicated screen. It loads real wallet data through `WalletListViewModel` -> `GetWalletsUseCase` -> `WalletRepository`, computes total balance from wallets that are not `isExcludedFromReport`, counts excluded wallets for the summary note, and displays each wallet as a premium animated card. `wallet_detail/{walletId}` is wired as a minimal detail route placeholder so card taps have a real navigation target.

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

## QA Verification - 2026-05-05

Build verification:

- `./gradlew :app:compileDebugKotlin --console=plain`: passed.
- `./gradlew :app:assembleDebug --console=plain`: passed, debug APK built successfully.

Backend wiring status for newly implemented screens:

- Transactions tab: real API wiring through `GET transactions` with `startDate`, `endDate`, optional `type`, `walletId`, `categoryId`, `page`, and `limit`. Auth token is applied by `AuthInterceptor` for non-auth endpoints. DTO/JSON maps through `TransactionMapper` to domain `Transaction`, then ViewModel maps to UI models. Loading, error, retry, and empty states exist. Mock remaining: summary cards and AI insight are calculated locally from loaded transactions; advanced filter sheets and transaction detail navigation are placeholders.
- Add Transaction: real API wiring through `POST transactions`; wallet options load through `GET wallets`. Auth token is applied. `CreateTransactionDraft` maps to `CreateTransactionRequestDto`; create response maps back to domain `Transaction`, with a fallback domain object if response body lacks transaction data. Loading/saving and inline/backend error states exist; no full empty state needed for a form. Mock/placeholders remaining: category options are local fallback with null IDs, date-time picker, currency picker, attachment/bill-scan picker, and location picker are route callbacks only.
- Add Transaction Item bottom sheet: local reusable form component only; no direct endpoint. Saved items are included in parent Add Transaction `POST transactions` payload. It has local validation/error text and no backend loading/empty state by design. Mock remaining: item category choices come from parent fallback categories until real Category API is wired.
- Select Category bottom sheet: local reusable picker only; no direct endpoint. It maps icon keys through `CategoryIcon` resources and supports empty/search states. Loading/error are parent responsibilities. Mock remaining: Add Transaction currently feeds fallback categories, not backend category data.
- Budget tab: real API wiring through `GET budgets/summary` with `period`, `startDate`, `endDate`, and `includeCategoryBudgets=true`. Auth token is applied. Flexible JSON maps through `BudgetMapper` to domain `BudgetSummary`, then UI models. Loading, error/retry, and empty states exist. Mock remaining: no confirmed live response QA beyond emulator smoke display; budget detail route is still placeholder.
- Add Budget: real API wiring through `POST budgets`. Auth token is applied. Request DTO and response mapping to domain `Budget` are implemented. Loading/create and inline validation/backend error states exist; no full empty state needed for a form. Mock remaining: category picker uses temporary local expense categories and may send icon-key IDs instead of backend UUIDs for category budgets.
- Edit Budget: repository/usecase/API support exists for `PATCH budgets/{id}` and `DELETE budgets/{id}`, but there is no Edit Budget route/screen implemented yet.
- Wallet Detail: real API wiring through `GET wallets/{id}` and `DELETE wallets/{id}`. Auth token is applied. Wallet DTO/JSON maps to domain `Wallet`, then UI `WalletUiModel`. Loading and error/retry states exist. Empty state is not separate; missing/blank ID maps to `NotFound`. Mock remaining: wallet stats and recent transactions are hardcoded fallback data until wallet-specific report/transaction APIs are wired.
- Add/Edit Wallet: real API wiring through `POST wallets`, `GET wallets/{id}`, `PATCH wallets/{id}`, and `DELETE wallets/{id}`. Auth token is applied. Wallet request/response DTOs map through repository/domain/UI state. Edit loading skeleton, saving/deleting loading, inline validation, backend errors, and delete confirmation exist. No separate empty state is needed for a form. Mock remaining: none for core wallet create/update/delete fields, but no live destructive update/delete completion was performed during QA.

Emulator screenshot QA status:

- Emulator detected: `emulator-5554`.
- Installed and launched `app/build/outputs/apk/debug/app-debug.apk` successfully.
- Smoke-opened screens with existing emulator session: Home, Transactions tab, Add Transaction, Select Category expense tab, Budget tab, Add Budget, Wallet List, Wallet Detail, Edit Wallet.
- Captured local screenshots at repo root: `qa_launch_screen.png`, `qa_transactions_tab.png`, `qa_add_transaction_screen.png`, `qa_category_picker_expense.png`, `qa_budget_tab.png`, `qa_add_budget_screen.png`, `qa_wallet_list_screen.png`, `qa_wallet_detail_screen.png`, `qa_edit_wallet_screen.png`.
- Not captured yet: Add Transaction Item bottom sheet and Select Category income tab.
- Live backend observation from emulator: Transactions and Budget displayed loaded/empty backend-backed states without network error; Wallet List/Detail/Edit displayed live wallet data from backend. Create/update/delete actions were not submitted to avoid changing live data.

Manual QA checklist:

- Confirm emulator/device points to a reachable backend base URL. Emulator usually needs `API_BASE_URL=http://10.0.2.2:3000/api/v1/`; physical devices need the backend LAN IP.
- Sign in with a test account and verify token refresh by opening protected screens after access-token expiry.
- Transactions tab: verify loading, empty, error retry, month previous/next, all/income/expense filters, search, and no bottom-bar overlap.
- Add Transaction: fill amount/title/note, select wallet/category, open keyboard on all text fields, verify `imePadding`, save valid income and expense transactions, and verify backend-created rows appear after returning.
- Add Transaction Item bottom sheet: open add item, test quantity stepper, unit price auto total, manual total, category selection, note, exclude toggle, keyboard overlap, add/edit/delete item, and item-total mismatch warning.
- Select Category bottom sheet: capture expense and income tabs, test search, expand/collapse, selected preview, apply/cancel, empty search state, and long category names.
- Budget tab: verify summary values from backend, empty state with no budgets, error retry with backend offline, previous/next month, and create-budget navigation.
- Add Budget: create total budget and category budget using backend-valid category IDs once Category API is wired; test validation errors, period picker monthly/weekly/yearly, keyboard overlap, and backend overlap errors.
- Wallet Detail: verify live wallet fields, default/excluded badges, delete default-wallet blocked message, non-default delete confirmation with a safe test wallet, and no clipped large balances.
- Add/Edit Wallet: create a test wallet, edit name/type/icon/color/currency/default/excluded/description, verify PATCH persists after reopening, test delete on non-default wallet, and check keyboard/scroll behavior.

Known unverified items:

- No live create/update/delete was submitted during this QA pass.
- Add Transaction Item bottom sheet screenshot and income-tab category screenshot still need capture.
- Category API is not implemented, so transaction/budget category IDs remain fallback placeholders.
- Transaction Detail/Edit Transaction, Budget Detail/Edit Budget, attachment upload, AI bill scan, date-time picker, location picker, wallet-specific stats/recent transactions, and reports remain unimplemented or callback placeholders.

Next QA/development steps:

- Wire real Category API and replace fallback category IDs before validating category budgets and categorized transactions.
- Capture the two missing screenshots: Add Transaction Item bottom sheet and Select Category income tab.
- Run full live backend QA with disposable test data and verify create/update/delete persistence.

---

## Known Issues

- 2026-05-10: Implemented Transaction Detail as a child screen with real backend integration. Files changed: navigation (`AppRoute.kt`, `AppNavHost.kt`), transaction data/domain flow (`TransactionApi.kt`, `TransactionRemoteDataSource.kt`, `TransactionResponseDto.kt`, `TransactionMapper.kt`, `TransactionRepository.kt`, `TransactionRepositoryImpl.kt`, `Transaction.kt`), new usecases `GetTransactionDetailUseCase.kt` and `DeleteTransactionUseCase.kt`, new presentation package `feature/transaction/presentation/detail` (`TransactionDetailRoute.kt`, `TransactionDetailScreen.kt`, `TransactionDetailViewModel.kt`, `TransactionDetailUiState.kt`, `TransactionDetailUiEvent.kt`, `TransactionDetailUiEffect.kt`), `UiMessage.kt`, localized strings, and this memo. Route added: `transaction_detail/{transactionId}`; Transactions list, Home recent transaction callback, and Wallet Detail recent transaction callback now navigate to this route. API endpoints added: `GET transactions/{id}` for detail and `DELETE transactions/{id}` for deletion, both through ViewModel -> usecase -> domain repository -> repository implementation -> remote data source -> Retrofit API. DTO/domain mapping: transaction detail now preserves `description`, `createdAt`, `updatedAt`, `imageUrls`, nested `items`, item amount/quantity/unitPrice/category metadata, and AI/excluded flags; optional/missing fields fall back safely. UI implemented from the reference: dark compact header, large gradient hero card, wallet/category/date quick cards, AI detected card when `isAiDetection` is true, items card with total and mismatch warning, attachment card that opens the first image URL externally when available, note card, metadata card, edit placeholder action, delete confirmation dialog, loading/error/not-found states, and no bottom navigation. Delete behavior: confirmation is shown before calling the delete endpoint; success pops back and shows success notification; failure shows an error notification. Validation: `./gradlew :app:compileDebugKotlin --console=plain` passed and `./gradlew :app:assembleDebug --console=plain` passed. Device QA: installed/launched on connected Android device `36011JEHN12064`, opened Transactions, tapped a real transaction, verified logcat `GET http://192.168.1.154:3000/api/v1/transactions/{id}` returned `200 OK`, verified hero/items/note/metadata/actions render, verified scrolling, verified delete confirmation without confirming deletion, verified back returns to Transactions, and confirmed bottom nav is not drawn on detail. Screenshots captured: `docs/codex/screenshots/transaction_detail_loaded.png`, `transaction_detail_final_loaded.png`, `transaction_detail_scrolled.png`, `transaction_detail_delete_dialog.png`, `transaction_detail_edit_placeholder.png`, and `transaction_detail_back.png`. Known remaining issues: Edit Transaction screen is not implemented, so edit shows an info placeholder; attachment thumbnails use an icon placeholder because no image loader dependency is present; Wallet Detail recent transactions still include mock fallback data, so those mock IDs may open a not-found detail until wallet-specific real recent transactions are wired; destructive delete endpoint was not confirmed on live data to avoid deleting the tested transaction.
- 2026-05-10: Implemented Transactions Wallet Filter and Sort Transaction bottom sheets and wired them into the Transactions list filters. Files changed: transaction API/data/domain flow (`TransactionApi.kt`, `TransactionRemoteDataSource.kt`, `TransactionRepository.kt`, `TransactionRepositoryImpl.kt`, `GetTransactionsUseCase.kt`), Transactions presentation state/events/ViewModel/screen, shared `CategoryPickerBottomSheet.kt`, new `feature/transaction/presentation/component/WalletFilterBottomSheet.kt`, new `SortTransactionBottomSheet.kt`, localized strings in `res/values` and `res/values-vi`, and this memo. UI behavior: tapping the `Ví` chip opens a compact glassmorphism wallet picker with search, `Tất cả ví`, real wallet rows, selected outline/check state, and sticky `Xóa lọc`/`Áp dụng` actions; tapping `Sắp xếp` opens a matching sort picker with four options (`Mới nhất`, `Cũ nhất`, amount high-to-low, amount low-to-high) and sticky `Hủy`/`Áp dụng` actions. Existing Category and Date chips now reuse `CategoryPickerBottomSheet` and `TimePeriodPickerBottomSheet`; the shared category picker gained an optional clear-filter action for filter usage. Data behavior: wallet filter loads real wallets through `GetWalletsUseCase(page = 1, limit = 100)` and applies `walletId`; category filter loads the real category tree through `GetCategoriesUseCase(includeChildren = true)` and applies selected child `categoryId`; date filter applies explicit `startDate`/`endDate`; sort maps to backend query params `sortBy=date|amount` and `sortOrder=asc|desc`. Transactions reload from page 1 after any filter/sort change, reset pagination, keep selected chip labels compact with ellipsis, and still send `page=1&limit=30`. Validation: `./gradlew :app:compileDebugKotlin :app:assembleDebug --console=plain` passed. Device QA: installed/launched on connected Android device `36011JEHN12064`, opened Transactions, verified Wallet sheet, selected wallet `hello`, confirmed logcat request `GET transactions?...walletId=...&sortBy=date&sortOrder=desc&page=1&limit=30` returned `200 OK`; verified Sort sheet, selected amount high-to-low, confirmed logcat request `sortBy=amount&sortOrder=desc` returned `200 OK`; verified Category and Date chips open the existing reused sheets. Screenshots captured: `docs/codex/screenshots/transaction_filters_screen.png`, `transaction_wallet_filter_sheet.png`, `transaction_wallet_applied.png`, `transaction_sort_sheet.png`, `transaction_sort_applied.png`, `transaction_category_filter_sheet.png`, and `transaction_date_filter_sheet.png`. Known remaining issue: the top-right advanced filter icon still uses the older placeholder effect/no dedicated advanced filter panel; sorting assumes backend support for `sortBy`/`sortOrder`, with ViewModel local ordering only as a display safety net for loaded items if backend ignores those params.
- 2026-05-10: Completed focused bottom-sheet refinement and Add Budget category picker integration. Files changed: `shared/component/category/CategoryPickerBottomSheet.kt`, `feature/transaction/presentation/add/component/AddTransactionItemBottomSheet.kt`, shared time-period picker components (`TimePeriodPickerBottomSheet.kt`, `TimePeriodPickerHeader.kt`, `TimePeriodPickerTabs.kt`, `TimePeriodPickerFooter.kt`, `DateRangeCalendar.kt`, `MonthGrid.kt`, `YearGrid.kt`), and Add Budget files (`AddBudgetScreen.kt`, `AddBudgetUiState.kt`, `AddBudgetUiEvent.kt`, `AddBudgetViewModel.kt`). Audit findings: Category picker parent/search/footer areas, Add Transaction item inputs/quantity/category row, and TimePeriod month grid/footer were visually oversized and too dense on device. UI changes: Category picker now uses tighter sheet padding, smaller header/close/search/segmented controls, more compact parent cards/child rows/check circles/footer spacing, stable keyed parent rows, and preserves parent-group-only selection with child rows. Add Transaction item sheet now has a smaller header/close button, lower input heights, tighter preview pill, compact quantity stepper, smaller category row/icon choices, and keeps scroll/footer behavior for small screens. TimePeriod picker now has a lower max sheet height, fixed footer, scrollable body, smaller tabs/month/year/day cells, and a visible Apply/Clear footer on the tested device. Add Budget integration: the old local Add Budget category sheet/fallback category options were removed; `AddBudgetViewModel` now loads the real expense category tree once through `GetCategoriesUseCase(type = Expense, includeChildren = true)` and passes it to shared `CategoryPickerBottomSheet` with `allowedType = Expense`. Mapping behavior: Total Budget sends `categoryId = null`; Category Budget requires a selected selectable child category and sends `categoryId = selectedCategory.id`; switching back to Total clears the selected category. Validation: `./gradlew :app:compileDebugKotlin --console=plain` passed and `./gradlew :app:assembleDebug --console=plain` passed. Device QA: installed/launched on connected Android device `36011JEHN12064`, opened Add Transaction category picker, Add Transaction Item bottom sheet, Add Budget Category Budget selector, Add Budget category picker, and TimePeriod month picker; no crash observed and footers were reachable. Screenshots captured: `docs/codex/screenshots/bottom_sheet_category_picker_refined2.png`, `bottom_sheet_add_item_refined.png`, `bottom_sheet_budget_category_picker.png`, and `bottom_sheet_time_period_refined.png`. Known remaining issues: Add Budget Edit route/screen is still not implemented, so only the existing Add Budget form was integrated; Add Transaction Item still receives parent-provided category choices rather than opening the shared tree picker; broad Add Budget screen typography remains large and should be polished in a separate screen-level pass.
- 2026-05-10: Completed a focused UI refinement pass for the existing dark premium FinTech UI. Scope audited: design-system typography/button tokens, bottom navigation, Home, Transactions, and Budget high-impact surfaces; broader forms/bottom sheets remain for later targeted polish. Files changed: `core/designsystem/MtTypography.kt`, `core/designsystem/component/MtButton.kt`, `shared/component/CoinyBottomNavigationBar.kt`, `feature/home/presentation/HomeScreen.kt`, Home components (`HomeHeader.kt`, `HomeQuickActions.kt`, `TotalBalanceCard.kt`, `WalletHorizontalList.kt`), `feature/transaction/presentation/TransactionsScreen.kt`, and `feature/budget_report/presentation/component/BudgetSummaryCard.kt`. Token changes: display/title/body/button styles were reduced and moved from heavy Bold toward SemiBold/Medium for a cleaner finance-product feel; shared primary button min height changed from 56dp to 52dp. Shared component changes: bottom navigation height, item icon sizes, selected indicator, and center AI button were reduced slightly to feel less bulky while keeping touch targets. Home polish: reduced screen vertical spacing, header avatar/notification/name sizing, quick action icon containers, total balance card padding, wallet card width/height/padding, wallet section heading weight, and wallet amount hierarchy. Transactions polish: reduced top padding, header/title/action icon sizes, period pill density, AI insight card padding/icon, summary cards, search bar height, segmented control height, filter chip padding, transaction row padding/icon/title/subtitle/amount styles, and loading skeleton height; summary cards now fit three across instead of requiring horizontal scroll. Budget polish: total budget summary card padding/ring size/value hierarchy reduced; huge exceeded percentages now display as `999+%`, and large remaining amount is constrained to one line with ellipsis instead of breaking the card. Validation passed: `./gradlew :app:compileDebugKotlin --console=plain` and `./gradlew :app:assembleDebug --console=plain`. Device QA: installed and launched on connected Android device `36011JEHN12064`, opened Home, Transactions, and Budget; confirmed no crash and checked basic layout/clipping. Screenshots captured: `docs/codex/screenshots/ui_refinement_home.png`, `docs/codex/screenshots/ui_refinement_transactions.png`, and `docs/codex/screenshots/ui_refinement_budget.png`. Known remaining UI polish TODOs: Home hero balance is still intentionally dominant and may need a separate product decision for ultra-large balances; Budget exceeded amount is now safe but could use compact money formatting for cleaner display; Add Transaction, category picker, wallet detail/add-edit, Full Report, no-internet, and global banner still need a dedicated visual pass.
- 2026-05-10: Full-app stabilization audit plus critical Android fixes. Scope audited: navigation shell, auth/session gate, Home, Transactions, Add Transaction/category picker, Wallet list/detail/add-edit, Budget/Add Budget, Full Report, uploads placeholders, global notification, error/loading/empty states, and large-list risk areas. Critical fixes implemented: Home now degrades gracefully when Reports overview fails or the selected backend lacks Reports, keeping real wallets and recent transactions visible instead of showing a full-screen error; Transactions now uses backend paging/search through `GET transactions` with `page`, `limit`, and `search`, adds `TransactionPage`, repository/usecase paging support, debounced 300ms search, `OnLoadMore`, loading-more state, and stable keyed lazy rows instead of rendering all grouped rows inside one `LazyColumn` item. API behavior verified against `local.properties` base URL `http://192.168.1.154:3000/api/v1`: unauthenticated `/reports/overview` probe returns `401` instead of old route-level `404`, confirming the route is present; device logcat showed Home `GET reports/overview` 200, Home recent `GET transactions?page=1&limit=5` 200, Transactions tab `GET transactions?page=1&limit=30` 200, and search `GET transactions?search=food&page=1&limit=30` 200. Validation passed: `./gradlew :app:compileDebugKotlin --console=plain` and `./gradlew :app:assembleDebug --console=plain`. Device QA: installed and launched on connected Android device `36011JEHN12064`, opened Home with existing authenticated session, opened Transactions via bottom navigation, confirmed no fatal crash in filtered logcat, and captured screenshots `docs/codex/screenshots/full_app_qa_launch.png` and `docs/codex/screenshots/full_app_qa_transactions_paged.png`. Remaining prioritized TODOs from audit: Profile and AI Chat are still placeholders; Transaction Detail/Edit and advanced transaction filters are not implemented; Add Transaction upload/bill-image UI is still placeholder even though backend UploadsModule exists; Add/Edit Budget still needs real category tree picker integration and Edit Budget route; Wallet Detail still uses mock stats/recent transactions; TimePeriod preview amount dots are mock display data; no dedicated global no-internet overlay was validated; Full Report depends on Reports endpoints being available on the selected backend; forced offline/error and large multi-page scroll QA were not fully induced beyond endpoint/log verification.
- 2026-05-10: Stabilized and QA-tested the recently implemented Full Report screen. Files changed: `core/navigation/AppNavHost.kt`, `feature/report/presentation/full/FullReportRoute.kt`, `FullReportScreen.kt`, `FullReportUiEffect.kt`, `FullReportUiEvent.kt`, `FullReportUiState.kt`, `FullReportViewModel.kt`, `res/values/strings.xml`, `res/values-vi/strings.xml`, and this memo. Git status note: `app/src/main/ic_launcher-playstore.png` is present and staged as a new added file (`A`), not deleted; it does not exist in `HEAD`, so no restore was performed and the asset was left untouched. Architecture check: Full Report keeps Route-level StateFlow/effect collection, ViewModel -> usecase -> domain repository -> data repository -> remote data source -> Retrofit API, with DTO/JSON mapped to domain/UI models and auth handled by the existing interceptor. Stabilization changes: the header right action is now a safe export placeholder that shows the global info banner `Export report is coming soon`; main Full Report user-facing UI labels were moved to string resources with Vietnamese translations; Trend tab now has Day/Week/Month grouping chips and reloads `/reports/by-date` with `groupBy=day|week|month`; Home CTA remained scroll-reachable without bottom-nav overlap and uses `launchSingleTop`. Endpoints live-verified from logcat against `local.properties` base URL `https://dumpling-headrest-waggle.ngrok-free.dev/api/v1`: `GET reports/overview`, `GET reports/by-category`, `GET reports/by-wallet`, `GET reports/by-date`, and `GET reports/budget-progress` all returned `200 OK` for May 2026; month change to April 2026 reloaded the same endpoint set with `2026-04-01..2026-04-30`; Trend grouping triggered additional `by-date` calls for `groupBy=week` and `groupBy=month`, both `200 OK`. Validation: `./gradlew :app:compileDebugKotlin --console=plain` passed; `./gradlew :app:assembleDebug --console=plain` passed. Emulator QA: installed/launched on `emulator-5554`, used existing authenticated session, opened Home, tapped `View Full Report`, verified Overview/Category/Wallet/Trend/Budget tabs, verified selected month and previous-month reload, verified export placeholder banner, verified no bottom navigation is drawn on Full Report, and verified back returns to Home. Screenshots captured: `docs/codex/screenshots/full_report_overview.png`, `full_report_category.png`, `full_report_wallet.png`, `full_report_trend.png`, `full_report_budget.png`, `full_report_trend_week.png`, `full_report_trend_month.png`, `full_report_previous_month.png`, `full_report_export_placeholder.png`, `home_full_report_cta.png`, and `full_report_back_home.png`. Not tested: forced backend error state and true all-empty report state were not induced because the live backend was reachable and the account has a budget. Remaining TODOs: implement real export/share, complete i18n for ViewModel-generated dynamic insight/status strings, add full weekly/yearly/custom period selection outside the current monthly range, and keep polishing chart labels for dense date buckets.
- 2026-05-09: Implemented Full Report deep-dive screen from Home. Files changed: `core/navigation/AppRoute.kt`, `core/navigation/AppNavHost.kt`, Home presentation files (`HomeScreen.kt`, `HomeUiEvent.kt`, `HomeViewModel.kt`), Reports domain/data files, new report usecases `GetReportByWalletUseCase.kt` and `GetReportByDateUseCase.kt`, new Full Report presentation package under `feature/report/presentation/full`, `res/values/strings.xml`, and this memo. Route/navigation: added child destination `full_report`, opened from Home via new `View Full Report` CTA and existing report/more effect; `full_report` is intentionally not included in main bottom routes, so bottom navigation is not drawn. Reports API integration: existing `ReportsApi` was extended for common report query params and new endpoints `GET reports/by-wallet` and `GET reports/by-date`; Full Report uses `reports/overview`, `reports/by-category?type=expense&limit=10&sortOrder=desc`, `reports/by-wallet?type=all&includeHiddenWallets=false`, `reports/by-date?groupBy=day`, and `reports/budget-progress?period=monthly&includeCategoryBudgets=true`. Data mapping: DTOs remain in data layer and map through `ReportMapper` to domain models for overview, category summaries with percent/count, wallet summaries, date points, total/category budgets, warning count, and exceeded state. UI: `FullReportRoute` collects StateFlow/effects; `FullReportScreen` renders premium dark gradient, header/back/refresh, monthly period selector, internal tabs `Overview/Category/Wallet/Trend/Budget`, overview hero, AI insight, simple Compose bar charts, Canvas donut/progress ring, category rows, wallet spending cards, daily breakdown, budget progress/category budget rows, plus loading/empty/error states. Loading/error/empty behavior: initial loading shows skeleton glass cards; if all report calls fail, a full error card with retry appears; if loaded data is all empty/zero, an empty state with Add Transaction CTA appears; partial endpoint failures keep successfully loaded sections. Build validation: `./gradlew :app:compileDebugKotlin --no-daemon --console=plain` passed; `./gradlew :app:assembleDebug --no-daemon --console=plain` passed after stopping a stuck Gradle daemon from an earlier timeout; `git diff --check` passed with CRLF warnings only. QA status: emulator command is not on PATH and `adb devices` returned no connected devices on 2026-05-09, so install/live backend/screenshot QA could not be performed; no screenshots captured for Full Report. Known issues/assumptions: Full Report text is currently English-only in the feature screen; export/share action is represented as refresh because export is not implemented; period selector supports monthly previous/next only; Trend tab uses day grouping only in this pass; Home CTA is added below AI insight and may require scrolling depending on viewport.
- 2026-05-06: Fixed `TimePeriodPickerBottomSheet` height/hidden-footer issue. File changed: `shared/component/timeperiod/TimePeriodPickerBottomSheet.kt` and this memo. Behavior: the sheet now caps itself at 92% screen height, keeps header/tabs/footer fixed, and makes only the picker body/amount hint/selected summary vertically scrollable, so `Clear` and `Apply` remain visible on shorter screens. Validation: `./gradlew :app:compileDebugKotlin` passed and `./gradlew :app:assembleDebug` passed. Device QA: installed debug APK on connected device, opened Home month picker, and confirmed footer is visible; screenshot saved to `docs/codex/screenshots/time_period_picker_fixed.png`.
- 2026-05-06: Integrated Home with real Reports API data. Files changed: new `feature/report` data/domain/usecase stack (`ReportsApi`, remote data source, nullable/flexible DTOs, mapper, repository, overview/by-category/budget-progress usecases), DI bindings in `core/di/NetworkModule.kt` and `RepositoryModule.kt`, Home presentation state/event/effect/ViewModel/screen/components, `GetTransactionsUseCase`, `strings.xml`, plus token-log cleanup in `SessionDataStore.kt`, `AuthMapper.kt`, and HTTP header redaction in `NetworkModule.kt`. Endpoints used: `GET reports/overview?startDate=...&endDate=...`, `GET reports/by-category?startDate=...&endDate=...&type=expense&limit=5`, and `GET reports/budget-progress?startDate=...&endDate=...&period=monthly|weekly&includeCategoryBudgets=true`; base URL came from `local.properties` as `http://192.168.1.154:3000/api/v1`. Home state mapping: `totalIncome` -> Income, `totalExpense` -> Expense, `netBalance` stored in state for period net, wallet API real balances -> Home hero Total Balance using compact formatting for large values, `transactionCount` and `topExpenseCategory` -> simple AI insight text, budget progress -> remaining/progress/warning state. Real data now loaded: reports overview, expense top categories, budget progress, wallets via existing wallet usecase, recent transactions via existing transaction repository with the same selected date range. Remaining placeholders: map preview still has no real location pins; Home AI insight is a truthful local text summary, not an AI/backend insight; no by-wallet report section is rendered because current Home UI has no dedicated by-wallet report section. UI behavior: current month loads on init; Week/Month toggle reloads report/category/budget/transactions with matching ISO ranges; month picker remains month-only; loading/error retry card added; empty wallet/transaction cards replace previous mock lists; Home hero balance layout was adjusted to avoid truncating real large balances. Validation: `./gradlew :app:compileDebugKotlin` passed and `./gradlew :app:assembleDebug` passed after final changes. Device QA: `emulator` binary was unavailable on PATH, but connected Android device `RF8T903BC1F` installed/launched the debug APK successfully. Live backend verification: monthly Reports calls returned `200 OK`; tapping Week triggered weekly `reports/overview`, `reports/by-category`, and `reports/budget-progress` calls returning `200 OK`; no fatal crash appeared in filtered logcat. Screenshot status: loaded monthly screenshot saved to `docs/codex/screenshots/home_reports_loaded.png`; weekly state screenshot saved to `docs/codex/screenshots/home_reports_week.png`; loading/error screenshots were not captured because the live backend responded too quickly and no backend failure was induced. Security note: removed direct token debug logs and redacted `Authorization`, `Cookie`, and `Set-Cookie` in OkHttp logging.

- No known source-code issue has been recorded yet.
- `PROJECT_MEMO.md` was initially empty before this memory bootstrap.
- Existing feature screens still use some compatibility `App*` wrappers; migrate screens incrementally when working on each feature.
- Google auth actions remain placeholders; Google auth SDK integration is not connected yet.
- Forgot password currently emits a route callback but has no destination screen yet.
- Sign Up currently follows the provided reference with full name, email, and password fields only; the previous confirm-password state/event remains in code for future use but is not shown or required by the current UI.
- Register request shape assumes backend accepts `email`, `password`, `username`, `firstName`, and `lastName`. If backend expects a different register payload, update only `RegisterRequestDto` and repository request mapping.
- Startup auto-login currently trusts the saved `accessToken`, then checks wallet existence through `/wallets`; protected calls can now refresh automatically on 401, but startup still does not proactively call `/auth/me`.
- `local.properties` currently points to a LAN IP backend (`http://192.168.1.154:3000/api/v1`). Switch to `10.0.2.2` when testing from the Android Emulator.
- `D:\Logo\ICON_SVG\global.svg` was not imported because it embeds a base64 PNG through an SVG pattern instead of usable vector paths. Replace it with a path-based SVG if a global category icon is needed.
- TimePeriodPicker has not had emulator/device visual QA yet; implementation compiles and includes previews, but exact bottom sheet height/spacing should be checked on target devices.

---

## Next Recommended Task

Implement Wallet Edit UI on top of the updated wallet `type` support, then implement Budget Detail and replace the Add Budget category fallback with the real expense-category API once that contract is confirmed.

---

## Prompt for Next Codex Task

```text
Read AGENTS.md and docs/codex/PROJECT_MEMO.md first. Implement the Money Tracker Ai Compose design system under core/designsystem based on the design-system memory. Create theme tokens and reusable components only; do not refactor feature screens yet unless needed for compile. Preserve existing Gradle android config. Use Material 3, Kotlin, Compose, clean small files, and run ./gradlew :app:compileDebugKotlin if possible. Update docs/codex/PROJECT_MEMO.md after changes.
```

---

## Session Notes

- 2026-05-13: Fixed Hilt ViewModel crash after language/locale work. Crash: `IllegalStateException: Expected an activity context for creating a HiltViewModelFactory but instead found: android.app.ContextImpl`, reported through `MoneyTrackerAiApp -> AppNavHost` while creating Hilt ViewModels. Root cause: `MoneyTrackerAiApp` wrapped the whole app, including `AppNavHost`, in `CompositionLocalProvider(LocalContext provides localizedContext)` where `localizedContext` came from `createConfigurationContext`; that context is a plain `ContextImpl`, so route/root `hiltViewModel()` calls no longer saw the `@AndroidEntryPoint` Activity context. Files changed: `app/src/main/java/com/example/moneytrackerai/app/MoneyTrackerAiApp.kt`, `app/src/main/java/com/example/moneytrackerai/core/locale/AppLocaleManager.kt`, and this memo. Fix: removed the `LocalContext`/`LocalConfiguration` override around navigation, kept `LocalContext.current` as the Activity context, and changed `AppLocaleManager.applyLanguage()` to apply AppCompat locales plus update Activity/application resources directly. `MainActivity` already had `@AndroidEntryPoint` and uses `setContent { MoneyTrackerAiApp() }`; no Gradle Android config changes were made. Validation: `./gradlew :app:compileDebugKotlin --console=plain` passed; `./gradlew :app:assembleDebug --console=plain` passed; `git diff --check` passed with CRLF conversion warnings only. Runtime QA: installed `app-debug.apk` on connected device `adb-RF8T903BC1F-PcdmfT._adb-tls-connect._tcp`, launched `com.example.moneytrackerai/.app.MainActivity`, checked logcat for `FATAL EXCEPTION`, `Expected an activity context`, and `HiltViewModelFactory`; none were present after launch, and `dumpsys window` showed `MainActivity` as the focused app. Manual QA still recommended for full language picker navigation and EN/VI switching flows.

- 2026-05-13: Implemented full app language selection and runtime switching. Files changed for this task: `core/model/AppLanguage.kt`, `core/datastore/AppPreferencesDataStore.kt`, `core/locale/AppLocaleManager.kt`, `app/AppSettingsViewModel.kt`, `app/MoneyTrackerAiApp.kt`, `core/navigation/AppRoute.kt`, `AppNavHost.kt`, `AppStartUiState.kt`, `AppStartViewModel.kt`, `feature/splash/presentation/SplashRoute.kt`, new `feature/settings` domain/data/usecase files, new `feature/settings/presentation/language/*`, Profile language files, `shared/component/UiMessage.kt`, `res/values/strings.xml`, `res/values-vi/strings.xml`, and this memo. Behavior: app settings now persist `selected_language_code` and `has_selected_language` in DataStore with English fallback and invalid-code handling; first startup goes `Splash -> LanguageSelection` when `hasSelectedLanguage=false`, blocks back bypass on the language screen, saves the selected language, then returns to Splash so the existing auth/session/first-wallet flow continues unchanged. Locale strategy: `MoneyTrackerAiApp` observes app settings through Hilt, applies `AppLocaleManager` using AppCompat locales plus a localized Compose `LocalContext`/`LocalConfiguration`, so `stringResource` and context string lookups in the composed tree update when Profile changes language without clearing auth/session. Profile language picker now reuses the same app language setting, shows current language, applies changes to DataStore, updates the chip, and closes with a localized success notification. Strings added/updated: first-launch language title/subtitle/options/error/logo description and the Profile language success message in English and Vietnamese. Validation: first compile attempt timed out at 120s with no result; reran `./gradlew :app:compileDebugKotlin --console=plain` and it passed; `./gradlew :app:assembleDebug --console=plain` passed; `git diff --check` passed with CRLF conversion warnings only. Emulator QA: `adb` was not on PATH; an escalated SDK/adb check ran successfully but `adb devices` returned no connected devices, so runtime emulator/device QA was not performed and should not be claimed. Known issues/TODOs: only touched/new screens were localized in this task; existing hardcoded/static labels in older ViewModel UI state such as Profile defaults and some period/date display helpers remain a localization TODO. Next: run manual QA on a device/emulator with clear app data, verify first-launch language selection, Profile EN/VI switching, process restart persistence, and logged-in session retention.

- 2026-04-27: Bootstrapped project memory for Android app. Added architecture rules, design system memory, package structure, validation commands, and next recommended task. Files to add/update: `AGENTS.md`, `docs/codex/PROJECT_MEMO.md`. Commands run: not run yet. Next: implement `core/designsystem`.
- 2026-04-27: Implemented the Money Tracker Ai Compose design system. Files changed: `app/src/main/java/com/example/moneytrackerai/core/designsystem/MtColors.kt`, `MtTypography.kt`, `MtShapes.kt`, `MtSpacing.kt`, `MtGradient.kt`, `MtTheme.kt`, `component/MtButton.kt`, `MtTextField.kt`, `MtCard.kt`, `MtChip.kt`, `MtTransactionRow.kt`, `MtWalletCard.kt`, `MtInsightCard.kt`, `MtState.kt`, compatibility files under `core/designsystem/theme` and `core/designsystem/component/App*.kt`, and `app/MoneyTrackerAiApp.kt`. Commands run: `./gradlew :app:compileDebugKotlin`. Result: passed. Known issues: current feature screens are not fully migrated and still use compatibility wrappers. Next: polish splash/login with brand assets and `Mt*` components.
- 2026-04-27: Implemented polished Sign In and Sign Up UI from provided references. Files changed: `feature/auth/presentation/signin/*`, `feature/auth/presentation/signup/*`, `feature/auth/presentation/component/AuthHeader.kt`, `AuthPasswordTextField.kt`, `AuthDivider.kt`, `GoogleAuthButton.kt`, `AuthBottomSwitchText.kt`, `AuthScreenBackground.kt`, `AuthFieldLabel.kt`, `core/navigation/AppRoute.kt`, `core/navigation/AppNavHost.kt`, `core/designsystem/component/MtTextField.kt`, `core/designsystem/component/MtButton.kt`. UI/assets used: `img_logo.webp` for auth header and existing `ic_google.webp` for Google auth button. Commands run: `./gradlew :app:compileDebugKotlin`. Result: passed. Known issues: submit/Google/forgot-password are placeholder effects only. Next: connect auth backend or add forgot-password screen.
- 2026-04-27: Created shared Nimbus Sans typography system. Files changed: `core/designsystem/MtFontFamily.kt`, `core/designsystem/MtTypography.kt`, `core/designsystem/MtTheme.kt`, `core/designsystem/theme/Type.kt`, `docs/codex/PROJECT_MEMO.md`. Font files used: `res/font/font_nimbussan_light.otf`, `font_nimbussan_regular.otf`, `font_nimbussan_bold.otf`. Theme wiring: `MtTheme` now uses `MoneyTrackerMaterialTypography`; `MtTypography.*` remains as compatibility access to the same tokens. Commands run: `./gradlew :app:compileDebugKotlin`. Result: passed. Known issues: none for typography. Next: use typography tokens while integrating/polishing auth and future screens.
- 2026-04-27: Applied the new Nimbus Sans typography tokens to Sign In/Sign Up UI and auth components. Files changed: `feature/auth/presentation/signin/SignInScreen.kt`, `feature/auth/presentation/signup/SignUpScreen.kt`, `feature/auth/presentation/component/AuthBottomSwitchText.kt`, `AuthFieldLabel.kt`, `AuthDivider.kt`, `AuthPasswordTextField.kt`, `GoogleAuthButton.kt`, `core/designsystem/component/MtButton.kt`, `core/designsystem/component/MtTextField.kt`, `docs/codex/PROJECT_MEMO.md`. Commands run: `./gradlew :app:compileDebugKotlin`. Result: passed. Known issues: auth actions remain placeholders. Next: add forgot-password screen or connect auth backend.
- 2026-04-27: Revised Sign In/Sign Up to more closely match the provided `SignIn.png` and `SignUp.png` references. Files changed: `feature/auth/presentation/signin/SignInScreen.kt`, `feature/auth/presentation/signup/SignUpScreen.kt`, `feature/auth/presentation/signup/SignUpViewModel.kt`, `feature/auth/presentation/component/AuthHeader.kt`, `AuthIcon.kt`, `AuthPasswordTextField.kt`, `AuthScreenBackground.kt`, `core/designsystem/component/MtTextField.kt`, drawable icons `ic_auth_mail.xml`, `ic_auth_lock.xml`, `ic_auth_person.xml`, `ic_auth_eye.xml`, `ic_auth_eye_off.xml`, `docs/codex/PROJECT_MEMO.md`. Commands run: `./gradlew :app:compileDebugKotlin`. Result: passed. Known issues: auth actions remain placeholders; Sign Up confirm-password is not shown to match the current reference. Next: visual QA on device/emulator, then connect auth backend or add forgot-password screen.
- 2026-04-28: Fixed global text vertical alignment issue caused by Nimbus Sans metrics plus inconsistent text style configuration. Files changed: `core/designsystem/MtTypography.kt`, `core/designsystem/component/MtTextField.kt`, `feature/auth/presentation/component/GoogleAuthButton.kt`, `docs/codex/PROJECT_MEMO.md`. Commands run: `./gradlew :app:compileDebugKotlin` first failed in sandbox because Gradle could not create wrapper lock files under `C:\Users\CodexSandboxOffline\.gradle`; reran with approval and it passed. Result: passed. Next: visually verify Sign In/Sign Up on emulator/device.
- 2026-04-28: Implemented real Sign In / Sign Up auth integration. Files changed: `app/build.gradle.kts`, `gradle/libs.versions.toml`, `core/network/*`, `core/datastore/*`, `core/navigation/AppNavHost.kt`, `core/navigation/AppStartUiState.kt`, `core/navigation/AppStartViewModel.kt`, `feature/auth/domain/model/*`, `feature/auth/domain/repository/AuthRepository.kt`, `feature/auth/domain/usecase/*`, `feature/auth/data/remote/*`, `feature/auth/data/remote/dto/*`, `feature/auth/data/mapper/AuthMapper.kt`, `feature/auth/data/repository/AuthRepositoryImpl.kt`, `feature/auth/presentation/signin/*`, `feature/auth/presentation/signup/*`, `docs/codex/PROJECT_MEMO.md`. Base URL key: `API_BASE_URL` in `local.properties`; example `API_BASE_URL=http://10.0.2.2:3000/api/v1/`. Session behavior: login/register saves tokens and user fields to DataStore; startup routes to Home when an access token exists. Commands run: `./gradlew :app:compileDebugKotlin` first failed in sandbox because Gradle could not create wrapper lock files under `C:\Users\CodexSandboxOffline\.gradle`; reran with approval and it passed. Result: passed. Known assumptions: register payload uses `username`, `firstName`, `lastName`; startup does not verify token with `/auth/me` yet. Next: test against the NestJS backend and add refresh-token/logout flows.
- 2026-04-28: Reviewed and cleaned the Splash screen implementation. Files changed: `feature/splash/presentation/SplashRoute.kt`, `feature/splash/presentation/SplashScreen.kt`, `docs/codex/PROJECT_MEMO.md`. Notes: route now waits for a 2.5s minimum splash duration and navigates once when `AppStartUiState` resolves; screen uses design-system tokens, safe-area padding, `BuildConfig.VERSION_NAME`, and split loading animation composable. Commands run: `./gradlew :app:compileDebugKotlin` first timed out after 122s with no compile result; reran `./gradlew :app:compileDebugKotlin --console=plain`. Result: passed. Next: visual QA splash on emulator/device and verify the auth-gated transition timing.
- 2026-04-28: Fixed authentication error handling. Root cause: auth Retrofit methods returned DTOs directly, so failed HTTP responses became `HttpException`; the previous mapper treated broad `IOException` as network and discarded 401 backend messages because `Unauthorized` had no message field. Files changed: `core/common/result/AppError.kt`, `ErrorMapper.kt`, `ServerErrorDto.kt`, `core/network/SafeApiCall.kt`, `NetworkDebugLogger.kt`, `RetrofitFactory.kt`, `feature/auth/data/remote/AuthApi.kt`, `AuthRemoteDataSource.kt`, `feature/auth/presentation/signin/SignInViewModel.kt`, `SignInScreen.kt`, `feature/auth/presentation/signup/SignUpViewModel.kt`, `SignUpScreen.kt`, `feature/auth/presentation/login/LoginViewModel.kt`, `shared/component/InlineErrorBanner.kt`, `app/src/debug/AndroidManifest.xml`, `app/src/test/java/com/example/moneytrackerai/core/common/result/ErrorMapperTest.kt`. Design: Retrofit auth APIs now return `Response<T>`; `safeApiCall` handles success/empty body/HTTP error centrally, reads `errorBody()` once, parses flexible `message`/`error`/`details`, maps 400/409/422 to validation, 401 to unauthorized with backend message, 403/404/500+ separately, and logs sanitized debug-only HTTP error details without tokens/passwords. UI: Sign In/Sign Up use a shared animated `InlineErrorBanner` and `MtPrimaryButton` loading state. Base URL notes: `BuildConfig.API_BASE_URL` is used and normalized with trailing `/`; current local URL is LAN HTTP, debug cleartext is enabled only in `src/debug`; emulator should use `10.0.2.2`. Commands run: `./gradlew :app:compileDebugKotlin --console=plain` passed; `./gradlew test --console=plain` first failed because Windows locked `app/build/.../R.jar`; ran `./gradlew --stop`, then `./gradlew :app:testDebugUnitTest --console=plain` passed and reran `./gradlew test --console=plain` passed. Next: test invalid login against backend and confirm exact register/conflict validation response shape.
- 2026-04-28: Updated login request contract to send `{ "identifier": "...", "password": "...", "deviceId": "..." }`. Files changed: `feature/auth/data/remote/dto/LoginRequestDto.kt`, `feature/auth/data/repository/AuthRepositoryImpl.kt`, `feature/auth/domain/repository/AuthRepository.kt`, `feature/auth/domain/usecase/LoginUseCase.kt`, `core/device/DeviceIdProvider.kt`, `core/device/AndroidDeviceIdProvider.kt`, `core/di/DeviceModule.kt`, `docs/codex/PROJECT_MEMO.md`. Notes: Sign In email input is passed as backend `identifier`; Android `deviceId` is read via `Settings.Secure.ANDROID_ID` in core and injected into the data repository, so UI/ViewModel do not know DTO details. Commands run: `./gradlew :app:compileDebugKotlin --console=plain`. Result: passed. Next: test real login against backend using an email identifier and confirm whether the backend also accepts username/phone identifiers.
- 2026-04-28: Added multilingual/localization support for English and Vietnamese. Files changed: `res/values/strings.xml`, `res/values-vi/strings.xml`, auth Sign In/Sign Up/Login screens and ViewModels, auth UI components, splash screen, home placeholder, design-system state/wallet/error components, shared `InlineErrorBanner`, new shared `UiMessage.kt` and `AppErrorMessage.kt`, core `AppError.kt` / `ErrorMapper.kt`, and `ErrorMapperTest.kt`. Resource groups added: common actions, auth labels/placeholders/buttons/errors, app/server error fallbacks, dashboard/wallet/transaction/category/budget/report/bill scan labels, and accessibility content descriptions. Error localization approach: ViewModels emit `UiMessage` keys for local validation/static effects and `AppError` for backend/network failures; Compose maps those to localized strings, while backend-provided messages/details remain dynamic and are displayed as-is. Commands run: `./gradlew :app:compileDebugKotlin --console=plain`, `./gradlew lint --console=plain`. Result: both passed. Known issues: Google auth and forgot-password flows remain placeholders; server messages are intentionally not translated. Next: switch device locale to Vietnamese and visually verify auth/splash text wrapping on emulator/device.
- 2026-04-28: Integrated category SVG icons for category UI. Files changed: `app/src/main/res/drawable/ic_category_*.xml`, `core/model/Category.kt`, `core/model/CategoryIcon.kt`, `shared/component/CategoryIconView.kt`, `feature/category/presentation/component/CategoryIconPicker.kt`, `CategoryIconChip.kt`, `core/designsystem/component/MtTransactionRow.kt`, `res/values/strings.xml`, `res/values-vi/strings.xml`, `docs/codex/PROJECT_MEMO.md`. Design: icon keys are stable strings in `CategoryIcon`; UI maps keys to local vector drawables and localized content descriptions; `CategoryIconView` uses design-system colors with selected-state animation. SVG notes: 49 usable SVGs imported; `global.svg` skipped because it is pattern/base64 image data, not path-based vector content. Commands run: `./gradlew :app:compileDebugKotlin --console=plain` first failed on `currentColor` in `other_expense` and `other_income` vectors, then passed after replacing with tintable white. Next: connect category add/edit screens to `CategoryIconPicker` and persist/send `iconKey`.
- 2026-04-28: Implemented reusable global in-app notification banners. Files changed: `core/common/notification/AppNotification.kt`, `AppNotificationType.kt`, `AppNotificationController.kt`, `AppNotificationViewModel.kt`, `shared/component/AppNotificationBanner.kt`, `AppNotificationHost.kt`, `app/MoneyTrackerAiApp.kt`, `core/navigation/AppNavHost.kt`, `feature/auth/presentation/signin/SignInRoute.kt`, `feature/auth/presentation/signup/SignUpRoute.kt`, `core/designsystem/MtColors.kt`, notification vector drawables, `res/values/strings.xml`, `res/values-vi/strings.xml`, and `docs/codex/PROJECT_MEMO.md`. Design: host is composed once at root; notifications use Hilt singleton flow, dark card surface, design-system typography/spacing, success/error/warning/info accents, slide-in from right plus fade-in, slide-out/fade-out, manual close, and default 2500ms auto dismiss. Login success integration: Sign In success emits `NavigateHome`, `AppNavHost` shows localized `notification_login_success`, then navigates home so the root host keeps the banner visible. Commands run: `./gradlew :app:compileDebugKotlin --console=plain`. Result: passed. Next: use global notifications for save/delete/sync flows and keep form validation errors inline unless duplication is intentional.
- 2026-04-28: Implemented Add Wallet screen and first-wallet-required flow. Files changed: `feature/wallet/domain/model/*`, `feature/wallet/domain/repository/WalletRepository.kt`, `feature/wallet/domain/usecase/*`, `feature/wallet/data/remote/*`, `feature/wallet/data/remote/dto/*`, `feature/wallet/data/mapper/WalletMapper.kt`, `feature/wallet/data/repository/WalletRepositoryImpl.kt`, `feature/wallet/presentation/add/*`, `feature/wallet/presentation/component/*`, wallet vector drawables, `core/di/NetworkModule.kt`, `core/di/RepositoryModule.kt`, `core/navigation/AppRoute.kt`, `AppNavHost.kt`, `AppStartUiState.kt`, `AppStartViewModel.kt`, auth Sign In/Sign Up routes/ViewModels/effects, `shared/component/InlineErrorBanner.kt`, `shared/component/UiMessage.kt`, `core/common/result/ServerErrorDto.kt`, `res/values/strings.xml`, `res/values-vi/strings.xml`, and `docs/codex/PROJECT_MEMO.md`. Design/API: `GET /wallets?page=1&limit=1` checks setup; `POST /wallets` creates `{ name, icon, description, balance, currencyCode, isDefault, isExcludedFromReport }`; UI stores wallet icon/color as stable keys and maps to local drawables/colors. Validation: wallet name required; initial balance required, numeric, and non-negative; server errors stay inline through centralized `AppError` localization and backend messages remain dynamic. Commands run: `./gradlew :app:compileDebugKotlin --console=plain` passed; `./gradlew test --console=plain` initially failed because `ErrorMapperTest` expected 400 message arrays in validation details, then passed after `ServerErrorDto` preserved array messages as details. Known assumptions: backend wallet list/create response is parsed flexibly from direct/root/data/items/wallets JSON; no visual device QA has been run yet. Next: run the flow against the live server and then build wallet list/detail.
- 2026-04-29: Implemented automatic refresh token mechanism. Files changed: `core/datastore/SessionDataStore.kt`, `core/network/AuthInterceptor.kt`, `TokenProvider.kt`, `TokenRefresher.kt`, `TokenAuthenticator.kt`, `core/common/auth/AuthSessionExpiredNotifier.kt`, `AuthSessionExpiredViewModel.kt`, `core/di/NetworkModule.kt`, `NetworkBindingModule.kt`, `core/navigation/AppNavHost.kt`, `feature/auth/data/remote/AuthRefreshApi.kt`, `AuthTokenRefresher.kt`, `feature/auth/data/remote/dto/RefreshTokenRequestDto.kt`, `feature/auth/data/mapper/AuthMapper.kt`, `res/values/strings.xml`, `res/values-vi/strings.xml`, and `docs/codex/PROJECT_MEMO.md`. Endpoint assumption: `POST auth/refresh` with `{ refreshToken }` returns `AuthResponseDto` containing `accessToken`, optional/rotated `refreshToken`, and optional `user`. Behavior: protected 401 responses refresh synchronously via a public client, save new tokens/session, retry the original request once, serialize concurrent refresh attempts, avoid auth endpoints, and clear session plus navigate to Sign In only when refresh token is rejected or refresh response is unusable. Security: removed an existing token debug log; no Authorization headers/tokens are logged. Commands run: `./gradlew :app:compileDebugKotlin --console=plain`, `./gradlew test --console=plain`. Result: both passed. Known assumptions: refresh network/server outages leave the session intact and let the original request surface its error; manual live-backend verification is still needed. Next: force expired access/refresh tokens against the live API and verify retry/logout UX.
- 2026-04-29: Implemented premium custom bottom navigation bar from the provided reference. Files changed: `shared/component/CoinyBottomNavigationBar.kt`, vector drawables `ic_nav_home.xml`, `ic_nav_wallet.xml`, `ic_nav_activity.xml`, `ic_nav_profile.xml`, `ic_nav_ai_chat.xml`, `app/MoneyTrackerAiApp.kt`, `core/navigation/AppRoute.kt`, `core/navigation/AppNavHost.kt`, `res/values/strings.xml`, `res/values-vi/strings.xml`, and `docs/codex/PROJECT_MEMO.md`. Routes/tabs: `home`, `wallet`, `transactions`, `profile`; center action: `ai_chat`. Behavior: root overlay bottom bar appears only on main tab destinations, tab clicks use singleTop/saveState/restoreState, AI Chat opens full-screen without the bar, selected tab shows a pink/purple glowing indicator, icons animate color/alpha, center button has press scale and purple/pink gradient. Commands run: `./gradlew :app:compileDebugKotlin --console=plain`, `./gradlew test --console=plain`. Result: both passed. Known issues: Wallet/Transactions/Profile/AI Chat are placeholder routes until their feature screens are implemented; visual device QA is still needed. Note: unrelated font worktree changes (`MtFontFamily.kt`, `font_*.OTF`) were present and left untouched. Next: verify bottom bar spacing on emulator/device and wire real main feature screens.
- 2026-04-29: Implemented the Home tab dashboard UI from the provided reference without modifying the existing bottom navigation bar. Files changed: `feature/home/presentation/HomeRoute.kt`, `HomeScreen.kt`, `HomeViewModel.kt`, `HomeUiState.kt`, `HomeUiEvent.kt`, `HomeUiEffect.kt`, Home components under `feature/home/presentation/component/`, vector drawables `ic_home_bell.xml`, `ic_home_send.xml`, `ic_home_receive.xml`, `ic_home_scan_bill.xml`, `ic_home_more.xml`, `core/navigation/AppNavHost.kt`, `res/values/strings.xml`, and `res/values-vi/strings.xml`. Design: premium purple gradient background, avatar/header, notification button, total balance card with Week/Month UI, quick actions, horizontal wallet cards, AI insight card, animated monthly budget progress, recent transaction rows using category icons, and compact spending location map preview. State/API: mock `HomeUiState` only; no backend calls added. Navigation: Home route exposes callbacks; Wallet/Transactions/AI Chat navigate to existing routes, while notifications/reports/detail/map/scan-bill remain no-op until those routes exist. Commands run: `./gradlew :app:compileDebugKotlin --console=plain`, `./gradlew test --console=plain`. Result: both passed. Known issues: no screenshot/emulator visual QA run yet; Home data is static mock data. Next: connect Home to real dashboard/wallet/transaction APIs and add missing destination routes for notifications, bill scan, reports, transaction detail, and map.
- 2026-04-29: Implemented the standalone premium Wallets List screen from the provided reference. Files changed: `feature/wallet/presentation/WalletListRoute.kt`, `WalletListScreen.kt`, `WalletListViewModel.kt`, `WalletListUiState.kt`, `WalletListUiEvent.kt`, `WalletListUiEffect.kt`, `WalletDetailRoute.kt`, wallet list components under `feature/wallet/presentation/component/`, `res/drawable/ic_wallet_add.xml`, `core/navigation/AppRoute.kt`, `core/navigation/AppNavHost.kt`, `res/values/strings.xml`, `res/values-vi/strings.xml`, and `docs/codex/PROJECT_MEMO.md`. Architecture: `WalletListViewModel` loads real wallets via `GetWalletsUseCase`; DTOs remain in data layer. Behavior: total balance sums only wallets not marked `isExcludedFromReport`; excluded wallets remain visible with an `Excluded` badge and are counted in the localized hidden-wallet note; default wallets show a `Default` badge. Navigation: `wallet_list` is a dedicated route not included in bottom-bar routes; Home "See all" opens it; add button opens Add Wallet; card click navigates to `wallet_detail/{walletId}`. Motion: screen/content fade-slide, card stagger enter, press scale on wallet cards, loading skeleton pulse, and route fade/slide transitions for wallet list/detail. Commands run: `./gradlew :app:compileDebugKotlin --console=plain`, `./gradlew test --console=plain`. Result: both passed. Known issues: Wallet Detail is a minimal placeholder, no device screenshot QA has been run yet, and total balance currently assumes wallets share one currency because exchange-rate conversion is not implemented. Next: implement full Wallet Detail and decide whether the bottom Wallet tab should remain a placeholder tab root or open this standalone list.
- 2026-04-30: Implemented reusable premium `TimePeriodPickerBottomSheet` as a Material 3 `ModalBottomSheet` under `shared/component/timeperiod`, based on the attached dark Banani-style reference. Files changed: `shared/component/timeperiod/TimePeriodPickerBottomSheet.kt`, `TimePeriodPickerMode.kt`, `TimePeriodPickerResult.kt`, `TimePeriodPickerState.kt`, `DateRangeCalendar.kt`, `MonthGrid.kt`, `YearGrid.kt`, `TimePeriodPickerHeader.kt`, `TimePeriodPickerTabs.kt`, `TimePeriodPickerFooter.kt`, `TimePeriodAmountHint.kt`, plus `res/values/strings.xml`, `res/values-vi/strings.xml`, and this memo. Public API: `TimePeriodPickerBottomSheet(visible, mode, initialSelection = null, onDismissRequest, onApply, onClear, modifier)`. Supported modes: DateRange with Day/Month/Year tabs and Month with Month/Year tabs. DateRange behavior: tapping a day starts a single-day selection (`startDate == endDate`), a second different day creates a sorted custom range, and a later tap starts a new range; Month/Year tabs navigate the visible calendar month/year only. Month behavior: Month tab selects one month, Year tab changes year, and Apply returns `TimePeriodPickerResult.Month`. Design notes: dark rounded full-width sheet, drag handle, close button, segmented animated tabs, calendar range highlights, month/year cards, UI-only Show amounts toggle with mock green/pink hints, selected summary pill, Clear/Apply footer, tab `AnimatedContent`, selected-state color animations, and press-scale feedback. Implementation note: because the app has `minSdk = 24` and no `java.time` desugaring configured, the picker uses a lightweight public `TimePeriodDate` model instead of `LocalDate` to avoid changing protected Gradle config. Integration note: Home/Dashboard can omit `initialSelection` to default to the current date/month, or pass either `TimePeriodSelection.DateRange(...)` or `TimePeriodSelection.Month(...)`; update local/Home UI state from `onApply` and dismiss the sheet. Commands run: `./gradlew :app:compileDebugKotlin --console=plain`. Result: passed after removing unsupported Material3 `Surface(role = ...)` parameters. Known issues: no emulator screenshot/device visual QA yet; amount hints are intentionally mock/UI-only until dashboard analytics data exists. Next: wire picker into Home/Dashboard time filter chips and replace mock amount hints with real aggregate data when reports APIs are available.
- 2026-04-30: Wired the Home total balance month chip to `TimePeriodPickerBottomSheet` in Month mode and made the picker default to the current date/month when no initial selection is supplied. Files changed: `feature/home/presentation/HomeScreen.kt`, `HomeViewModel.kt`, `HomeUiState.kt`, `HomeUiEvent.kt`, `shared/component/timeperiod/TimePeriodPickerBottomSheet.kt`, `TimePeriodPickerState.kt`, and `docs/codex/PROJECT_MEMO.md`. Behavior: clicking the `monthLabel` chip in `TotalBalanceCard` now opens the month picker; Apply updates `selectedMonthYear`, `selectedMonth`, and `monthLabel`; Clear resets Home to the current month and closes the sheet; Dismiss closes without applying. Architecture: bottom sheet visibility and selected month live in `HomeUiState`, with actions flowing through `HomeUiEvent`; the composable does not own local dialog state. Commands run: `./gradlew :app:compileDebugKotlin --console=plain`. Result: passed. Known issues: Home totals are still mock data and do not recalculate for the selected month yet. Next: connect Home month filter to real dashboard aggregates once APIs are available.
- 2026-04-30: Added OkHttp HTTP logging for debug builds. Files changed: `core/network/SafeHttpLogger.kt`, `core/di/NetworkModule.kt`, `app/build.gradle.kts`, and `docs/codex/PROJECT_MEMO.md`. Behavior: `HttpLoggingInterceptor` is attached to both the authenticated OkHttp client and the public refresh-token OkHttp client; debug builds use `Level.BODY`, release builds use `Level.NONE`. Safety: Authorization/Cookie headers are redacted through interceptor APIs, and `SafeHttpLogger` redacts sensitive body/query values such as password/accessToken/refreshToken/token before logging to tag `MoneyTrackerHttp`. Dependency note: logging-interceptor was pinned to `4.12.0` to match the existing OkHttp version and avoid Kotlin metadata incompatibility from `5.3.2`. Commands run: `./gradlew :app:compileDebugKotlin --console=plain`. Result: first failed with Kotlin metadata incompatibility from logging-interceptor `5.3.2`, then passed after pinning `4.12.0`. Next: use Logcat filter `MoneyTrackerHttp` while testing API calls.
- 2026-04-30: Implemented the Budget tab UI and real budget API integration under `feature/budget_report` using the attached premium Budget reference. Files changed: Budget domain models/repository/usecases, DTOs/Retrofit API/remote data source/mapper/repository implementation, `BudgetRoute`, `BudgetScreen`, `BudgetViewModel`, Budget presentation components, `core/di/NetworkModule.kt`, `core/di/RepositoryModule.kt`, `core/navigation/AppNavHost.kt`, and localized strings in `res/values` and `res/values-vi`. API endpoints integrated: `GET budgets/summary`, `GET budgets`, `GET budgets/{id}`, `POST budgets`, `PATCH budgets/{id}`, and `DELETE budgets/{id}`. Behavior: Budget tab defaults to the current month, computes UTC monthly start/end query strings, primarily loads `GET /budgets/summary?period=monthly&startDate=...&endDate=...&includeCategoryBudgets=true`, maps money strings to `BigDecimal`, formats runtime display from `currencyCode`, shows total remaining/spent/warnings, first exceeded budget alert, category budget status (`ON TRACK`, `NEAR LIMIT`, `OVER BUDGET`), clamped progress drawing with actual over-100 percent text, and empty/loading/error states. UI notes: soft purple gradient screen, header actions, period selector, glass summary card with animated ring, stats cards, alert card, category cards, create-budget card, `AnimatedContent`, `AnimatedVisibility`, progress animations, card enter motion, and press-scale feedback. Navigation note: the screen is rendered on the existing third bottom-tab route (`AppRoute.Transactions.route`) so the bottom navigation component was not recreated or modified; add/detail/notification/period-picker callbacks are exposed but currently no-op because those destination screens/routes are not implemented yet. Commands run: `./gradlew :app:compileDebugKotlin --console=plain`. Result: first failed due a mapper helper typo and missing `dp` imports, then passed after fixes. Known issues: no live-backend response verification or emulator screenshot QA yet; bottom tab route constant is still named `Transactions` even though the third tab now shows Budget content. Next: implement Add Budget/Budget Detail and wire the Budget period chip to the reusable TimePeriod picker.
- 2026-04-30: Implemented the standalone Add Budget screen from the attached purple glassmorphism reference and wired it from the Budget tab create/add actions. Files changed: `feature/budget_report/presentation/add/AddBudgetRoute.kt`, `AddBudgetScreen.kt`, `AddBudgetViewModel.kt`, `AddBudgetUiState.kt`, `AddBudgetUiEvent.kt`, `AddBudgetUiEffect.kt`, `core/navigation/AppRoute.kt`, `core/navigation/AppNavHost.kt`, `shared/component/UiMessage.kt`, `res/values/strings.xml`, `res/values-vi/strings.xml`, and this memo. API integration: `AddBudgetViewModel` calls `CreateBudgetUseCase` -> `BudgetRepository` -> `POST budgets`; request payload sends `name`, money `amount` as string via existing DTO serialization, `currencyCode`, lowercase `period`, ISO `startDate`, ISO `endDate`, and `categoryId` (`null` for total budget, selected category id for category budget). UI behavior: standalone `add_budget` route is not a main tab route, so the existing bottom navigation is not shown; header/back/AI action, live preview card, Total vs Category segmented scope, helper info card, form card, amount/currency controls, category picker bottom sheet, period chips, selected period card, AI suggestion card, inline server/validation errors, and Cancel/Create actions are implemented. Period mapping: monthly uses first/last day of selected `BudgetPeriod`; yearly uses Jan 1 to Dec 31 of selected year; weekly uses the selected date range from `TimePeriodPickerBottomSheet` DateRange mode; monthly/yearly Change uses the picker Month mode. Validation: name required, amount required and greater than zero, currency required, category required only for category budgets; backend overlap errors remain visible through centralized `AppError` handling. Motion: screen sections fade/slide in, preview animates content size, amount crossfades, category selector uses `AnimatedVisibility`, picker/sheet transitions are reused, cards/buttons use lightweight press/selection animations. Commands run: `./gradlew :app:compileDebugKotlin --console=plain`. Result: first failed on a smart-cast getter and a missing comma after a `Modifier` chain, then passed after fixes. Known issues: there is no confirmed Category API in the Android source or docs yet, so the category picker currently uses a temporary local expense-category fallback with icon keys; category-budget create may be rejected by the backend if it requires real UUID category IDs. No emulator screenshot QA or live-backend create test has been run yet. Next: implement/confirm real expense category loading, then build Budget Detail and verify create/refresh behavior against the backend.
- 2026-04-30: Updated the Wallet module to use the backend wallet `type` field. Files changed: `feature/wallet/data/remote/dto/WalletResponseDto.kt`, `CreateWalletRequestDto.kt`, new `UpdateWalletRequestDto.kt`, `WalletApi.kt`, `WalletRemoteDataSource.kt`, `WalletMapper.kt`, `WalletRepositoryImpl.kt`, `domain/model/Wallet.kt`, `domain/repository/WalletRepository.kt`, `CreateWalletUseCase.kt`, new `UpdateWalletUseCase.kt`, `AddWalletViewModel.kt`, `WalletListViewModel.kt`, `WalletListUiState.kt`, `WalletUiMappers.kt`, `WalletPreviewCard.kt`, `WalletListContent.kt`, and this memo. Behavior: wallet responses now read `dto.type` and map it through `WalletType.fromKey(dto.type)`, with unknown or missing values falling back to `WalletType.Cash`; UI receives a domain `WalletType` rather than the backend string. Create wallet now sends the selected type as `type = selectedType.key` while preserving the existing `icon` field for compatibility. Update wallet support was added through `PATCH wallets/{id}` and `UpdateWalletUseCase`; update requests send `type = walletType.key` when provided. Add Wallet already had a `WalletTypeSelector`; that selection now drives the backend payload and the preview card type/icon. Wallet List cards now render the icon and label from `WalletType` instead of trusting the backend icon string directly. Commands run: `./gradlew :app:compileDebugKotlin --console=plain`. Result: first run failed with a KSP incremental internal `NoSuchFileException` for `app/build/generated/ksp/debug/java`; immediate rerun passed. Known issues: there is still no full Edit Wallet screen, so only the update API/usecase/request path is ready for future edit UI wiring. Next: implement Wallet Edit screen using `UpdateWalletUseCase` and verify live wallet responses include one of `cash`, `bank_account`, `e_wallet`, `savings`, or `credit_card`.
- 2026-05-01: Implemented the standalone Wallet Detail screen from the attached premium purple glassmorphism reference. Files changed: `feature/wallet/presentation/detail/WalletDetailRoute.kt`, `WalletDetailScreen.kt`, `WalletDetailViewModel.kt`, `WalletDetailUiState.kt`, `WalletDetailUiEvent.kt`, `WalletDetailUiEffect.kt`, `feature/wallet/presentation/component/WalletDetailComponents.kt`, wrapper `feature/wallet/presentation/WalletDetailRoute.kt`, wallet repository/API/data source updates, new `GetWalletDetailUseCase.kt`, new `DeleteWalletUseCase.kt`, `core/navigation/AppNavHost.kt`, `shared/component/UiMessage.kt`, and localized strings in `res/values` and `res/values-vi`. Data flow: `WalletDetailViewModel` loads `walletId` from `SavedStateHandle`, calls `GetWalletDetailUseCase` -> `WalletRepository.getWallet(id)` -> `WalletRemoteDataSource` -> `GET wallets/{id}`, maps the domain wallet into `WalletUiModel`, and renders wallet name, formatted balance, currency, `WalletType` label/icon, masked value, theme color, default badge, and excluded/report status. Delete behavior: delete opens a Material 3 confirmation bottom sheet, blocks default-wallet deletion client-side with a localized error, and otherwise calls `DeleteWalletUseCase` -> `DELETE wallets/{id}`; success shows the global notification and navigates back. UI notes: no bottom navigation is included; the route is outside main tab destinations. Screen includes gradient background, header with back/edit, hero wallet card, stats row, quick actions, AI insight card, recent transactions, wallet information card, Edit Wallet CTA, Delete Wallet action, loading skeleton, error retry card, and fade/slide/press-scale/selected-state animations. Navigation: Wallet List card taps open `wallet_detail/{walletId}`; detail route exposes callbacks for edit, income, expense, transfer, report, transaction detail, all wallet transactions, and AI chat. Only AI chat has an existing destination; the rest remain documented no-op callbacks until those routes exist. Known issues: income/expense/net stats and recent transactions are ViewModel-level mock fallback data because wallet-specific report/transaction APIs are not wired in Android yet; no emulator screenshot QA or live-backend detail/delete test has been run. Commands run: first `./gradlew :app:compileDebugKotlin --console=plain` timed out after about 2 minutes with no result; reran the same command and it passed. Next: implement Wallet Edit screen using `UpdateWalletUseCase`, then replace Wallet Detail mock stats/recent transactions with real report/transaction usecases.
- 2026-05-01: Refactored Add Wallet into a shared Add/Edit Wallet form using the attached Edit Wallet visual reference. Files changed: new `feature/wallet/presentation/add_edit/AddEditWalletRoute.kt`, `AddEditWalletScreen.kt`, `AddEditWalletViewModel.kt`, `AddEditWalletUiState.kt`, `AddEditWalletUiEvent.kt`, `AddEditWalletUiEffect.kt`, `WalletFormMode.kt`, updated wrapper `feature/wallet/presentation/add/AddWalletRoute.kt`, removed the old add-only `AddWalletScreen`, `AddWalletViewModel`, `AddWalletUiEvent`, and `AddWalletUiEffect`, simplified `AddWalletUiState.kt` to keep only `WalletThemeColor`, updated `core/navigation/AppRoute.kt`, `core/navigation/AppNavHost.kt`, `feature/wallet/presentation/component/WalletUiMappers.kt`, `shared/component/UiMessage.kt`, and localized strings. Shared behavior: Add mode uses title `Add Wallet`, subtitle `Create your new wallet`, create CTA, no delete action, and preserves first-wallet setup behavior through `add_wallet?setupRequired=true`; Edit mode uses `edit_wallet/{walletId}`, loads existing wallet by `GET wallets/{id}`, pre-fills the same form, saves through `UpdateWalletUseCase` -> `PATCH wallets/{id}`, and deletes through `DeleteWalletUseCase` -> `DELETE wallets/{id}` after a confirmation sheet. API fields wired for both create/update: `name`, `type.key`, `icon.key`, `description`, `balance`, `currencyCode`, `color`, `isDefault`, and `isExcludedFromReport`; the design's `Card / Account Number` was intentionally replaced with `Description` and is persisted through the existing backend `description` field. UI notes: full-screen purple/lavender gradient, header, live preview card, glass form card, wallet type grid, large color swatches including `dark`, icon selector, settings card, wallet tip card, cancel/save actions, edit-only delete action, loading skeleton, inline backend/validation errors, `AnimatedContent`, preview balance crossfade, color/selection animations, press-scale feedback, and delete bottom-sheet transition. Navigation: Wallet Detail edit action now opens `edit_wallet/{walletId}`; bottom navigation was not modified or recreated. Commands run: `./gradlew :app:compileDebugKotlin --console=plain` and `git diff --check`. Result: compile passed with only pre-existing deprecation warnings in unrelated files; diff check passed with only CRLF conversion warnings. Known issues: no emulator screenshot QA or live-backend edit/delete verification has been run. Next: visually QA Add/Edit Wallet on device and verify live update/delete responses.
- 2026-05-01: Implemented the Transactions tab from the attached premium purple Transactions reference and wired it as the second main bottom-nav tab. Files changed: new transaction domain/data/presentation files under `feature/transaction`, `core/di/NetworkModule.kt`, `core/di/RepositoryModule.kt`, `core/navigation/AppRoute.kt`, `core/navigation/AppNavHost.kt`, `app/MoneyTrackerAiApp.kt`, `shared/component/CoinyBottomNavigationBar.kt`, and localized strings in `res/values` and `res/values-vi`. API integration: `TransactionsViewModel` calls `GetTransactionsUseCase` -> `TransactionRepository` -> `TransactionRemoteDataSource` -> `GET transactions` with monthly `startDate`/`endDate`, optional `type`, pagination, and flexible response parsing from root/data/items/transactions shapes. UI behavior: defaults to the current month, supports previous/next month, all/income/expense type filters, local search over loaded title/note/category/wallet fields, Wallet/Category/Date/Sort/More chip effects, grouped transaction cards, empty/loading/error states, and AI chat effect. Summary cards are calculated locally from loaded transactions until Reports API overview is wired. Navigation: `AppRoute.Transactions` now renders Transactions; `AppRoute.Budget` was added for the existing Budget screen, and Add Budget returns to `budget`. The existing bottom navigation component was not recreated; its second slot now opens Transactions and third slot opens Budget. Motion/design: lavender/purple gradient, glass cards, period chip, AI insight card, summary cards, search, segmented filters, card press scale, `AnimatedContent` state switching, selected chip color animation, and row fade/slide animation. Commands run: `./gradlew :app:compileDebugKotlin --console=plain`, `git diff --check`. Result: compile passed; diff check passed with only CRLF conversion warnings. Known issues: add transaction, transaction detail, period picker, and advanced filter bottom sheets are callback/effect placeholders; no emulator screenshot QA or live-backend transaction response verification has been run. Next: implement Add Transaction and Transaction Detail, then replace local summary calculation with Reports API if available.
- 2026-05-01: Implemented the standalone premium Add Transaction screen from the attached reference. Files changed: new `feature/transaction/presentation/add/AddTransactionRoute.kt`, `AddTransactionScreen.kt`, `AddTransactionViewModel.kt`, `AddTransactionUiState.kt`, `AddTransactionUiEvent.kt`, `AddTransactionUiEffect.kt`; new domain `CreateTransactionDraft.kt` and `CreateTransactionUseCase.kt`; new data DTO `CreateTransactionRequestDto.kt`; updates to `TransactionApi.kt`, `TransactionRemoteDataSource.kt`, `TransactionMapper.kt`, `TransactionRepository.kt`, `TransactionRepositoryImpl.kt`, `core/navigation/AppRoute.kt`, `core/navigation/AppNavHost.kt`, and localized strings in `res/values` and `res/values-vi`. UI sections: no bottom navigation; purple/lavender gradient, header/back/AI-scan action, expense/income selector, editable hero amount card, wallet/category/date/note form card, AI detected card, item list with add/edit/delete bottom sheet, item total mismatch warning, attachment actions, location card, exclude-from-reports toggle, and cancel/save bottom actions. Save flow: `AddTransactionViewModel` validates amount/wallet/date, loads default wallet via `GetWalletsUseCase`, builds `CreateTransactionDraft`, then calls `CreateTransactionUseCase` -> `TransactionRepository.createTransaction` -> `POST transactions`; request sends title/description/type/amount/currency/date/note/imageUrls/isAiDetection/isExcludedFromReport/walletId/categoryId/locationId/placeId/items. Item behavior: parent screen owns item list; item editor bottom sheet appends/updates/removes local item UI models, recalculates total, and shows warning when item total differs from transaction amount without blocking save. Navigation: added `add_transaction?type={type}`; Transactions plus and Home quick action open Add Transaction; Wallet Detail income/expense actions open it preselected. Placeholder integrations: currency/date-time/attachment/location actions emit route callbacks for future pickers; category selection uses local typed fallback categories because real Category API is still not wired. Commands run: first `./gradlew :app:compileDebugKotlin --console=plain` timed out after about 2 minutes, second run failed on an `animateContentSize` import, third run passed; `git diff --check` passed with only CRLF conversion warnings. Known issues: no emulator screenshot QA or live-backend create verification; image upload/bill scan/location/date-time pickers remain placeholders; category IDs are null until real category loading is integrated. Next: wire real wallet/category/date/location/attachment pickers and implement Transaction Detail.
- 2026-05-01: Upgraded the Add Transaction item editor into a premium reusable Add/Edit Transaction Item bottom sheet based on the attached Add Item reference. Files changed: new `feature/transaction/presentation/add/component/AddTransactionItemBottomSheet.kt`, updated `AddTransactionScreen.kt`, `AddTransactionUiState.kt`, `AddTransactionUiEvent.kt`, `AddTransactionViewModel.kt`, and localized strings in `res/values` and `res/values-vi`. Public API: `AddTransactionItemBottomSheet(visible, mode, initialItem, currencyCode, transactionType, categories, onDismissRequest, onSaveItem, onCategoryClick, modifier)` with `TransactionItemSheetMode`, `TransactionItemFormState`, `TransactionItemCategoryUiModel`, and `TransactionItemFormResult`. Behavior: the sheet supports Add and Edit modes, owns temporary form state locally, validates item name/quantity/unit price/amount, auto-calculates total as quantity times unit price until the total is manually edited, includes internal category selection from the parent-provided typed categories, optional note, exclude-from-reports toggle, and AI-generated/detected badge support. Add Transaction remains the owner of the item list; `OnItemFormSaved(result)` appends or updates `TransactionItemUiModel`, recalculates item totals, and create-transaction mapping now forwards item note/category/exclusion/AI flags into `CreateTransactionItemDraft`. UI notes: rounded dark ModalBottomSheet, drag handle, close button, large title/subtitle, gradient preview pill, dark glass inputs, quantity stepper, highlighted total amount field with Auto-calculated/Manual badge, category card, sticky Cancel/Add Item or Save Item footer, animated content/color changes, category list `AnimatedVisibility`, and press-scale primary action. Commands run: `./gradlew :app:compileDebugKotlin --console=plain` first failed on one nullable `initialItem` access, then passed after the null-safe fix; reran after cleanup and passed. `git diff --check` passed with only existing CRLF conversion warnings. Known issues: no emulator screenshot QA yet; category data still uses the existing local fallback until real Category API loading is wired. Next: connect real category picker/data and implement Transaction Detail/Edit Transaction.
- 2026-05-01: Implemented reusable premium Select Category bottom sheet under `shared/component/category` from the attached reference and wired Add Transaction category selection to it. Files changed: new `shared/component/category/CategoryPickerModels.kt`, new `CategoryPickerBottomSheet.kt`, updated `feature/transaction/presentation/add/AddTransactionScreen.kt`, and localized strings in `res/values` and `res/values-vi`. Public API: `CategoryPickerBottomSheet(visible, categories, selectedCategoryId, initialType, allowedType, title, subtitle, closeOnSelect, onDismissRequest, onCategorySelected, onApply, onCreateCategoryClick, modifier)` plus `CategoryPickerType` and `CategoryPickerUiModel`. Behavior: the picker supports Expense/Income tabs, optional `allowedType` locking, selected preview pill, search over parent/child names and icon keys, parent cards with expand/collapse, indented child rows with connector line, empty state, sticky Cancel/Apply footer, and `closeOnSelect` for immediate-selection flows. Hierarchy: the component accepts either nested `children` or flat categories linked by `parentId`; selected child parents expand by default, and search forces matching groups open. Icon mapping: rendering resolves every `iconKey` through `CategoryIcon.fromKey(iconKey)` before `painterResource`, so null/unknown backend keys fall back safely. Integration note: Add Transaction now maps its local typed category options into `CategoryPickerUiModel` and uses `allowedType` from transaction type; Add/Edit Transaction Item and Add/Edit Budget can reuse the same component once their parent ViewModels provide category data. Motion/design: dark rounded ModalBottomSheet, large header/close button, animated type segment colors, animated selected preview, `AnimatedContent` state switching, expandable children with `AnimatedVisibility`, selected row color/check animations, and press-scale footer CTA. Commands run: `./gradlew :app:compileDebugKotlin --console=plain` passed; `git diff --check` passed with only CRLF conversion warnings. Known issues: no emulator screenshot QA yet; Add Transaction currently passes flat fallback categories until the real Category API/hierarchy is wired. Next: replace local fallback category data with real parent-child categories and use the shared picker in Add Transaction Item and Add/Edit Budget.
- 2026-05-05: Fixed Wallet Detail description handling. Files changed: `feature/wallet/presentation/WalletListUiState.kt`, `WalletListViewModel.kt`, `detail/WalletDetailViewModel.kt`, `detail/WalletDetailScreen.kt`, `component/WalletDetailComponents.kt`, `res/values/strings.xml`, `res/values-vi/strings.xml`, and this memo. Behavior: wallet `description` is now mapped as a dedicated UI field instead of being stored in the old `maskedValue` field; Wallet Detail renders a separate premium description/note card below the hero wallet card, and Wallet Information no longer shows the incorrect Card/Account row. Commands run: `./gradlew :app:compileDebugKotlin --console=plain`, `git diff --check`. Result: compile passed; diff check passed with only CRLF conversion warnings. Known issues: no emulator screenshot QA was run for the new description card. Next: visually verify Wallet Detail with both filled and empty descriptions.
- 2026-05-05: Polished `WalletHeroDetailCard` balance/layout in Wallet Detail. Files changed: `feature/wallet/presentation/component/WalletDetailComponents.kt` and this memo. Behavior: the hero card keeps the existing gradient/background but now always renders a right-side visual cluster; default wallets show the Default badge, non-default wallets show a wallet type icon chip, excluded wallets add a muted Excluded badge, and all states keep a larger low-alpha wallet icon watermark plus a small bottom icon mark so the right side is never empty. Added Compose previews for default bank, non-default cash, excluded wallet, and long wallet name states. Commands run: `./gradlew :app:compileDebugKotlin --console=plain`, `git diff --check`. Result: compile passed; diff check passed with only CRLF conversion warnings. Known issues: no emulator screenshot QA was run after the hero card polish. Next: visually verify Wallet Detail hero card on device/emulator for long balances and localized labels.
- 2026-05-05: Fixed Add Transaction category tree integration and `CategoryPickerBottomSheet` parent-child rendering. Files changed: category API/domain/data files under `feature/category`, `core/model/Category.kt`, `core/di/NetworkModule.kt`, `core/di/RepositoryModule.kt`, Add Transaction state/event/ViewModel/screen files, `shared/component/category/CategoryPickerModels.kt`, `CategoryPickerBottomSheet.kt`, localized strings, and this memo. API endpoint used: `GET categories?includeChildren=true` through `GetCategoriesUseCase` -> `CategoryRepository` -> `CategoryRemoteDataSource` -> Retrofit `CategoryApi`; optional `type` query is supported by the API/repository but Add Transaction currently loads once and filters locally by transaction type. DTOs: `CategoriesResponseDto(data)` and recursive `CategoryDto(children = emptyList())`; mapper preserves backend-provided children recursively instead of flattening or rebuilding the hierarchy. UI behavior: picker now treats top-level items as parent groups, renders direct `children` as indented selectable rows, keeps parent cards expand/collapse only, disables Apply unless a child is selected, shows selected preview for the selected child, and resolves icons through `CategoryIcon.fromKey` so unknown keys fall back safely. Search matches parent and child names/icon keys; parent matches show all children, child matches show the parent expanded with matching children. Loading/error states were added to avoid silently showing an empty list when the backend fails. Commands run: `./gradlew :app:compileDebugKotlin --console=plain`, `git diff --check`. Result: compile passed; diff check passed with only CRLF conversion warnings. Known issues: no emulator/manual live-backend QA was run in this session; Add/Edit Budget still has its separate local category picker/fallback and is not wired to this category tree yet.
- 2026-05-05: Fixed a runtime NPE in category tree mapping when backend category `children` is `null`. Files changed: `feature/category/data/remote/dto/CategoryDto.kt`, `feature/category/data/mapper/CategoryMapper.kt`, `feature/category/data/repository/CategoryRepositoryImpl.kt`, and this memo. Behavior: `CategoriesResponseDto.data` and `CategoryDto.children` are now nullable DTO lists, repository/mapper use `orEmpty().mapNotNull`, and null/missing children are treated as empty lists before mapping to non-null domain `Category.children`. Commands run: `./gradlew :app:compileDebugKotlin --console=plain`. Result: passed with existing deprecation warnings only. Next: retest Add Transaction category picker against live backend response.
- 2026-05-05: Refined category picker hierarchy rules after live data review. Files changed: `shared/component/category/CategoryPickerBottomSheet.kt`, `feature/transaction/presentation/add/AddTransactionViewModel.kt`, and this memo. Behavior: categories with `parentId != null` are no longer rendered as standalone parent cards even if the backend also returns them at the response root; picker parent groups are built only from `parentId == null`. If a parent category has no children, the Add Transaction category tree and shared picker add a selectable self-child row under that parent, so the parent card remains only expand/collapse while the user can still apply that category ID through the child row. Commands run: `./gradlew :app:compileDebugKotlin --console=plain`, `git diff --check`. Result: compile passed; diff check passed with only CRLF conversion warnings. Next: retest the category picker visually with backend data containing mixed root children and empty parent groups.
- 2026-05-11: Implemented Edit Transaction by reusing the existing Add Transaction form as a shared create/edit form instead of creating a duplicated edit UI. Files changed: `core/navigation/AppRoute.kt`, `core/navigation/AppNavHost.kt`, transaction domain/data files (`CreateTransactionDraft.kt`, `TransactionRepository.kt`, new `UpdateTransactionUseCase.kt`, `TransactionApi.kt`, `TransactionRemoteDataSource.kt`, `CreateTransactionRequestDto.kt`, `TransactionMapper.kt`, `TransactionRepositoryImpl.kt`), shared form presentation files under `feature/transaction/presentation/add` (`TransactionFormMode.kt`, `AddTransactionRoute.kt`, `AddTransactionScreen.kt`, `AddTransactionViewModel.kt`, `AddTransactionUiState.kt`, `AddTransactionUiEvent.kt`, `AddTransactionUiEffect.kt`), and localized strings in `res/values` and `res/values-vi`. Route added: `edit_transaction/{transactionId}`; Transaction Detail edit action now navigates to that route, and successful update navigates back to a refreshed `transaction_detail/{transactionId}` route with no bottom navigation on edit. Data flow: Edit mode loads `GET transactions/{id}` through `GetTransactionDetailUseCase`, pre-fills amount/type/title/description/note/date/wallet/category/imageUrls/items/AI/excluded state, loads wallets/categories with existing usecases, and saves through `UpdateTransactionUseCase` -> `TransactionRepository.updateTransaction` -> `TransactionRemoteDataSource` -> Retrofit `PATCH transactions/{id}`. Create mode still calls `POST transactions` through the existing create usecase and uses default empty/default state. Request mapping: PATCH sends title, description, type, amount, currencyCode, date, note, imageUrls, isAiDetection, isExcludedFromReport, walletId, categoryId, locationId, placeId, and items using the same item request shape as create. Upload behavior: UploadsModule is not wired in Android yet; existing edit image URLs are displayed and can be removed from the local `imageUrls` list before PATCH, but no `POST /uploads` or uploadId attach/detach flow was added and no Cloudinary secrets are used. Item behavior: Edit reuses the existing add/edit/delete item bottom sheet and includes the resulting item list in the PATCH payload; this assumes the backend accepts transaction items inside `PATCH /transactions/{id}`. If the backend requires separate TransactionItems endpoints, wire those endpoints before claiming item edits persist independently. Unsaved changes: Edit mode tracks form changes and shows a discard confirmation dialog on back/cancel; create mode exits immediately. Validation: amount > 0, wallet, category, and date are required; inline errors remain compact. Commands run: initial compile/assemble attempts needed escalation because Gradle wrapper network access was blocked, then `./gradlew :app:compileDebugKotlin --console=plain` passed, `./gradlew :app:assembleDebug --console=plain` passed, and `git diff --check` passed with CRLF warnings only. Emulator/device QA: not performed because `adb` is not available on PATH in this environment. Next: run live QA against a disposable transaction to confirm PATCH persistence for main fields/items/imageUrls, then wire the real date-time picker and UploadsModule image flow.
- 2026-05-11: Implemented Budget Detail as a real child screen and wired Budget item taps to it. Files changed: `core/navigation/AppRoute.kt`, `core/navigation/AppNavHost.kt`, budget domain/data files (`Budget.kt`, `BudgetMapper.kt`, `BudgetStatus.kt`, new `GetBudgetUseCase.kt`), new detail presentation files under `feature/budget_report/presentation/detail` (`BudgetDetailRoute.kt`, `BudgetDetailScreen.kt`, `BudgetDetailViewModel.kt`, `BudgetDetailUiState.kt`, `BudgetDetailUiEvent.kt`, `BudgetDetailUiEffect.kt`, and detail components), Add Budget shared-form files (`BudgetFormMode.kt`, `AddBudgetRoute.kt`, `AddBudgetViewModel.kt`, `AddBudgetUiState.kt`, `AddBudgetUiEvent.kt`, `AddBudgetUiEffect.kt`, `AddBudgetScreen.kt`) so `edit_budget/{budgetId}` reuses the existing budget form instead of a duplicated edit UI, shared `UiMessage.kt`, and localized strings in `res/values` and `res/values-vi`. Routes added: `budget_detail/{budgetId}` and `edit_budget/{budgetId}`. API/data flow: Budget Detail loads `GET budgets/{id}` through `GetBudgetUseCase` -> `BudgetRepository.getBudget`, derives remaining/exceeded/progress/status safely from budget amount and spent amount when needed, and loads related expense transactions through `GetTransactionsUseCase` -> `TransactionRepository.getTransactions` using `startDate`, `endDate`, `type=expense`, and optional `categoryId`. Related transactions behavior: category budgets filter by `categoryId`; total budgets load all expense transactions in the period; top 5 transactions are shown in the card and used to derive a lightweight daily-spending bar chart. Trend behavior: no separate reports/chart endpoint was added; trend bars are derived from loaded transactions across up to the last 7 days in the budget period, with highlighted bars when a day exceeds the average daily budget. Status/progress logic: `OverBudget` when `progress > 100` or exceeded, `NearLimit` when `progress >= 80 && <= 100`, and `OnTrack` below 80; the shared `budgetStatus()` helper was updated from the old 70% threshold to 80% to match current business rules. Auto-create row behavior: the detail UI shows the row, but the current budget response does not expose recurrence/auto-create fields, so the switch is informational/disabled and tapping it shows a message instead of faking a PATCH. Delete behavior: Delete Budget shows a confirmation dialog and calls `DeleteBudgetUseCase` -> `DELETE budgets/{id}`; on success the route emits a success notification and navigates back. Edit behavior: the header/footer Edit action now navigates to `edit_budget/{budgetId}`, and Edit Budget reuses the existing Add Budget screen in edit mode, preloading budget data from `GET budgets/{id}` and saving through `PATCH budgets/{id}` via `UpdateBudgetUseCase`. Upload/image behavior: not applicable to Budget Detail. Commands run: `./gradlew :app:compileDebugKotlin --console=plain` passed; initial `./gradlew :app:assembleDebug --console=plain` failed in generated KSP/Hilt output with `failed to make parent directories`, then passed after removing app-generated KSP directories and rerunning; `git diff --check` passed with CRLF warnings only. Emulator/device QA: `adb devices` shows one connected Android device, but full manual screen QA was not performed from this environment, so the new detail/edit flows were not claimed as device-verified. Known issues: auto-create recurrence is read-only until the backend exposes a recurrence field; the daily spending chart is derived locally from loaded transactions and may need a dedicated reports endpoint later; there is no dedicated budget-filtered transactions screen yet, so "See all" currently opens the main Transactions destination. Next: run device QA on Budget Detail/Edit Budget/Delete Budget against live data, then implement a dedicated budget-filtered transactions screen or filters handoff from Budget Detail.
- 2026-05-12: UI consistency/refinement pass across the whole app. Screens/components audited: Home, Transactions, Add/Edit Transaction, AddTransactionItemBottomSheet, CategoryPickerBottomSheet, WalletFilterBottomSheet, SortTransactionBottomSheet, Add/Edit Wallet, Full Report, Profile. Shared component/token changes: none to MtButton/MtTypography/MtSpacing tokens (already well-defined); all fixes were targeted at feature screens that diverged from the token guidelines. Button/icon size changes: HomeHeader avatar 52→46dp, HomeHeader notification button 50→44dp, HomeQuickActions action button 56→50dp, ProfileHeader notification button 50→44dp, TransactionsScreen header icon buttons 52→44dp, AddTransactionScreen header icon buttons 56→44dp. Typography/segmented control changes: AddTransactionScreen TypeSelector height 58→46dp, TransactionsScreen TypeSegmentedControl item height 46→40dp. Search bar standardization: TransactionsScreen search bar 60→48dp, WalletFilterBottomSheet search field 50→46dp, AddTransactionItemBottomSheet inputs 54→48dp / 48→44dp / 66→60dp. Bottom sheet footer consistency: SortTransactionBottomSheet weights 0.9f/1.4f → 1f/1f, WalletFilterBottomSheet weights 0.9f/1.4f → 1f/1f, CategoryPickerBottomSheet weights 0.86f/1.35f → 1f/1f. Icon container sizes: SortBottomSheet option icon 42→36dp, WalletFilterBottomSheet icon container 44→40dp, selection indicator 28→24dp, CategoryPickerBottomSheet parent category icon 42→36dp, FullReport AI insight icon 42→36dp, category row icon 42→36dp, wallet row icon 46→38dp, TransactionsScreen AI insight icon 42→36dp. Add/Edit Wallet form: WalletTextInput default minHeight 62→52dp, description input 68→58dp, currency dropdown 62→52dp, type card min height 72→60dp, color selectors 50→44dp, icon pickers 50→44dp, preview card icon container 58→50dp, background watermark icon 100→80dp, tip icon container 56→46dp. Summary card: TransactionsScreen SummaryCard minHeight 96→80dp with tighter padding. Validation: `./gradlew :app:compileDebugKotlin --console=plain` passed; only pre-existing deprecation warnings. Emulator QA: not performed from this environment. Manual QA checklist: verify all tabs/screens feel balanced, icon buttons don't dominate headers, bottom sheet footer buttons are equal-weight, form inputs are tighter, type selectors are compact. Remaining UI polish TODOs: TransactionDetailScreen hero card (280dp min-height) and large background icon (142dp) can be further reduced if needed; AddBudgetScreen preview loading blocks (190dp/120dp) and AI suggestion box (56dp) are visual-only skeletons, acceptable for now; TimePeriodPickerBottomSheet and LanguagePickerBottomSheet are already well-sized; Budget/BudgetDetail screens use MtSpacing tokens throughout and need no numeric fixes.
- 2026-05-12: Implemented the main-tab Profile screen and replaced the old placeholder on `AppRoute.Profile`. Files changed: `core/datastore/AppPreferencesDataStore.kt`, `core/di/RepositoryModule.kt`, new profile domain/data/usecase files under `feature/profile`, new profile presentation files under `feature/profile/presentation` and `feature/profile/presentation/component`, `core/navigation/AppNavHost.kt`, shared `UiMessage.kt`, localized strings in `res/values` and `res/values-vi`, and this memo. Data sources used: user info comes from `ObserveAuthSessionUseCase` (session DataStore) with a best-effort refresh from `GetCurrentUserUseCase` (`GET auth/me`) when available; default wallet comes from `GetWalletsUseCase` by selecting `isDefault == true` or the first wallet fallback; local profile settings come from a new `AppPreferencesDataStore` persisted in the existing Preferences DataStore file. UI sections added: premium transparent header, profile user card, Money Management, Preferences, AI Features, Security, Data & Privacy, Support/About, logout button, delete-account button, language picker bottom sheet, logout confirmation dialog, and delete-account confirmation dialog. Wallet navigation behavior: `My Wallets` and `Default Wallet` both navigate to the existing `wallet_list` route; Profile does not draw or own the bottom navigation. Language picker behavior: `LanguagePickerBottomSheet` supports `English` and `Tiếng Việt`, stores the selected language tag through `ProfileRepository` -> `AppPreferencesDataStore`, updates the Profile chip immediately, and shows a success/info notification. Runtime app-wide locale switching was intentionally not wired yet, so resource refresh beyond the Profile state is still a TODO. AI/security toggles: AI Bill Scan, AI Category Suggestions, Smart Spending Insights, Biometric Login, and App Lock persist in `AppPreferencesDataStore`; biometric/app-lock toggles additionally show an informational notification because real enforcement is not implemented. Security/support/privacy rows: Change Password, Manage Sessions, Export Data, Privacy Policy, Terms of Service, Help Center, Send Feedback, Rate App, Theme, Date Format, Number Format, Budget Warning, Edit Profile, Upgrade Plan, and header notifications currently show “coming soon” notifications rather than fake navigation or backend work. Cache behavior: Clear Cache is real and clears `cacheDir`/`externalCacheDir`, then refreshes the displayed cache size. Logout behavior: confirming Logout calls `LogoutUseCase` -> `AuthRepository.logout()` -> `SessionDataStore.clearSession()`, then `AppNavHost` navigates to `signin` with `popUpTo(navController.graph.id) { inclusive = true }` to clear the back stack. Delete account behavior: confirmation dialog is implemented, but confirm only shows a “backend endpoint not implemented yet” notification because no delete-account API contract exists; no fake deletion is performed. Commands run: `./gradlew :app:compileDebugKotlin --console=plain` passed, `./gradlew :app:assembleDebug --console=plain` passed. QA limitation: a connected Android device is visible via `adb devices`, but no interactive manual UI QA or screenshot verification was performed from this environment, so Profile is not claimed as device-verified. Known issues: runtime locale switching is not yet applied app-wide; theme/date/number-format settings are visual placeholders only; biometric/app-lock are stored preferences without enforcement; delete-account/export/privacy/terms/help/feedback/rate-app all need real routes or backend/URL configuration later. Next: add app-wide locale application from the stored language tag, then implement a real Profile/Edit Profile or account-management backend flow.
