import SwiftUI
import SharedLogic

enum AppRoute: Hashable {
    case splash
    case phoneNumber
    case forgotPassword
    case otp(mobile: String, country: String)
    case userDetail
    case home
    case productDetail(id: String)
}

struct ContentView: View {
    @State private var navigationPath = NavigationPath()
    @StateObject private var authViewModel = ObservableAuthViewModel()

    var body: some View {
        NavigationStack(path: $navigationPath) {
            SplashView(
                onNavigateToHome: {
                    navigationPath.append(AppRoute.home)
                },
                onNavigateToAuth: {
                    navigationPath.append(AppRoute.phoneNumber)
                }
            )
            .navigationDestination(for: AppRoute.self) { route in
                switch route {
                case .splash:
                    SplashView(
                        onNavigateToHome: { navigationPath.append(AppRoute.home) },
                        onNavigateToAuth: { navigationPath.append(AppRoute.phoneNumber) }
                    )
                case .phoneNumber:
                    PhoneNumberView(
                        viewModel: authViewModel,
                        onNavigateToOtp: { mobile, country in
                            navigationPath.append(AppRoute.otp(mobile: mobile, country: country))
                        },
                        onNavigateToHome: {
                            navigationPath.append(AppRoute.home)
                        },
                        onNavigateToForgotPassword: {
                            navigationPath.append(AppRoute.forgotPassword)
                        }
                    )
                case .forgotPassword:
                    ForgotPasswordView(
                        viewModel: authViewModel,
                        onNavigateToOtp: { m, c in
                            navigationPath.append(AppRoute.otp(mobile: m, country: c))
                        },
                        onBack: {
                            navigationPath.removeLast()
                        }
                    )
                case .otp(let mobile, let country):
                    OTPView(
                        mobileNumber: mobile,
                        countryCode: country,
                        onNavigateToHome: {
                            navigationPath.append(AppRoute.home)
                        },
                        onNavigateToUserDetail: {
                            navigationPath.append(AppRoute.userDetail)
                        }
                    )
                case .userDetail:
                    UserDetailsView(
                        onNavigateToHome: {
                            navigationPath.append(AppRoute.home)
                        }
                    )
                case .home:
                    HomeView(
                        onSelectProduct: { productId in
                            navigationPath.append(AppRoute.productDetail(id: productId))
                        },
                        onLogout: {
                            navigationPath = NavigationPath()
                            navigationPath.append(AppRoute.phoneNumber)
                        }
                    )
                case .productDetail(let id):
                    ProductDetailView(
                        productId: id,
                        onBack: {
                            navigationPath.removeLast()
                        }
                    )
                }
            }
        }
    }
}

struct ContentView_Previews: PreviewProvider {
    static var previews: some View {
        ContentView()
    }
}
