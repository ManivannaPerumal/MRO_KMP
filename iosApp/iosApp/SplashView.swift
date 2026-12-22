import SwiftUI
import SharedLogic

struct SplashView: View {
    var onNavigateToHome: () -> Void
    var onNavigateToAuth: () -> Void

    var body: some View {
        ZStack {
            Color.white
                .ignoresSafeArea()

            VStack {
                Image("logo")
                    .resizable()
                    .aspectRatio(contentMode: .fit)
                    .frame(maxWidth: .infinity)
                    .frame(height: 300)
                    .padding(.horizontal, 32)
            }
        }
        .onAppear {
            DispatchQueue.main.asyncAfter(deadline: .now() + 1.5) {
                let authLocal = AuthLocalDataSource(settings: Settings())
                if authLocal.isLoggedIn {
                    onNavigateToHome()
                } else {
                    onNavigateToAuth()
                }
            }
        }
    }
}
