# Comprehensive KMP + Native UI Migration Plan (Clean Architecture, MVI/MVVM & Feature-wise Multi-module)

## Executive Summary

This document presents the complete architectural plan and phased migration strategy for migrating the **MRO (Maintenance, Repair, and Operations)** app from **Flutter** (`mani/flutter/mro`) to **Kotlin Multiplatform (KMP) with 100% Native UIs**.

The project follows:
* **Clean Architecture**: Strict separation of Data, Domain, and Presentation layers.
* **MVI (Model-View-Intent) & MVVM**: Unidirectional Data Flow (`UiState`, `UiIntent`, `UiEffect`) driven by KMP `ViewModel` and `StateFlow`.
* **Feature-Wise Multi-Modular Architecture**: Core modules for shared infrastructure (`network`, `datastore`, `model`) and dedicated feature modules (`auth`, `home`, `product`, `chat`, `subscription`, `profile`).
* **100% Native UIs**:
  * **Android**: Native Jetpack Compose (Material 3, Navigation Compose).
  * **iOS**: Native SwiftUI (Xcode project consuming KMP framework).

---

## 1. Modular Architecture Blueprint

```
/Users/mani/KMP/MRO
├── androidApp (Native Android App - Jetpack Compose UI)
├── iosApp (Native iOS Xcode Project - SwiftUI)
├── core/
│   ├── model/ (Domain Models, Common Result Types, Errors)
│   ├── network/ (Ktor HttpClient, WebSockets Engine, JSON Interceptors)
│   └── datastore/ (Multiplatform Settings, Encrypted Token Storage)
└── feature/
    ├── auth/ (Auth UseCases, AuthRepository, AuthViewModel, MVI States)
    ├── home/ (Home UseCases, HomeRepository, HomeViewModel, MVI States)
    ├── product/ (Product & Service UseCases, ProductRepository, ProductViewModel, MVI States)
    ├── chat/ (Chat & WebSocket UseCases, ChatRepository, ChatViewModel, MVI States)
    ├── subscription/ (Subscription UseCases, SubscriptionRepository, SubscriptionViewModel, MVI States)
    └── profile/ (Profile & Review UseCases, ProfileRepository, ProfileViewModel, MVI States)
```

```mermaid
graph TD
    subgraph App Layer [Native UI Runners]
        AndroidApp[:androidApp - Jetpack Compose]
        iOSApp[:iosApp - SwiftUI]
    end

    subgraph Feature Modules [Feature-Wise Shared Modules]
        AuthMod[:feature:auth]
        HomeMod[:feature:home]
        ProductMod[:feature:product]
        ChatMod[:feature:chat]
        SubMod[:feature:subscription]
        ProfileMod[:feature:profile]
    end

    subgraph Core Modules [Core Shared Infrastructure]
        CoreModel[:core:model - Domain Entities & Result]
        CoreNet[:core:network - Ktor HTTP & WebSockets]
        CoreData[:core:datastore - Settings & Security]
    end

    AndroidApp --> FeatureModules
    iOSApp --> FeatureModules

    AuthMod --> CoreModel & CoreNet & CoreData
    HomeMod --> CoreModel & CoreNet & CoreData
    ProductMod --> CoreModel & CoreNet & CoreData
    ChatMod --> CoreModel & CoreNet & CoreData
    SubMod --> CoreModel & CoreNet & CoreData
    ProfileMod --> CoreModel & CoreNet & CoreData
```

---

## 2. Layered Clean Architecture & MVI Pattern

Each feature module is structured into three distinct layers:

```
feature/<feature_name>/
├── data/
│   ├── model/ (DTOs with @Serializable)
│   ├── remote/ (Ktor API Services & Endpoints)
│   ├── mapper/ (DTO <-> Domain Entity Mappers)
│   └── repository/ (<Feature>RepositoryImpl)
├── domain/
│   ├── model/ (Immutable Pure Kotlin Domain Entities)
│   ├── repository/ (<Feature>Repository Interface)
│   └── usecase/ (Single-responsibility Use Cases / Interactors)
└── presentation/
    ├── <Feature>Contract.kt (UiState, UiIntent/Action, UiEffect)
    └── <Feature>ViewModel.kt (KMP ViewModel with StateFlow)
```

### MVI Unidirectional Data Flow Pattern

```mermaid
sequenceDiagram
    participant UI as Native UI (Compose / SwiftUI)
    participant VM as KMP ViewModel (MVVM)
    participant UC as UseCase (Domain Layer)
    participant Repo as Repository (Data Layer)

    UI->>VM: Sends UiIntent (e.g. AuthUiIntent.SubmitOtp)
    VM->>VM: Mutates UiState -> Loading
    VM->>UC: Executes UseCase (e.g. VerifyOtpUseCase)
    UC->>Repo: Requests Repository
    Repo-->>UC: Returns NetworkResult
    UC-->>VM: Returns Domain Result
    alt Success
        VM->>VM: Mutates UiState -> Success
        VM->>UI: Emits UiEffect (e.g. AuthUiEffect.NavigateToHome)
    else Error
        VM->>VM: Mutates UiState -> Error(message)
    end
    UI->>UI: Renders updated UiState / Handles UiEffect
```

#### MVI Contract Template Example (`AuthContract.kt`):

```kotlin
// 1. Immutable State representing UI
data class AuthUiState(
    val isLoading: Boolean = false,
    val mobileNumber: String = "",
    val countryCode: String = "IN",
    val otpCode: String = "",
    val error: String? = null
)

// 2. Intents / Actions sent from UI to ViewModel
sealed interface AuthUiIntent {
    data class OnMobileChanged(val number: String) : AuthUiIntent
    data class OnCountryCodeChanged(val code: String) : AuthUiIntent
    data object RequestOtp : AuthUiIntent
    data class SubmitOtp(val otp: String) : AuthUiIntent
}

// 3. One-off Side Effects emitted from ViewModel to UI
sealed interface AuthUiEffect {
    data object NavigateToOtpScreen : AuthUiEffect
    data object NavigateToHomeScreen : AuthUiEffect
    data class ShowToast(val message: String) : AuthUiEffect
}
```

---

## 3. Technology Stack Mapping (Flutter vs Clean KMP + Native UI)

| Functional Area | Flutter (`mani/flutter/mro`) | Android Native (`androidApp`) | iOS Native (`iosApp`) | Shared Engine (`core` + `feature`) |
| :--- | :--- | :--- | :--- | :--- |
| **UI Framework** | Flutter SDK (Dart) | **Native Jetpack Compose** | **Native SwiftUI** | N/A |
| **Architecture Pattern** | Provider (ChangeNotifier) | Clean Architecture + MVI | Clean Architecture + MVI | **Clean Arch + MVI ViewModels** |
| **State Container** | `ChangeNotifier` | `collectAsStateWithLifecycle()` | SwiftUI `@StateObject` / `@ObservedObject` | **KMP `ViewModel` + `StateFlow`** |
| **Dependency Injection** | Manual / Provider | `koin-android` / `koin-compose` | Koin Swift Interop | **`koin-core`** (Per-feature Koin modules) |
| **Networking (REST)** | `http: ^1.1.20` | N/A | N/A | **Ktor Client** (`OkHttp` / `Darwin`) |
| **WebSockets (Chat)** | `socket_io_client`, `stomp` | N/A | N/A | **Ktor WebSockets** |
| **Serialization** | Manual JSON parsing | N/A | N/A | **`kotlinx.serialization`** (`@Serializable`) |
| **Local Storage** | `shared_preferences` | N/A | N/A | **`multiplatform-settings`** |
| **Image Loading** | `cached_network_image` | **Coil3 Android** | **SwiftUI `AsyncImage`** / `Nuke` | N/A |
| **Payments** | `flutter_stripe` | Native **Stripe Android SDK** | Native **Stripe iOS SDK** | Shared Payment State / Callback |
| **Push Notifications** | `firebase_messaging` | **Android FCM Delegate** | **iOS APNs / FCM Delegate** | Shared Notification Models |

---

## 4. Feature Modules Checklist & Migration Plan

### 1. `:core:model` & `:core:network` & `:core:datastore`
- `NetworkResult<T>` wrapper (Success, Error, Loading).
- `NetworkClientFactory` configured with Ktor 3.1 JSON negotiation, logging, and WebSockets.
- `AuthLocalDataSource` using `MultiplatformSettings` for user session token, partyId, and country code.

### 2. `:feature:auth` (Authentication Feature)
- **Data**: `LoginResponseDTO`, `VerifyOtpResponseDTO`, `RegisterUserDetailResponseDTO`, `AuthRemoteDataSource`, `AuthRepositoryImpl`.
- **Domain**: `UserSession` entity, `AuthRepository` interface, `SendOtpUseCase`, `VerifyOtpUseCase`, `RegisterUserUseCase`, `CheckUserExistUseCase`.
- **Presentation**: `AuthContract` (`AuthUiState`, `AuthUiIntent`, `AuthUiEffect`), `AuthViewModel`.
- **Native UI**:
  - Android: `PhoneNumberScreen.kt`, `OTPScreen.kt`, `UserDetailsScreen.kt` in Jetpack Compose.
  - iOS: `PhoneNumberView.swift`, `OTPView.swift`, `UserDetailsView.swift` in SwiftUI.

### 3. `:feature:home` & `:feature:product` (Marketplace & Catalog)
- **Data**: `HomePageResponseDTO`, `ProductInfoDTO`, `CategoryDTO`, `NewProductListDTO`, `ProductRepositoryImpl`.
- **Domain**: `Product` entity, `Category` entity, `GetHomePageUseCase`, `GetProductInfoUseCase`, `SearchProductsUseCase`, `AddProductUseCase`.
- **Presentation**: `HomeContract` (`HomeUiState`, `HomeUiIntent`, `HomeUiEffect`), `HomeViewModel`, `ProductDetailViewModel`.
- **Native UI**:
  - Android: `HomeScreen.kt`, `ProductDetailsPage.kt`, `SearchScreen.kt`, `AddProductScreen.kt`.
  - iOS: `HomeView.swift`, `ProductDetailsView.swift`, `SearchView.swift`, `AddProductView.swift`.

### 4. `:feature:chat` (Real-time Messaging)
- **Data**: `ChatMessageDTO`, `ChatListDTO`, `ChatSocketService` (Ktor WebSockets), `ChatRepositoryImpl`.
- **Domain**: `ChatMessage` entity, `ChatSession` entity, `ConnectChatWebSocketUseCase`, `SendMessageUseCase`, `GetChatHistoryUseCase`.
- **Presentation**: `ChatContract` (`ChatUiState`, `ChatUiIntent`, `ChatUiEffect`), `ChatViewModel`.
- **Native UI**:
  - Android: `ChatListScreen.kt`, `ChatScreen.kt`.
  - iOS: `ChatListView.swift`, `ChatView.swift`.

### 5. `:feature:subscription` (Seller Subscription Plans)
- **Data**: `SubscriptionPlanDTO`, `SubscriptionRepositoryImpl`.
- **Domain**: `SubscriptionPlan` entity, `GetSubscriptionPlansUseCase`, `CreateSubscriptionUseCase`.
- **Presentation**: `SubscriptionContract` (`SubscriptionUiState`, `SubscriptionUiIntent`), `SubscriptionViewModel`.
- **Native UI**: `SubscriptionScreen.kt` (Android Compose) & `SubscriptionView.swift` (iOS SwiftUI).

### 6. `:feature:profile` (User Profile & Reviews)
- **Data**: `ProfileDTO`, `ReviewDTO`, `ProfileRepositoryImpl`.
- **Domain**: `UserProfile` entity, `GetProfileUseCase`, `UpdateProfileUseCase`, `FollowSellerUseCase`.
- **Presentation**: `ProfileContract`, `ProfileViewModel`.
- **Native UI**: `ProfileScreen.kt` & `ProfileView.swift`.
