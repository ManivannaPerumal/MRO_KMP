import SwiftUI
import SharedLogic

struct OTPView: View {
    let mobileNumber: String
    let countryCode: String
    var onNavigateToHome: () -> Void
    var onNavigateToUserDetail: () -> Void

    @State private var otpCode: String = ""
    @State private var isLoading: Bool = false
    @State private var errorMessage: String? = nil

    var body: some View {
        VStack(spacing: 20) {
            Spacer()

            Text("Verification Code")
                .font(.system(size: 24, weight: .bold))

            Text("Enter the 4-digit code sent to +\(countryCode) \(mobileNumber)")
                .font(.system(size: 14))
                .foregroundColor(.gray)
                .multilineTextAlignment(.center)

            TextField("OTP Code", text: $otpCode)
                .keyboardType(.numberPad)
                .padding()
                .background(Color(.systemGray6))
                .cornerRadius(10)

            if let error = errorMessage {
                Text(error)
                    .foregroundColor(.red)
                    .font(.caption)
            }

            Button(action: {
                isLoading = true
                let repository = AuthRepositoryImpl(
                    remoteDataSource: AuthRemoteDataSource(client: NetworkClientFactory().createHttpClient()),
                    localDataSource: AuthLocalDataSource(settings: Settings())
                )
                let useCase = VerifyOtpUseCase(repository: repository)
                Task {
                    let result = try? await useCase.invoke(mobileNumber: mobileNumber, countryCode: countryCode, otp: otpCode)
                    DispatchQueue.main.async {
                        isLoading = false
                        if let session = (result as? NetworkResultSuccess<UserSession>)?.data {
                            if session.isRegistered {
                                onNavigateToHome()
                            } else {
                                onNavigateToUserDetail()
                            }
                        } else {
                            errorMessage = "Invalid OTP code"
                        }
                    }
                }
            }) {
                HStack {
                    if isLoading {
                        ProgressView()
                            .progressViewStyle(CircularProgressViewStyle(tint: .white))
                    } else {
                        Text("Verify & Continue")
                            .font(.system(size: 16, weight: .semibold))
                    }
                }
                .frame(maxWidth: .infinity)
                .padding()
                .background(Color(red: 0.29, green: 0.718, blue: 0.714))
                .foregroundColor(.white)
                .cornerRadius(10)
            }
            .disabled(otpCode.count < 4 || isLoading)

            Spacer()
        }
        .padding(24)
    }
}
