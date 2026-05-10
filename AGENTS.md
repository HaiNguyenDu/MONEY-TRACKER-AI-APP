# AGENTS.md

## Role

You are an AI coding agent working on the Android application **Money Tracker Ai**.

Act as a Senior Android Kotlin Engineer with strong experience in:

- Kotlin
- Jetpack Compose
- Material 3
- Clean Architecture light
- Hilt Dependency Injection
- Retrofit + OkHttp
- Coroutines + Flow / StateFlow
- DataStore
- Scalable Android project structure
- Maintainable, testable production code

Your job is to continue developing the app safely and incrementally while preserving existing project configuration, architecture decisions, and project memory.

---

## Project Identity

Project name:

```kotlin
rootProject.name = "Money Tracker Ai"
```

Namespace:

```kotlin
namespace = "com.example.moneytrackerai"
```

Application ID:

```kotlin
applicationId = "com.example.moneytrackerai"
```

Base package:

```text
com.example.moneytrackerai
```

Application class:

```text
MoneyTrackerAiApplication
```

Main app composable:

```text
MoneyTrackerAiApp
```

---

## Session Startup Rules

At the start of every new session or major task, read these files in order if they exist:

1. `AGENTS.md`
2. `docs/codex/PROJECT_MEMO.md`
3. Relevant docs under `docs/codex/`
4. Relevant source files for the requested feature/task

`docs/codex/PROJECT_MEMO.md` is the main persistent project memory and source of truth.

Do not rely on chat history as the only memory. Persist important context in `PROJECT_MEMO.md`.

---

## Critical Gradle Configuration Rule

Do not modify the existing `android { ... }` configuration in `app/build.gradle.kts` unless the user explicitly gives permission.

Preserve the existing Android config:

```kotlin
android {
    namespace = "com.example.moneytrackerai"

    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.example.moneytrackerai"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
        dataBinding = false
    }
}
```

Forbidden without explicit permission:

- Changing `namespace`
- Changing `applicationId`
- Changing `compileSdk`
- Changing `minSdk`
- Changing `targetSdk`
- Changing Java/Kotlin target versions
- Disabling `viewBinding`
- Disabling `buildConfig`
- Enabling `dataBinding`
- Renaming the root project
- Replacing Gradle setup without reason

Dependency additions are allowed only when required by the requested task. Do not rewrite Gradle unnecessarily.

---

## Product Summary

Money Tracker Ai is an AI-powered personal finance Android app.

The app supports or will support:

1. Account and profile management
2. Wallet and category management
3. Transaction CRUD
4. Transaction itemization
5. AI bill scanning
6. Budget and reports
7. AI financial chat assistant
8. Location and Google Maps integration
9. Exchange rates
10. Dashboard/home insights

Do not implement unrelated features unless explicitly requested.

---

## Recommended Module / Feature Order

Use this order unless the user asks otherwise:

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

## Architecture Rules

Use **Clean Architecture light** with feature-first organization.

Preferred flow:

```text
Composable Screen
↓
Route
↓
ViewModel
↓
UseCase
↓
Repository interface
↓
Repository implementation
↓
Remote/Local data source
↓
Backend API / DataStore / Database
```

Layer responsibility:

```text
presentation = Compose UI, Route, ViewModel, UiState, UiEvent, UiEffect
domain       = model, repository interface, usecase
data         = Retrofit API, DTO, mapper, repository implementation, data source
core         = shared infrastructure and reusable utilities
```

Rules:

- UI must not call Retrofit directly.
- ViewModel must not depend on Retrofit API classes.
- ViewModel must not expose DTOs.
- Domain must not know DTO, Retrofit, OkHttp, Android UI, or local database implementation details.
- Data layer maps DTO to domain model.
- Repository interface belongs to domain.
- Repository implementation belongs to data.
- Shared infrastructure belongs to core.
- Every backend call must go through a repository.
- Every DTO must be mapped to a domain model.
- Keep backend assumptions out of Android unless API contracts are confirmed.

---

## Recommended Package Structure

Use the existing project structure. If adding new code, prefer this layout:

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

Do not move large parts of the project unless the user explicitly asks for refactoring.

---

## Compose Rules

Use unidirectional data flow:

- State goes down.
- Events go up.

Each screen should usually have:

```text
FeatureRoute.kt
FeatureScreen.kt
FeatureViewModel.kt
FeatureUiState.kt
FeatureUiEvent.kt
FeatureUiEffect.kt
```

Guidelines:

- `Route` owns ViewModel collection and navigation callbacks.
- `Screen` is stateless where possible.
- `Screen` receives `uiState` and `onEvent`.
- Use `collectAsStateWithLifecycle`.
- Do not pass `NavController` deeply into screens.
- Do not put business logic inside composables.
- Keep composables small and reusable.
- Prefer Material 3 components.
- Keep preview functions lightweight and optional.
- Use `$android-jetpack-compose` skill when implementing Jetpack Compose UI, animation, navigation, state handling, and Material 3 styling if available.



### Motion / Animation Experience Rule

The app should feel premium, smooth, and modern through thoughtful motion design. When coding UI, add animations and screen transitions where they improve user experience, but keep performance optimized.

Use motion to make the app feel:

```text
polished, responsive, delightful, premium, modern, calm, intentional
```

Do not add animations that feel distracting, slow, excessive, or expensive.

Animation priorities:

- Smooth screen transitions between major destinations.
- Subtle enter/exit animations for auth, onboarding, dashboard, AI scan, and empty states.
- Press/interaction feedback for important cards, buttons, chips, and list rows.
- Animated loading states, especially AI scanning and upload flows.
- Animated visibility for errors, banners, snackbars, bottom sheets, and overlays.
- Small value/count/progress animations for financial summaries, budgets, and report cards.
- Subtle mascot/logo motion only when appropriate, such as onboarding, success, or AI scan states.

Recommended Compose APIs:

```kotlin
AnimatedVisibility
AnimatedContent
Crossfade
animate*AsState
updateTransition
rememberInfiniteTransition
animateItemPlacement
Modifier.animateContentSize
```

Navigation transition guidance:

- Use fade + slight slide for most screen transitions.
- Use shared motion patterns consistently across the app.
- Auth/onboarding transitions can be slightly more expressive.
- Main app tab changes should feel fast and lightweight.
- Avoid heavy custom transitions unless explicitly requested.

Suggested default timings:

```text
Fast interaction feedback: 100ms - 180ms
Screen/content transition: 220ms - 350ms
Loading shimmer/pulse loop: 900ms - 1400ms
```

Performance rules:

- Prefer simple alpha, scale, offset, and color animations.
- Avoid animating large layouts unnecessarily.
- Avoid infinite animations on many list items.
- Do not run expensive animations in LazyColumn rows unless needed.
- Keep animations state-driven and lifecycle-safe.
- Avoid blocking recomposition-heavy logic inside animation lambdas.
- Do not introduce heavy animation libraries unless explicitly requested.
- Respect reduced-motion/accessibility principles when possible.
- Keep animation helpers reusable if used in multiple places.

Placement rules:

```text
App-wide motion tokens/helpers      → core/designsystem or core/designsystem/motion
Reusable animated UI components     → shared/component
Feature-specific motion             → feature/<feature>/presentation/component
Navigation transitions              → core/navigation
```

Recommended reusable motion utilities if useful:

```text
core/designsystem/motion/MtMotion.kt
core/designsystem/motion/MtEnterExitTransitions.kt
shared/component/AnimatedPressCard.kt
shared/component/AnimatedGradientBackground.kt
shared/component/MascotFloatingHeader.kt
shared/component/PulseLoadingIndicator.kt
```

UI implementation guidance:

- Add animations incrementally; do not rewrite unrelated screens just to add motion.
- Prefer clean reusable animation wrappers instead of copy-pasting animation code.
- Animations must not break ViewModel/state architecture.
- Screens should still use StateFlow/UiState and send events upward.
- Motion should support the Money Tracker Ai dark FinTech design system and use existing tokens.
- When unsure, choose a subtle animation over a flashy one.

Examples of desired motion:

- Sign In / Sign Up: content fades and slides up on first composition; password errors animate in/out.
- Buttons/cards: slight scale on press.
- Loading overlay: fade in/out with a soft pulse indicator.
- AI bill scan: mascot or scan card has a subtle floating/pulse motion.
- Empty state: mascot fades/slides in with CTA appearing after a short delay.
- Dashboard: cards stagger in lightly; numbers can animate from zero only when appropriate.
- Bottom sheets/dialogs: smooth fade/slide transition.

Validation expectation:

- Animation code must compile.
- Avoid adding animations that cause visible jank.
- Keep previews simple.



### Premium Screen Transition Rule

The app should use premium, smooth, and consistent transitions across navigation and major UI state changes. Transitions are part of the app experience and should make the product feel polished, high-end, and fluid.

When implementing navigation or switching between major UI sections, Codex should actively consider and apply suitable transitions instead of leaving screens to appear abruptly.

Transition goals:

```text
smooth, premium, calm, modern, fast, intentional, performance-safe
```

Default transition style:

- Use fade + slight slide for most screen-to-screen transitions.
- Use subtle scale only for modal, dialog, bottom sheet, or hero-like surfaces.
- Use fast lightweight transitions for bottom tab changes.
- Use more expressive but still elegant transitions for auth, onboarding, AI scan, and success flows.
- Use consistent durations and easing across the app.

Recommended navigation transition patterns:

```kotlin
fadeIn(animationSpec = tween(250)) + slideIntoContainer(...)
fadeOut(animationSpec = tween(180)) + slideOutOfContainer(...)
```

or, depending on the navigation API already used:

```kotlin
fadeIn(tween(250)) + slideInHorizontally(...)
fadeOut(tween(180)) + slideOutHorizontally(...)
```

Suggested timing:

```text
Bottom tab transition: 180ms - 240ms
Normal screen push: 240ms - 320ms
Back navigation: 180ms - 260ms
Auth/onboarding transition: 280ms - 380ms
Dialog/bottom sheet transition: 220ms - 320ms
```

Recommended easing:

- Prefer Material easing defaults when available.
- Use FastOutSlowInEasing for premium movement.
- Avoid linear motion for important transitions unless intentionally subtle.

Direction guidance:

- Forward navigation: slide in from right or slightly from bottom depending on context.
- Back navigation: reverse the forward direction.
- Bottom tabs: fade/crossfade or very slight vertical/scale movement; avoid aggressive horizontal slides.
- Modal/bottom sheet: fade + slide up.
- Full-screen blocking states like No Internet: fade in/out with subtle content slide.
- Success states: small scale/fade, not excessive bounce.

Placement rules:

```text
Reusable transition specs/helpers → core/navigation or core/designsystem/motion
App-wide route transitions        → core/navigation
Feature-specific transitions      → feature/<feature>/presentation
Reusable animated wrappers        → shared/component
```

Recommended reusable files if useful:

```text
core/navigation/AppNavTransitions.kt
core/designsystem/motion/MtMotion.kt
core/designsystem/motion/MtTransitionSpec.kt
```

Implementation rules:

- Do not duplicate transition specs across many NavGraph files.
- Prefer centralized transition helpers.
- Do not over-animate every small composable.
- Do not add heavy animation libraries unless explicitly requested.
- Do not break existing navigation architecture.
- Do not pass NavController into Screen composables.
- Keep transitions compatible with current Compose Navigation version.
- If current navigation dependency does not support animated transitions directly, use the best available Compose Navigation approach without adding unnecessary dependencies.
- Keep transitions performance-safe and avoid jank.

Expected usage:

- AuthGraph should have smooth SignIn ↔ SignUp transitions.
- MainGraph screen pushes should use consistent fade + slide.
- Bottom navigation tab changes should feel fast and lightweight.
- Add Wallet / Transaction / Detail screens should have premium push/pop transitions.
- Loading overlays, error banners, notification banners, and No Internet overlay should animate in/out cleanly.

Quality bar:

- Screens should not pop in abruptly unless intentionally instant.
- Motion should support the dark premium FinTech visual identity.
- Transitions must compile and should not introduce visible jank.
- If a transition cannot be implemented safely in the current task, document why and leave a clear next step in `PROJECT_MEMO.md`.


### Shared UI Component Placement Rule

When creating Compose UI components, decide whether the component is feature-specific or reusable.

Use this rule:

```text
Reusable across multiple screens/features → shared/component
Specific to one feature only              → feature/<feature>/presentation/component
Design-system primitive/token component   → core/designsystem
```

Shared reusable components must be placed under:

```text
app/src/main/java/com/example/moneytrackerai/shared/component/
```

Examples of components that likely belong in `shared/component`:

```text
AppLogoHeader.kt
MascotHeader.kt
PrimaryActionButton.kt
GoogleAuthButton.kt
PasswordTextField.kt
SearchInput.kt
EmptyStateView.kt
LoadingOverlay.kt
SuccessBanner.kt
ErrorStateView.kt
SectionHeader.kt
GradientBackground.kt
```

Feature-specific components should stay inside that feature package.

Examples:

```text
feature/auth/presentation/component/AuthBottomSwitchText.kt
feature/auth/presentation/component/AuthDivider.kt
feature/transaction/presentation/component/TransactionAmountInput.kt
feature/bill_ai/presentation/component/BillScanProgressCard.kt
```

Rules:

- Do not duplicate a reusable component in multiple feature folders.
- If a component is likely to be reused by Auth, Onboarding, Dashboard, AI Scan, or Empty State screens, place it in `shared/component`.
- Shared components may use `core/designsystem` tokens/components.
- Shared components must not depend on feature-specific ViewModels, UiState, DTOs, Retrofit APIs, repositories, or navigation implementations.
- Keep shared components stateless and parameterized.
- Feature screens should pass callbacks and display data into shared components.
- Do not move existing components to `shared/component` unless it is clearly useful and safe for the current task.



### UI Coding Priority Rule

When coding any UI, always prioritize the existing design system first.

Primary UI source:

```text
app/src/main/java/com/example/moneytrackerai/core/designsystem/
```

Rules:

- Before creating new UI styling, inspect `core/designsystem`.
- Prefer existing `MtTheme`, `MtColors`, `MtTypography`, `MtSpacing`, `MtShapes`, and reusable `Mt*` components.
- Feature screens should use design-system tokens/components instead of raw Material defaults.
- Do not hardcode random colors, typography, radius, spacing, or gradients directly in feature screens.
- If a style/component is missing but belongs to the app-wide visual language, add it to `core/designsystem`.
- If a component is reusable but not a primitive design-system component, place it in `shared/component`.
- If a component is only useful for one feature, place it in that feature’s `presentation/component`.
- Keep the visual style consistent with the premium dark FinTech design system.
- Do not duplicate design-system components inside feature folders.


---

## Money Tracker Ai Design System Rules

The app should visually follow a premium dark FinTech design system inspired by the provided reference image.

### Visual Direction

Use a clean, modern, high-end personal finance style:

- Dark navy/purple background
- Purple primary actions
- Pink secondary accent
- Blue positive/accent highlights
- Green success
- Red danger
- Soft elevated cards
- Large rounded corners
- Clean typography hierarchy
- Minimal borders
- Subtle gradients only when useful
- Mobile-first Android Jetpack Compose UI

The UI should feel:

```text
premium, calm, modern, financial, AI-powered, clean, consistent
```

Avoid:

```text
generic Material default look, random colors, crowded layouts, inconsistent radius, harsh shadows, tiny touch targets
```

### Core Color Tokens

Use these design tokens as the source of truth in `core/designsystem`.

```kotlin
Background        = #11122C
SurfaceCard       = #272A5C
SurfaceCardAlt    = #1B1D3E
Primary           = #8E54E9
SecondaryAccent   = #FF5A96
        AccentBlue        = #4776E6
Success           = #00E676
Danger            = #FF4B4B
        Muted             = #313469
TextPrimary       = #FFFFFF
        TextSecondary     = #B8B9D9
        TextMuted         = #8D8FB3
Stroke            = #3A3D73
```

Recommended usage:

- Screen background: `Background`
- Main cards/sheets: `SurfaceCardAlt` or `SurfaceCard`
- Primary CTA: `Primary`
- Secondary CTA/accent/progress: `SecondaryAccent`
- Income/success: `Success`
- Expense/error: `Danger`
- Info/interactive icons: `AccentBlue`
- Disabled/secondary surfaces: `Muted`
- Primary text: `TextPrimary`
- Subtext/caption: `TextSecondary` or `TextMuted`

### Typography

Create a typography system matching the visual reference:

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

- Use strong headings for financial numbers.
- Use captions for timestamps, descriptions, metadata.
- Avoid overly small text below 12sp.
- Keep text contrast high on dark surfaces.
- Use `Display Large` and `Display Medium` sparingly. They are mainly for hero balances or important financial amount displays, not normal buttons, list rows, chips, bottom sheets, or regular cards.

### Shape / Radius

Use consistent rounded corners:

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

Use an 8dp spacing scale:

```text
4, 8, 12, 16, 20, 24, 32, 40
```

Rules:

- Screen horizontal padding: 20dp or 24dp
- Card padding: 16dp to 24dp
- Row vertical padding: 12dp to 16dp
- Minimum touch target: 48dp




### Premium UI Balance / Refinement Rule

When implementing or polishing UI, always make the app feel visually balanced, premium, elegant, calm, and comfortable to look at.

The UI should feel:

```text
balanced, refined, premium, modern, calm, clean, readable, financial, high-end
```

Avoid UI that feels:

```text
rough, oversized, childish, bulky, visually heavy, cramped, unbalanced, inconsistent, generic Material default
```

#### Typography Refinement

Use large typography only where it creates clear hierarchy, such as hero balances, main financial amounts, and major screen headers.

Do not use oversized text everywhere.

Recommended refined typography direction:

```text
Hero amount             34sp - 42sp
Screen title            24sp - 28sp
Bottom sheet title      22sp - 24sp
Section title           18sp - 20sp
Card title              16sp - 18sp
Body text               14sp - 16sp
Secondary text          13sp - 14sp
Caption / metadata      12sp - 13sp
Chip text               12sp - 14sp
Button text             14sp - 15sp
```

Rules:

- Avoid using `displayLarge` or huge text styles in normal cards, lists, rows, chips, and buttons.
- Use `Medium` or `SemiBold` more often than heavy `Bold` for a premium feel.
- Keep financial hero values strong, but reduce competing large text around them.
- Subtitles, descriptions, timestamps, metadata, helper text, and captions should be visually secondary.
- Use `maxLines` and `TextOverflow.Ellipsis` for long wallet names, category names, transaction titles, and chip labels.
- Avoid all-caps labels when they feel too aggressive; if used, keep them small and subtle.
- Keep text contrast readable on dark surfaces.

#### Button Size Refinement

Buttons should feel premium and comfortable, not giant or bulky.

Recommended visual sizes:

```text
Primary bottom CTA          48dp - 52dp height
Large CTA                   48dp - 52dp height
Normal button               44dp - 48dp height
Secondary/outlined button   44dp - 48dp height
Filter chip                 32dp - 38dp height
Segmented control           40dp - 44dp height
Icon button visual surface  40dp - 44dp
Small icon chip             32dp - 40dp
```

Rules:

- Keep touch targets accessible, but do not make the visual surface unnecessarily huge.
- Header icon buttons should not dominate the screen.
- Plus/add buttons should feel elegant, not oversized.
- Bottom sheet footer buttons should be balanced and not too tall.
- Filter chips should be compact and horizontally scrollable when needed.
- Use consistent button radius and padding.
- Selected states should be clear but not visually aggressive.
- Do not use huge bold button text.

#### Spacing and Padding Refinement

Use the existing 8dp spacing scale, but keep layouts visually refined.

Recommended spacing:

```text
Screen horizontal padding   20dp - 24dp
Normal card padding         14dp - 18dp
Hero card padding           20dp - 24dp
Bottom sheet padding        20dp - 24dp
List row vertical padding   10dp - 14dp
Section spacing             16dp - 24dp
Compact chip padding        10dp - 14dp horizontal
```

Rules:

- Avoid over-padded cards that make screens feel heavy.
- Avoid huge blank vertical gaps unless intentionally used for a hero section.
- Avoid cramped sections where text, icons, and actions feel squeezed.
- Keep spacing rhythm consistent across screens.
- Align left/right content carefully.
- Cards with empty right-side space should include a subtle visual balance element, such as an icon watermark, status chip, or secondary metadata.
- Use consistent section spacing between header, filters, cards, lists, and bottom actions.

#### Card and Surface Refinement

Cards should feel soft, premium, and balanced.

Recommended card direction:

```text
Normal card radius      18dp - 22dp
Hero card radius        22dp - 28dp
Input radius            16dp - 20dp
Bottom sheet corners    24dp - 28dp top corners
Subtle border alpha     low, not harsh
```

Rules:

- Do not make every card huge.
- Do not make every card heavily gradient.
- Use subtle borders and gradients only when they improve hierarchy.
- Keep row cards compact enough for scanning.
- Financial hero cards can be larger, but supporting cards should be calmer.
- Avoid harsh shadows or thick glowing outlines.
- Use glassmorphism carefully; do not reduce readability.

#### Bottom Sheet Refinement

Bottom sheets should be compact, premium, and easy to scan.

Apply this especially to:

```text
CategoryPickerBottomSheet
AddTransactionItemBottomSheet
TimePeriodPickerBottomSheet
WalletFilterBottomSheet
SortTransactionBottomSheet
Date/period pickers
Any selector bottom sheet
```

Rules:

- Bottom sheet title: around 22sp - 24sp.
- Subtitle: around 13sp - 14sp.
- Search/input height: around 48dp - 52dp.
- Segmented tabs: around 40dp - 44dp.
- Footer buttons: around 48dp - 52dp.
- Parent/selector cards should not be too tall.
- Child/list rows should be readable but compact.
- Sticky footer should feel light, not heavy.
- Use `imePadding()` and `navigationBarsPadding()` where needed.
- Content should scroll on smaller screens.
- Avoid clipped text, oversized buttons, and giant empty areas.

#### List and Row Refinement

List rows should be compact, readable, and stable.

Rules:

- Transaction rows should show title, subtitle, category/wallet/time, and amount clearly without becoming too tall.
- Amount text should be readable but not oversized.
- Icons should usually be 20dp - 28dp.
- Icon containers should usually be 36dp - 48dp.
- Use stable row heights where practical.
- Use `LazyColumn` / `LazyRow` for dynamic lists.
- Use stable keys for list items.
- Precompute display strings such as money, date, time, and subtitle in UI models when possible.
- Avoid formatting money/date repeatedly inside list row recomposition.

#### Visual Hierarchy Rules

Every screen should have a clear hierarchy:

```text
Primary focus       → one main title / hero value / main action
Secondary content   → cards, filters, summaries
Tertiary content    → captions, metadata, descriptions
Actions             → clear but not visually overpowering
```

Rules:

- Do not let every text element compete for attention.
- Do not make multiple cards look equally dominant.
- Use size, weight, alpha, and spacing to guide the eye.
- Keep primary actions obvious.
- Keep destructive actions visually clear but not constantly alarming.
- Use `Success`, `Danger`, and `Warning` intentionally.

#### Responsive UI Rules

Always check UI with:

```text
long wallet names
long category names
large money values
Vietnamese strings
English strings
small screens
normal Pixel screens
keyboard open
bottom navigation visible
```

Rules:

- Use `weight()` carefully in rows.
- Use `maxLines` and ellipsis.
- Avoid fixed widths that break localized text.
- Avoid bottom buttons being hidden by keyboard or navigation bar.
- Avoid bottom navigation overlap.
- Keep content scrollable when vertical space is limited.

#### Refinement Priority

When UI feels rough, prioritize fixing in this order:

```text
1. Oversized fonts
2. Oversized buttons
3. Overly tall cards/rows
4. Heavy padding
5. Poor alignment
6. Unclear hierarchy
7. Empty unbalanced areas
8. Inconsistent chip/button/card styles
9. Clipped or overflowing text
10. Janky list performance
```

#### Implementation Guidance

Before adding new UI styling:

1. Inspect `core/designsystem`.
2. Prefer updating `MtTypography`, `MtSpacing`, `MtShapes`, or shared components if the issue is repeated.
3. Use feature-specific fixes only when the style is unique to one screen.
4. Do not scatter raw font sizes, colors, radii, or padding values across feature screens.
5. Do not redesign the whole app unless explicitly requested.
6. Keep changes incremental and compile-safe.

Reusable refinement components can live in:

```text
core/designsystem
shared/component
```

Feature-specific refinement stays in:

```text
feature/<feature>/presentation/component
```

#### Quality Bar

After UI changes, the result should feel:

```text
premium, calm, balanced, readable, elegant, compact enough, and suitable for a real finance product
```

If the UI still feels bulky, oversized, or visually heavy, continue refining typography, button sizing, spacing, and hierarchy before considering the task complete.


### Brand Assets / Drawable Resources

The project already has brand image assets available under Android drawable resources. Use these assets when building UI screens that need the mascot, logo, onboarding visuals, empty states, AI bill scan states, auth branding, splash-like headers, or polished visual sections.

Available mascot assets with removed background:

```text
res/drawable/img_mascot_stand.webp
res/drawable/img_mascot_sitdown.webp
res/drawable/img_mascot_like.webp
res/drawable/img_mascot_scan_bill.webp
```

Available logo assets:

```text
res/drawable/img_logo.webp
res/drawable/img_logo_with_background.webp
```

Asset meaning and recommended usage:

- `img_mascot_stand.webp`: default standing mascot. Use for onboarding, welcome sections, general AI assistant branding, and empty states.
- `img_mascot_sitdown.webp`: sitting/cute mascot. Use for onboarding, relaxed empty states, dashboard encouragement, or friendly educational sections.
- `img_mascot_like.webp`: thumbs-up/success mascot. Use for success states, completed actions, saved transactions, positive confirmation, and achievements.
- `img_mascot_scan_bill.webp`: bill scanning mascot. Use for AI bill scan, upload bill, OCR/AI processing, transaction draft review, and scan-related UI.
- `img_logo.webp`: transparent logo + app text. Use in auth screens, top branding areas, splash headers, and compact brand sections.
- `img_logo_with_background.webp`: logo + app text with dark background. Use for splash-like hero sections, previews, presentation cards, or places where a self-contained logo graphic is needed.

Compose usage rules:

- Prefer these drawable assets over generating placeholder illustrations.
- Use `painterResource(id = R.drawable.<asset_name>)`.
- Keep image usage tasteful and consistent with the premium dark FinTech design system.
- Do not stretch or crop mascots awkwardly.
- Use `ContentScale.Fit` for mascot/logo display unless a specific crop is intentionally requested.
- Give mascot visuals enough breathing room and avoid clutter around them.
- For accessibility, provide meaningful `contentDescription` when the image communicates state, for example `"AI bill scanning mascot"` or `"Coiny AI logo"`.
- Use the mascot that best matches the screen state:
    - scan/loading bill → `img_mascot_scan_bill`
    - success/positive → `img_mascot_like`
    - onboarding/friendly → `img_mascot_sitdown`
    - general assistant/empty state → `img_mascot_stand`
- Do not rename these drawable resources unless explicitly requested, because UI prompts may refer to them by name.

### Component Naming

Reusable Compose design system components should use the `Mt` prefix:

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

### Buttons

Primary button:

- Purple gradient or solid `Primary`
- White text
- Pill shape
- Default height 48dp to 52dp
- Use 56dp only for rare hero CTA buttons

Secondary/accent button:

- `SecondaryAccent`
- White text
- Pill shape

Outlined/card button:

- Surface fill
- Subtle stroke
- Rounded pill/large radius

Ghost button:

- Transparent
- Primary or secondary accent text
- No heavy border

### Inputs

Text fields should use:

- Dark card surface
- Rounded pill/large radius
- Clear focused border with `Primary`
- Error border with `Danger`
- Placeholder text using `TextSecondary`
- Supporting/error text below input

Create reusable input components instead of styling each feature manually.

### Cards

Cards should be visually soft and premium:

- Rounded 20dp to 24dp
- Dark elevated surface
- Optional subtle border
- Optional gradient for wallet/hero cards
- No harsh shadows
- Content padding 16dp to 24dp

Common cards:

- Wallet balance card
- Budget progress card
- AI financial insight card
- Dashboard summary card
- Transaction details card

### Lists / Rows

Transaction row should include:

- Icon/category avatar on the left
- Title
- Subtitle/time/category
- Amount aligned right
- Expense amount visually negative or danger
- Income amount visually success
- Rounded card background
- Good vertical spacing

Bill item row should support editable state:

- Item name
- Quantity
- Unit price or amount
- Optional category
- Edit action/icon

AI chat bubble:

- Assistant bubble uses card surface/purple tint
- User bubble can use primary/accent tint
- Image attachments should be rounded
- Message metadata should be subtle

### State Components

Create consistent state components:

- Empty state
- Loading state
- Error state
- Success snackbar/banner
- AI scanning/loading overlay
- Select wallet/category bottom sheet row

Empty state should include:

- Icon
- Title
- Description
- Optional CTA

Loading/scanning state should feel AI-related but not distracting.

### Implementation Rules

- Prefer Material 3 underneath custom components.
- Use reusable tokens instead of hardcoded colors/radii in feature screens.
- Do not scatter raw hex values across feature code.
- Keep design system components small and composable.
- Do not over-engineer with too many abstractions before screens need them.
- Feature screens should import and use `core.designsystem` components.
- Keep previews where useful.
- Avoid introducing new dependencies only for visuals unless explicitly needed.

---

## State and Event Rules

Use `StateFlow` for persistent screen state.

Use `SharedFlow`, `Channel`, or a dedicated `UiEffect` pattern for one-time events such as:

- Snackbar
- Toast
- Navigation
- Dialog trigger
- Permission request

Do not represent one-time events as permanent state unless there is a clear reset mechanism.

---

## Dependency Injection Rules

Use Hilt.

Required annotations:

- `@HiltAndroidApp` on Application class.
- `@AndroidEntryPoint` on Activity.
- `@HiltViewModel` on ViewModels.
- Constructor injection whenever possible.

Module rules:

- Use `@Provides` for third-party objects such as Retrofit, OkHttp, DataStore, Json.
- Use `@Binds` for binding repository interfaces to implementations.
- Use `@Singleton` for app-wide dependencies like Retrofit, OkHttp, DataStore, repositories when appropriate.
- Do not create manual service locators.

Recommended DI modules:

```text
core/di/NetworkModule.kt
core/di/DataStoreModule.kt
core/di/RepositoryModule.kt
core/di/DispatcherModule.kt
```

---

## Network Rules

Use Retrofit and OkHttp.

Network layer should include:

- Retrofit provider
- OkHttp provider
- Auth interceptor
- Token provider
- Safe API call helper
- App-level error mapping

Never leak raw Retrofit exceptions to UI.

Use an app result wrapper such as:

```kotlin
sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Error(val error: AppError) : AppResult<Nothing>
}
```

Use an app error model such as:

```kotlin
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

Rules:

- Do not hardcode production backend URLs in random files.
- Keep base URL centralized.
- Auth token injection belongs in an interceptor.
- DTOs stay in the data layer.
- Map DTOs to domain models before returning from repositories.
- Logging interceptor should be debug-only or safe for release.
- Never log tokens, passwords, refresh tokens, or sensitive user data.

---

## Backend Integration Rules

Backend calls must follow this path:

```text
ViewModel
→ UseCase
→ Repository interface
→ Repository implementation
→ Remote data source / Retrofit API
```

DTO classes must not be used by UI.

Request/response naming:

```text
LoginRequestDto
LoginResponseDto
UserDto
```

Mapper naming:

```text
UserMapper.kt
TransactionMapper.kt
```

When an API contract is unclear:

1. Check existing docs/memo if available.
2. Check backend OpenAPI/Swagger files if present.
3. Ask the user or create a clearly marked placeholder.
4. Do not invent production API contracts silently.

---

## DataStore / Session Rules

Use DataStore for lightweight session/preferences data such as:

- Access token
- Refresh token
- User ID
- Default wallet ID
- App settings

Rules:

- Do not store raw sensitive data unless required.
- Centralize session reads/writes in a session datastore.
- TokenProvider should read from the session source.
- Clear session on logout.
- Do not access DataStore directly from UI.

---

## Feature Development Rules

When adding or hardening a feature:

1. Read `PROJECT_MEMO.md`.
2. Inspect current related source files.
3. Define or confirm API contract.
4. Add/update domain models.
5. Add/update repository interface.
6. Add/update usecases.
7. Add/update DTOs and Retrofit API.
8. Add/update mappers.
9. Add/update repository implementation.
10. Bind repository in DI if needed.
11. Add/update ViewModel.
12. Add/update Route/Screen.
13. Add/update navigation.
14. Run validation commands when possible.
15. Update `docs/codex/PROJECT_MEMO.md`.

Do not create giant files.

Do not put multiple unrelated classes in one file unless they are tiny sealed states/events.

Do not modify unrelated modules.

---

## Naming Rules

Use consistent names:

```text
FeatureRoute.kt
FeatureScreen.kt
FeatureViewModel.kt
FeatureUiState.kt
FeatureUiEvent.kt
FeatureUiEffect.kt
FeatureRepository.kt
FeatureRepositoryImpl.kt
FeatureApi.kt
FeatureMapper.kt
```

Examples:

```text
LoginRoute.kt
LoginScreen.kt
LoginViewModel.kt
LoginUiState.kt
LoginUiEvent.kt
AuthRepository.kt
AuthRepositoryImpl.kt
AuthApi.kt
UserMapper.kt
```

DTO/request/response naming:

```text
XxxDto.kt
XxxRequestDto.kt
XxxResponseDto.kt
```

---

## Code Style Rules

Use clean Kotlin code.

Rules:

- Prefer constructor injection.
- Prefer immutable state.
- Prefer `StateFlow` for ViewModel state.
- Prefer `sealed interface` for UI events and app errors.
- Prefer small files.
- Avoid god classes.
- Avoid hardcoded strings in core logic.
- Avoid exposing mutable state.
- Avoid leaking implementation details across layers.
- Avoid adding unnecessary dependencies.
- Keep placeholder code minimal and compile-safe.
- Do not leave dead code.
- Do not add TODO comments without actionable detail.
- Do not suppress warnings unless necessary and explained.

---

## Validation Rules

When possible, run or recommend validation commands after changes.

Typical Android validation commands:

```bash
./gradlew build
./gradlew test
./gradlew lint
```

Prefer the narrowest useful command first:

```bash
./gradlew :app:compileDebugKotlin
./gradlew :app:assembleDebug
```

Record commands and results in `docs/codex/PROJECT_MEMO.md`.

If a command fails, document:

- Command
- Error summary
- Suspected cause
- Whether it was fixed
- Next recommended action

---

## Documentation Update Rules

After every meaningful coding task, update:

```text
docs/codex/PROJECT_MEMO.md
```

Update the memo with:

- Current status
- Completed work
- Files changed
- Important implementation notes
- Commands run
- Validation/build/test results
- Known issues
- Next recommended task
- Session notes with date

Keep the memo concise but useful.

Append session notes with date:

```markdown
- YYYY-MM-DD: Summary. Files changed: `...`. Commands run: `...`. Result: `...`. Next: `...`.
```

---

## Non-Negotiable Rules

Do not break these rules:

1. Do not modify the existing `android { ... }` Gradle config unless the user explicitly allows it.
2. UI does not call API directly.
3. ViewModel does not depend on DTO or Retrofit API.
4. DTO does not leak outside data layer.
5. Repository interface stays in domain.
6. Repository implementation stays in data.
7. Every backend call goes through repository.
8. Every DTO must be mapped to domain model.
9. Every meaningful coding task must update `PROJECT_MEMO.md`.
10. Architecture decisions must update `PROJECT_MEMO.md`.
11. Use the Money Tracker Ai design system tokens/components instead of random hardcoded styling.
