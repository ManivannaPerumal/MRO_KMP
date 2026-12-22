import SwiftUI
import SharedLogic

struct UserDetailsView: View {
    var onNavigateToHome: () -> Void

    @State private var name: String = ""
    @State private var email: String = ""
    @State private var address: String = ""
    @State private var city: String = ""
    @State private var pincode: String = ""
    @State private var password: String = ""
    @State private var isTermsAccepted: Bool = false
    @State private var isLoading: Bool = false
    @State private var errorMessage: String? = nil

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                Text("Create Your Account")
                    .font(.system(size: 26, weight: .bold))

                Text("Please enter your details to complete registration")
                    .font(.system(size: 14))
                    .foregroundColor(.gray)

                VStack(alignment: .leading, spacing: 6) {
                    Text("Full Name")
                        .font(.system(size: 14, weight: .bold))
                    TextField("Enter full name", text: $name)
                        .padding()
                        .background(Color(.systemGray6))
                        .cornerRadius(10)
                }

                VStack(alignment: .leading, spacing: 6) {
                    Text("Email Address")
                        .font(.system(size: 14, weight: .bold))
                    TextField("Enter email address", text: $email)
                        .keyboardType(.emailAddress)
                        .padding()
                        .background(Color(.systemGray6))
                        .cornerRadius(10)
                }

                VStack(alignment: .leading, spacing: 6) {
                    Text("Address")
                        .font(.system(size: 14, weight: .bold))
                    TextField("Enter address", text: $address)
                        .padding()
                        .background(Color(.systemGray6))
                        .cornerRadius(10)
                }

                VStack(alignment: .leading, spacing: 6) {
                    Text("City")
                        .font(.system(size: 14, weight: .bold))
                    TextField("Enter city", text: $city)
                        .padding()
                        .background(Color(.systemGray6))
                        .cornerRadius(10)
                }

                VStack(alignment: .leading, spacing: 6) {
                    Text("PinCode")
                        .font(.system(size: 14, weight: .bold))
                    TextField("Enter pincode", text: $pincode)
                        .keyboardType(.numberPad)
                        .padding()
                        .background(Color(.systemGray6))
                        .cornerRadius(10)
                }

                VStack(alignment: .leading, spacing: 6) {
                    Text("Password")
                        .font(.system(size: 14, weight: .bold))
                    SecureField("Enter password (min 5 chars)", text: $password)
                        .padding()
                        .background(Color(.systemGray6))
                        .cornerRadius(10)
                }

                Toggle(isOn: $isTermsAccepted) {
                    HStack(spacing: 4) {
                        Text("I Agree with")
                            .font(.system(size: 13))
                        Text("Terms & Conditions")
                            .font(.system(size: 13, weight: .bold))
                            .foregroundColor(.blue)
                            .underline()
                    }
                }
                .padding(.vertical, 8)

                if let error = errorMessage {
                    Text(error)
                        .foregroundColor(.red)
                        .font(.caption)
                }

                Button(action: {
                    validateAndRegister()
                }) {
                    HStack {
                        if isLoading {
                            ProgressView()
                                .progressViewStyle(CircularProgressViewStyle(tint: .white))
                        } else {
                            Text("Register & Proceed")
                                .font(.system(size: 16, weight: .semibold))
                        }
                    }
                    .frame(maxWidth: .infinity)
                    .padding()
                    .background(Color(red: 0.29, green: 0.718, blue: 0.714))
                    .foregroundColor(.white)
                    .cornerRadius(10)
                }
                .disabled(isLoading)
            }
            .padding(24)
        }
        .navigationTitle("Registration")
        .navigationBarTitleDisplayMode(.inline)
    }

    private func validateAndRegister() {
        guard !name.trimmingCharacters(in: .whitespaces).isEmpty, name.count >= 2 else {
            errorMessage = "Please enter name (at least 2 characters)"
            return
        }
        guard !email.trimmingCharacters(in: .whitespaces).isEmpty else {
            errorMessage = "Please enter email address"
            return
        }
        guard !address.trimmingCharacters(in: .whitespaces).isEmpty, address.count >= 2 else {
            errorMessage = "Please enter address (at least 2 characters)"
            return
        }
        guard !city.trimmingCharacters(in: .whitespaces).isEmpty, city.count >= 2 else {
            errorMessage = "Please enter city (at least 2 characters)"
            return
        }
        guard !pincode.trimmingCharacters(in: .whitespaces).isEmpty, pincode.count >= 2 else {
            errorMessage = "Please enter pincode (at least 2 characters)"
            return
        }
        guard !password.trimmingCharacters(in: .whitespaces).isEmpty, password.count >= 5 else {
            errorMessage = "Password must be at least 5 characters long"
            return
        }
        guard isTermsAccepted else {
            errorMessage = "Please accept Terms and Conditions"
            return
        }

        isLoading = true
        errorMessage = nil

        let localDataSource = AuthLocalDataSource(settings: Settings())
        let repository = AuthRepositoryImpl(
            remoteDataSource: AuthRemoteDataSource(client: NetworkClientFactory().createHttpClient()),
            localDataSource: localDataSource
        )
        let useCase = RegisterUserUseCase(repository: repository)

        Task {
            let result = try? await useCase.invoke(
                name: name,
                mobileNumber: localDataSource.mobileNumber,
                countryCode: localDataSource.countryCode,
                currencyCode: localDataSource.currencyCode,
                email: email,
                address: address,
                city: city,
                pincode: pincode,
                password: password,
                isTermsAccepted: isTermsAccepted,
                userType: "buyer"
            )
            DispatchQueue.main.async {
                isLoading = false
                if (result as? NetworkResultSuccess<UserSession>) != nil {
                    onNavigateToHome()
                } else if let err = (result as? NetworkResultError) {
                    errorMessage = err.message
                } else {
                    errorMessage = "Registration failed"
                }
            }
        }
    }
}
