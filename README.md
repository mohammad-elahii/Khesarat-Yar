# Khesarat-Yar (خسارت‌یار)

Two-sided car repair & insurance platform for Android. Built with Kotlin, Jetpack Compose (Material 3), Type-Safe Navigation Compose, and MVVM in a multi-module Gradle workspace.

<p>
  <img src="docs/banners/hero-banner.jpg" width="100%" alt="Khesarat-Yar Hero Banner" />
</p>
<p>
  <img src="docs/banners/customer-showcase.jpg" width="100%" alt="Customer App Showcase" />
</p>
<p>
  <img src="docs/banners/shop-showcase.jpg" width="100%" alt="Shop Partner App Showcase" />
</p>

## Multi-Module Architecture

The project is organized into three Gradle modules — two installable Android apps sharing a common UI library:

| Module | Plugin | Package / Namespace | Role |
|---|---|---|---|
| `:app` | `com.android.application` | `com.example.insurance` | Customer / vehicle owner app (Royal Blue theme) |
| `:shop` | `com.android.application` | `com.example.insurance.shop` | Partner repair clinic app (Deep Violet SaaS theme) |
| `:core-ui` | `com.android.library` | `com.example.insurance.core.ui` | Shared Material 3 typography, Persian fonts (`fanum`, `yakan`, `gandom`), and 14 common vector icons |

Both apps follow a single-activity, RTL (`LayoutDirection.Rtl`), unidirectional data flow (MVVM) structure:

- `navigation/` — Type-safe routing using `@Serializable sealed interface` routes over Navigation Compose `NavHost` with `saveState` / `restoreState` tab switching and animated fade transitions.
- `viewmodel/` — `InsuranceViewModel` (`:app`) and `ShopViewModel` (`:shop`) expose reactive `StateFlow` pipelines (`combine` + `stateIn(SharingStarted.WhileSubscribed(5_000))`) for search, filtering, sorting, unread counters, dark mode, and one-shot snackbar feedback.
- `data/model/` & `data/repository/` — `@Immutable` domain models backed by repository interfaces (`InsuranceRepository`, `ShopRepository`) with in-memory implementations ready to swap for a remote REST/Ktor data source.
- `ui/components/` — Floating pill navigation bars (`FloatingToolbar`, `ShopFloatingToolbar`) with animated active tabs and unread/new badges, reusable labeled fields, empty states, and top bars.

## Key Features

### Customer App (`:app`)
- **Shop Discovery**: Search by name, city, or service tag; filter by specialty (`صافکاری`, `نقاشی`, `PDR`, etc.); sort by closest, highest rating, or most jobs; list/map toggle.
- **Request Submission & Tracking**: Submit damage requests with car details, emergency flag, and optional shop pre-fill; track requests with filter chips (`همه`, `در انتظار`, `تکمیل شده`) and expandable timeline cards.
- **Notifications & Profile**: Timeline-grouped notifications with tap-to-read and mark-all-read; editable profile with avatar picker and Light/Dark mode toggle.

### Shop Partner App (`:shop`)
- **Clinic Dashboard**: Deep Violet hero header with verified badge, rating, completed jobs, and response time; clickable KPI cards (new requests, sent offers, active reserves) and live previews.
- **Incoming Requests & Quoting**: Real-time search and filter chips (`همه`, `جدید`, `پیشنهاد ارسال‌شده`, `فوری`); expandable request cards with a Material 3 `ModalBottomSheet` to submit validated price quotes and estimated days, or decline requests.
- **Reserves & Settlements**: Track settled revenue, filter by payment status (`در انتظار تسویه`, `تسویه شده`), mark reserves paid, and complete repairs (auto-incrementing completed jobs).
- **Notifications & Clinic Profile**: Timeline-grouped notifications, Light/Dark theme switch, and a validated clinic profile editor.

## Screenshots

| Customer Home | Customer Requests | Shop Dashboard | Shop Requests | Shop Reserves |
| :---: | :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/customer_home.png" width="180" alt="Customer Home" /> | <img src="docs/screenshots/customer_requests.png" width="180" alt="Customer Requests" /> | <img src="docs/screenshots/shop_dashboard.png" width="180" alt="Shop Dashboard" /> | <img src="docs/screenshots/shop_requests.png" width="180" alt="Shop Requests" /> | <img src="docs/screenshots/shop_reserves.png" width="180" alt="Shop Reserves" /> |

## Tech Stack

- **Language & Build**: Kotlin `2.2.21`, AGP `8.13.1`, Gradle Version Catalog (`gradle/libs.versions.toml`), `compileSdk` / `targetSdk` 36, `minSdk` 26, `android.nonTransitiveRClass=true`.
- **UI**: Jetpack Compose BOM `2024.09.00`, Material 3 `1.4.0`, Coil 3 (`coil-compose`, `coil-network-okhttp`).
- **Navigation & Serialization**: Navigation Compose `2.9.6`, `kotlinx-serialization-json` `1.9.0`.
- **Testing**: JUnit 4 unit tests in `:app` (`InsuranceAppUnitTest`) and `:shop` (`ShopAppUnitTest`).

## Running & Testing

Open the project in Android Studio and select either **`app`** or **`shop`** from the Run Configuration dropdown, or run via Gradle:

```bash
# Build both debug APKs
./gradlew :app:assembleDebug :shop:assembleDebug

# Run unit tests for both modules
./gradlew :app:testDebugUnitTest :shop:testDebugUnitTest
```
