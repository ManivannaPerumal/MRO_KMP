# Comprehensive KMP + Native UI Migration Plan (Clean Architecture, MVI/MVVM & Feature-wise Multi-module)

## Executive Summary

This document presents the updated architectural plan, enterprise coding standards, and phased migration roadmap for porting the **MRO (Maintenance, Repair, and Operations)** application from **Flutter** (`/Users/mani/flutter/mro`) to **Kotlin Multiplatform (KMP) with 100% Native UIs**.

The target architecture follows:
* **Clean Architecture**: Strict separation of Data, Domain, and Presentation layers.
* **MVI (Model-View-Intent) & MVVM**: Unidirectional Data Flow (`UiState`, `UiIntent`, `UiEffect`) driven by KMP `ViewModel` and `StateFlow`.
* **Feature-Wise Modular Shared Logic**: `sharedLogic` containing core infrastructure (`core/network`, `core/datastore`, `core/model`) and feature domains (`auth`, `home`, `product`, `search`, `chat`, `profile`, `subscription`, `notification`).
* **100% Native UIs**:
  * **Android**: Native Jetpack Compose (`androidApp` with Material 3, Navigation Compose).
  * **iOS**: Native SwiftUI (`iosApp` consuming KMP shared framework via Swift/Koin interop).
* **Enterprise Design System & Code Quality Guardrails**: Reusable Compose Component library (`ui/components`), automated `ktlint` static formatting, and **Google Tink Encryption** for secure local storage.

---

## 1. Architecture & Core Infrastructure

```
/Users/mani/KMP/MRO
├── androidApp (Native Android - Jetpack Compose)
│   └── ui/
│       ├── components/ (MRButton, MRTextField, MRCard, MRShimmer, MROverlay, MRDialog)
│       ├── navigation/ (NavKeys, AuthNavGraph, HomeNavGraph, ProductNavGraph)
│       ├── screens/ (PhoneNumberScreen, HomeScreen, MROMainScreen, ProductDetailScreen)
│       └── theme/ (Color, Type, Theme)
├── iosApp (Native iOS - SwiftUI Xcode Project)
└── sharedLogic/
    ├── core/
    │   ├── datastore/ (AuthLocalDataSource, Encrypted Settings via Google Tink)
    │   ├── model/ (DomainError, NetworkResult)
    │   └── network/ (ApiConstants, NetworkClientFactory with Ktor 3.1)
    ├── di/ (AppModule, AuthModule, HomeModule, ProductModule, KoinInit)
    └── feature/
        ├── auth/ (Authentication & User Validation)
        ├── home/ (Marketplace Home, Categories, Featured Products)
        ├── product/ (Product Details, Add/Edit Product, Services)
        ├── search/ (Catalog Search & Filtering)
        ├── chat/ (WebSocket Messaging & Chat History)
        ├── subscription/ (Subscription Plans & Active Plan)
        ├── notification/ (Notifications & Announcements)
        └── profile/ (User Profile, Seller Profile, Reviews, Follows)
```

```mermaid
graph TD
    subgraph App Layer [Native UI]
        AndroidApp[:androidApp - Jetpack Compose]
        iOSApp[:iosApp - SwiftUI]
    end

    subgraph Design System & Storage Guardrails
        CompLib[:androidApp:ui:components - Design System]
        TinkSec[:sharedLogic:core:datastore - Google Tink Security]
    end

    subgraph Feature Shared Modules [sharedLogic / feature]
        AuthMod[:feature:auth]
        HomeMod[:feature:home]
        ProductMod[:feature:product]
        SearchMod[:feature:search]
        ChatMod[:feature:chat]
        SubMod[:feature:subscription]
        ProfileMod[:feature:profile]
        NotifMod[:feature:notification]
    end

    subgraph Core Infrastructure [sharedLogic / core]
        CoreModel[:core:model - NetworkResult & Errors]
        CoreNet[:core:network - Ktor HTTP & WebSockets]
        CoreData[:core:datastore - Settings & Token Storage]
    end

    AndroidApp --> CompLib
    AndroidApp --> FeatureSharedModules
    iOSApp --> FeatureSharedModules

    CoreData --> TinkSec

    AuthMod --> CoreModel & CoreNet & CoreData
    HomeMod --> CoreModel & CoreNet & CoreData
    ProductMod --> CoreModel & CoreNet & CoreData
    SearchMod --> CoreModel & CoreNet & CoreData
    ChatMod --> CoreModel & CoreNet & CoreData
    SubMod --> CoreModel & CoreNet & CoreData
    ProfileMod --> CoreModel & CoreNet & CoreData
    NotifMod --> CoreModel & CoreNet & CoreData
```

---

## 2. Engineering Standards & Enterprise Guardrails

### 2.1 Shared KMP ViewModel & State Flow Rule
All features MUST strictly follow the Shared KMP ViewModel pattern:
1. **Single Source of Truth**: All UI State (`UiState`), UI Intents (`UiIntent`), and Side Effects (`UiEffect`) reside in KMP ViewModels (`sharedLogic/feature/.../presentation`).
2. **Android Architecture**: `androidApp` connects Jetpack Compose to KMP ViewModels using Koin scoped to flow navigation graphs (`koinViewModel()`).
3. **iOS Architecture**: `iosApp` wraps KMP ViewModels in Swift `ObservableObject` (`ObservableViewModel` created via `KoinHelper().get<Feature>ViewModel()`) and injects them as `@StateObject` / `@ObservedObject` across SwiftUI screens.
4. **Zero Navigation Parameter Passing**: Screens within the same feature flow MUST observe the shared KMP ViewModel instance. Do NOT pass user-entered form data, country codes, or phone numbers over URL/query navigation parameters.

---

### 2.2 Reusable Design System Library (`common/components`)
All UI screens in `androidApp` MUST consume standardized design system primitives from `ui/components/`:
* **`MRButton`**: Standardized Primary, Secondary, Outlined, and Text Buttons with consistent 12.dp corner radius and theme tokens.
* **`MRTextField` & `MROtpInputField`**: Outlined text fields with built-in validation styling, clear focus states, and automatic `imePadding()`.
* **`MRCard`**: Standardized container cards for product/service items with consistent elevation and corner tokens.
* **`MRShimmer`**: Custom animated `.shimmerEffect()` modifier for loading states mirroring real screen layouts.
* **`MRToolbar` & `MRScaffold`**: TopAppBar with `windowInsets = WindowInsets(0)`, compact action icon rows (`size(36.dp)`), and edge-to-edge status bar controls.
* **`MRDialog`**: Standardized alert and confirmation dialogs.

---

### 2.3 Automated Static Linting & Code Formatting (`ktlint`)
To ensure high code quality, uniform formatting, and zero style drift:
1. Integrate the **`org.jlleitschuh.gradle.ktlint`** plugin into `build.gradle.kts`:
   ```kotlin
   plugins {
       id("org.jlleitschuh.gradle.ktlint") version "14.0.1"
   }
   ```
2. Run automated style checks across the project:
   - `./gradlew ktlintCheck`: Runs static linting against official Kotlin style guides.
   - `./gradlew ktlintFormat`: Automatically formats all `.kt` source files in the project.

---

### 2.4 Multiplatform Hardware-Backed Data Security (Android Keystore & Apple Secure Enclave)
To protect user credentials against plain-text exposure on rooted or compromised devices:
1. **Android (`androidMain`)**: Uses **Google Tink Encryption** (`com.google.crypto.tink:tink-android:1.22.0`) / `EncryptedSharedPreferences` backed by the **Android Keystore** (`AES256_GCM`).
2. **iOS (`iosMain`)**: Uses **Apple Keychain Services** (`multiplatform-settings-keychain` / `KeychainSettings`) backed by the **Apple Secure Enclave** (`kSecClassGenericPassword`).
3. **Shared Contract (`commonMain`)**: `AuthLocalDataSource` exposes a unified KMP interface for session credentials (`authToken`, `refreshToken`, `userId`, `mobileNumber`) without leaking platform-specific implementations into domain logic.

---

### 2.5 Jetpack Compose & String Resource Best Practices Standards
1. **Multiplatform XML String Resources**: All user-facing titles, labels, placeholders, dialogs, toasts, and accessibility `contentDescription`s MUST be stored in `sharedLogic/src/commonMain/composeResources/values/strings.xml` and accessed via `stringResource(Res.string.<key>)` in Compose and `SharedLogic` in SwiftUI. Zero hardcoded strings permitted.
2. **Lazy List Item Stability**: Always pass unique keys (`key = { it.id }`) to `LazyColumn`, `LazyRow`, and `LazyVerticalGrid` items to optimize recomposition performance.
3. **Lifecycle-Aware State Collection**: Use `collectAsStateWithLifecycle()` in Android screens to automatically pause state emissions when screens are backgrounded.
4. **Stateless Screen Extraction**: Separate ViewModel-bound screens (`Screen`) from previewable stateless content composables (`ScreenContent`).
5. **AutoMirrored Vectors**: Use `Icons.AutoMirrored.Filled.*` for directional symbols (e.g. Chat, ArrowForward, Logout).
6. **Animated Visibility & Layout Transitions**: All show/hide UI toggles, expand/collapse list sections, and dynamic banners MUST use Compose `AnimatedVisibility(visible = ...)` or `Modifier.animateContentSize(animationSpec = spring(...))` to provide smooth 300ms spring/tween layout transitions.

---

## 3. Technology Stack Mapping (Flutter vs Clean KMP + Native UI)

| Functional Area | Flutter Reference (`mani/flutter/mro`) | Android Native (`androidApp`) | iOS Native (`iosApp`) | Shared Engine (`sharedLogic`) |
| :--- | :--- | :--- | :--- | :--- |
| **UI Framework** | Flutter SDK (Dart) | **Native Jetpack Compose** | **Native SwiftUI** | N/A |
| **Design System** | `Widget.dart`, `ColorCommon.dart` | **`ui/components/` (MRComponents)** | SwiftUI Custom Views | N/A |
| **Architecture Pattern** | Provider (`ChangeNotifier`) | Clean Architecture + MVI | Clean Architecture + MVI | **Clean Arch + MVI ViewModels** |
| **State Container** | `ChangeNotifier` | `collectAsStateWithLifecycle()` | `@StateObject` / `@ObservedObject` | **KMP `ViewModel` + `StateFlow`** |
| **Dependency Injection** | Manual / Provider | `koin-android` / `koin-compose` | Koin Swift Interop | **`koin-core`** |
| **Networking (REST)** | `http: ^1.1.20` | N/A | N/A | **Ktor Client 3.1** (`OkHttp` / `Darwin`) |
| **WebSockets (Chat)** | `socket_io_client`, `stomp` | N/A | N/A | **Ktor WebSockets Engine** |
| **Serialization** | Manual JSON parsing | N/A | N/A | **`kotlinx.serialization`** (`@Serializable`) |
| **Local Security & Storage** | `shared_preferences` | **Android Keystore + Google Tink** | **iOS Keychain + Secure Enclave** | **`multiplatform-settings` + `AuthLocalDataSource`** |
| **String Resources & i18n** | `TextCommon.dart` | **`stringResource(Res.string.x)`** | **`Res.string.x` / `Localizable`** | **`composeResources/values/strings.xml`** |
| **Code Formatting** | `flutter format` | **`ktlint` Plugin** | SwiftLint | **`ktlint` Plugin** |
| **Image Loading** | `cached_network_image` | **Coil3 Android** | **SwiftUI `AsyncImage`** | N/A |

---

## 4. Comprehensive Flutter to KMP Feature Mapping & Migration Status

### Phase 1: Authentication & Onboarding (STATUS: ✅ COMPLETED)

| Flutter Component (`mani/flutter/mro`) | KMP Shared Logic (`sharedLogic`) | Android Jetpack Compose (`androidApp`) | iOS SwiftUI (`iosApp`) | Status |
| :--- | :--- | :--- | :--- | :--- |
| `SplashScreen.dart` | `AuthLocalDataSource` (Token Check) | `SplashScreen.kt` | `SplashView.swift` | ✅ Completed |
| `PhoneNumberScreen.dart` | `AuthViewModel`, `GetCountryCodesUseCase`, `CheckUserExistUseCase` | `PhoneNumberScreen.kt` | `PhoneNumberView.swift` | ✅ Completed |
| `OTPScreen.dart` | `SendOtpUseCase`, `VerifyOtpUseCase` | `OTPScreen.kt` | `OTPView.swift` | ✅ Completed |
| `UserDetailsScreen.dart` | `RegisterUserUseCase` | `UserDetailsScreen.kt` | `UserDetailsView.swift` | ✅ Completed |
| `ForgotPasswordScreen.dart` | `ForgotPasswordProvider`, `AuthUseCases` | `ForgotPasswordScreen.kt` | `ForgotPasswordView.swift` | ✅ Completed |

---

### Phase 2: Home Dashboard & Product Catalog (STATUS: 🟡 IN PROGRESS)

| Flutter Component (`mani/flutter/mro`) | KMP Shared Logic (`sharedLogic`) | Android Jetpack Compose (`androidApp`) | iOS SwiftUI (`iosApp`) | Status |
| :--- | :--- | :--- | :--- | :--- |
| `HomePage.dart` / `HomeScreen.dart` | `HomeViewModel`, `GetHomePageUseCase` | `HomeScreen.kt` + `MRODrawerContent.kt` | `HomeView.swift` | ✅ Completed |
| `ProductDetailsPage.dart` | `ProductDetailViewModel`, `GetProductDetailUseCase` | `ProductDetailScreen.kt` | `ProductDetailView.swift` | ✅ Completed |
| `ServiceDetailsPage.dart` | `GetServiceDetailUseCase` | `ServiceDetailScreen.kt` | `ServiceDetailView.swift` | 🔄 Next Up |
| `NewProductListScreen.dart` | `GetNewProductsUseCase` | `ProductListScreen.kt` | `ProductListView.swift` | 🔄 Next Up |

---

### Phase 3: Search, Filter & Product Management (STATUS: ⏳ PENDING)

| Flutter Component (`mani/flutter/mro`) | KMP Shared Logic (`sharedLogic`) | Android Jetpack Compose (`androidApp`) | iOS SwiftUI (`iosApp`) | Status |
| :--- | :--- | :--- | :--- | :--- |
| `SearchScreen.dart` | `SearchViewModel`, `SearchProductsUseCase` | `SearchScreen.kt` | `SearchView.swift` | ⏳ Pending |
| `AddProductScreen.dart` | `AddProductViewModel`, `AddProductUseCase`, `UploadImageUseCase` | `AddProductScreen.kt` | `AddProductView.swift` | ⏳ Pending |
| `EditProductScreen.dart` | `EditProductViewModel`, `UpdateProductUseCase` | `EditProductScreen.kt` | `EditProductView.swift` | ⏳ Pending |
| `FavProductScreen.dart` | `FavoritesViewModel`, `GetFavoritesUseCase`, `ToggleFavoriteUseCase` | `FavProductScreen.kt` | `FavProductView.swift` | ⏳ Pending |

---

### Phase 4: Messaging & Real-Time Chat (STATUS: ⏳ PENDING)

| Flutter Component (`mani/flutter/mro`) | KMP Shared Logic (`sharedLogic`) | Android Jetpack Compose (`androidApp`) | iOS SwiftUI (`iosApp`) | Status |
| :--- | :--- | :--- | :--- | :--- |
| `ChatSocketService.dart` / `SocketService.dart` | Ktor WebSocket Engine (`ChatSocketService`) | Integrated in `sharedLogic` | Integrated in `sharedLogic` | ⏳ Pending |
| `ChatListScreen.dart` | `ChatListViewModel`, `GetChatListUseCase` | `ChatListScreen.kt` | `ChatListView.swift` | ⏳ Pending |
| `ChatScreen.dart` | `ChatViewModel`, `SendMessageUseCase`, `ConnectChatSocketUseCase` | `ChatScreen.kt` | `ChatView.swift` | ⏳ Pending |

---

### Phase 5: Seller Profile, Buyer Dashboards & Reviews (STATUS: ⏳ PENDING)

| Flutter Component (`mani/flutter/mro`) | KMP Shared Logic (`sharedLogic`) | Android Jetpack Compose (`androidApp`) | iOS SwiftUI (`iosApp`) | Status |
| :--- | :--- | :--- | :--- | :--- |
| `SellerProfileScreen.dart` | `SellerProfileViewModel`, `GetSellerProfileUseCase` | `SellerProfileScreen.kt` | `SellerProfileView.swift` | ⏳ Pending |
| `SellersProductScreen.dart` / `SellerServicesScreen.dart` | `GetSellerProductsUseCase`, `GetSellerServicesUseCase` | `SellerProductsScreen.kt` | `SellerProductsView.swift` | ⏳ Pending |
| `ReviewScreen.dart` | `ReviewViewModel`, `GetSellerReviewsUseCase`, `AddReviewUseCase` | `ReviewScreen.kt` | `ReviewView.swift` | ⏳ Pending |
| `BuyerScreen.dart` / `SellerScreen.dart` | `DashboardViewModel`, `GetInterestedBuyersUseCase` | `BuyerScreen.kt` / `SellerScreen.kt` | `BuyerView.swift` / `SellerView.swift` | ⏳ Pending |

---

### Phase 6: Subscriptions, Profile & Notifications (STATUS: ⏳ PENDING)

| Flutter Component (`mani/flutter/mro`) | KMP Shared Logic (`sharedLogic`) | Android Jetpack Compose (`androidApp`) | iOS SwiftUI (`iosApp`) | Status |
| :--- | :--- | :--- | :--- | :--- |
| `SubscriptionScreen.dart` | `SubscriptionViewModel`, `GetSubscriptionPlansUseCase`, `PurchaseSubscriptionUseCase` | `SubscriptionScreen.kt` | `SubscriptionView.swift` | ⏳ Pending |
| `ProfileScreen.dart` | `ProfileViewModel`, `GetProfileUseCase`, `UpdateProfileUseCase` | `ProfileScreen.kt` | `ProfileView.swift` | ⏳ Pending |
| `NotificationScreen.dart` / `NotificationDetailScreen.dart` | `NotificationViewModel`, `GetNotificationsUseCase` | `NotificationScreen.kt` | `NotificationView.swift` | ⏳ Pending |

---

## 5. Next Action Plan & Immediate Priorities

1. **Integrate Ktlint & Google Tink Security**:
   - Add `org.jlleitschuh.gradle.ktlint` plugin to project build configurations.
   - Update `AuthLocalDataSource` to utilize Google Tink AEAD encryption for stored tokens.

2. **Complete Service & Catalog Screens (Phase 2 remaining)**:
   - Implement `ServiceDetailScreen.kt` & `ProductListScreen.kt` in `androidApp`.
   - Wire up `GetServiceDetailUseCase` in `sharedLogic/feature/product`.

3. **Implement Search & Catalog Filter (Phase 3)**:
   - Create `sharedLogic/feature/search` module with `SearchViewModel` & `SearchContract`.
   - Build Jetpack Compose `SearchScreen.kt` with live debounced search and category chips.

4. **Implement Add & Edit Product Flow (Phase 3)**:
   - Port `AddProductRepository.dart` and `AddProductProvider.dart` to KMP domain use cases.
   - Build multi-step Compose form in `AddProductScreen.kt`.
