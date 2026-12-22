# Comprehensive KMP + Native UI Migration Plan (Clean Architecture, MVI/MVVM & Feature-wise Multi-module)

## Executive Summary

This document presents the updated architectural plan and phased migration roadmap for porting the **MRO (Maintenance, Repair, and Operations)** application from **Flutter** (`/Users/mani/flutter/mro`) to **Kotlin Multiplatform (KMP) with 100% Native UIs**.

The target architecture follows:
* **Clean Architecture**: Strict separation of Data, Domain, and Presentation layers.
* **MVI (Model-View-Intent) & MVVM**: Unidirectional Data Flow (`UiState`, `UiIntent`, `UiEffect`) driven by KMP `ViewModel` and `StateFlow`.
* **Feature-Wise Modular Shared Logic**: `sharedLogic` containing core infrastructure (`core/network`, `core/datastore`, `core/model`) and feature domains (`auth`, `home`, `product`, `search`, `chat`, `profile`, `subscription`, `notification`).
* **100% Native UIs**:
  * **Android**: Native Jetpack Compose (`androidApp` with Material 3, Navigation Compose).
  * **iOS**: Native SwiftUI (`iosApp` consuming KMP shared framework via Swift/Koin interop).

---

## 1. Architecture & Core Infrastructure

```
/Users/mani/KMP/MRO
├── androidApp (Native Android - Jetpack Compose)
├── iosApp (Native iOS - SwiftUI Xcode Project)
└── sharedLogic/
    ├── core/
    │   ├── datastore/ (AuthLocalDataSource, Multiplatform Settings)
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

    AndroidApp --> FeatureSharedModules
    iOSApp --> FeatureSharedModules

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

## 1.1 Mandatory Architectural Rule: Shared KMP ViewModel & State Flow Across Platforms

All features in this project MUST strictly follow Option 2 (Shared KMP ViewModel & StateFlow):

1. **Single Source of Truth**: All UI State (`UiState`), UI Intents (`UiIntent`), and Side Effects (`UiEffect`) reside in KMP ViewModels (`sharedLogic/feature/.../presentation`).
2. **Android Architecture**: `androidApp` connects Jetpack Compose to KMP ViewModels using Koin scoped to flow navigation graphs (`koinViewModel(viewModelStoreOwner = parentEntry)`).
3. **iOS Architecture**: `iosApp` wraps KMP ViewModels in Swift `ObservableObject` (`ObservableViewModel` created via `KoinHelper().get<Feature>ViewModel()`) and injects them as `@StateObject` / `@ObservedObject` across SwiftUI screens.
4. **Zero Navigation Parameter Passing**: Screens within the same feature flow MUST observe the shared KMP ViewModel instance. Do NOT pass user-entered form data, country codes, or phone numbers over URL/query navigation parameters.

---

## 2. Technology Stack Mapping (Flutter vs Clean KMP + Native UI)

| Functional Area | Flutter Reference (`mani/flutter/mro`) | Android Native (`androidApp`) | iOS Native (`iosApp`) | Shared Engine (`sharedLogic`) |
| :--- | :--- | :--- | :--- | :--- |
| **UI Framework** | Flutter SDK (Dart) | **Native Jetpack Compose** | **Native SwiftUI** | N/A |
| **Architecture Pattern** | Provider (`ChangeNotifier`) | Clean Architecture + MVI | Clean Architecture + MVI | **Clean Arch + MVI ViewModels** |
| **State Container** | `ChangeNotifier` | `collectAsState()` | `@StateObject` / `@ObservedObject` | **KMP `ViewModel` + `StateFlow`** |
| **Dependency Injection** | Manual / Provider | `koin-android` / `koin-compose` | Koin Swift Interop | **`koin-core`** |
| **Networking (REST)** | `http: ^1.1.20` | N/A | N/A | **Ktor Client 3.1** (`OkHttp` / `Darwin`) |
| **WebSockets (Chat)** | `socket_io_client`, `stomp` | N/A | N/A | **Ktor WebSockets Engine** |
| **Serialization** | Manual JSON parsing | N/A | N/A | **`kotlinx.serialization`** (`@Serializable`) |
| **Local Storage** | `shared_preferences` | N/A | N/A | **`multiplatform-settings`** |
| **Image Loading** | `cached_network_image` | **Coil3 Android** | **SwiftUI `AsyncImage`** | N/A |

---

## 3. Comprehensive Flutter to KMP Feature Mapping & Migration Status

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
| `HomePage.dart` / `HomeScreen.dart` | `HomeViewModel`, `GetHomePageUseCase` | `HomeScreen.kt` | `HomeView.swift` | ✅ Completed |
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

## 4. Next Action Plan & Immediate Priorities

1. **Complete Service & Catalog Screens (Phase 2 remaining)**:
   - Implement `ServiceDetailScreen.kt` & `ProductListScreen.kt` in `androidApp`.
   - Wire up `GetServiceDetailUseCase` in `sharedLogic/feature/product`.

2. **Implement Search & Catalog Filter (Phase 3)**:
   - Create `sharedLogic/feature/search` module with `SearchViewModel` & `SearchContract`.
   - Build Jetpack Compose `SearchScreen.kt` with live debounced search and category chips.

3. **Implement Add & Edit Product Flow (Phase 3)**:
   - Port `AddProductRepository.dart` and `AddProductProvider.dart` to KMP domain use cases.
   - Build multi-step Compose form in `AddProductScreen.kt`.

4. **WebSockets & Real-time Messaging (Phase 4)**:
   - Setup Ktor WebSockets engine in `sharedLogic/core/network`.
   - Build `ChatListScreen.kt` & `ChatScreen.kt`.
