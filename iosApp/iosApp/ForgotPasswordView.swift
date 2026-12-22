import SwiftUI
import SharedLogic

struct ForgotPasswordView: View {
    @ObservedObject var viewModel: ObservableAuthViewModel
    var onNavigateToOtp: (String, String) -> Void
    var onBack: () -> Void

    @State private var showPassword: Bool = false
    @State private var showConfirmPassword: Bool = false
    @State private var showCountryPickerSheet: Bool = false

    var body: some View {
        let state = viewModel.state

        ScrollView {
            VStack(alignment: .leading, spacing: 20) {
                // Header
                VStack(alignment: .leading, spacing: 8) {
                    Text("Forgot Password")
                        .font(.system(size: 26, weight: .bold))
                        .foregroundColor(Color(red: 0.039, green: 0.247, blue: 0.459))

                    Text(stepSubtitle(step: Int(state.forgotPasswordStep)))
                        .font(.system(size: 13))
                        .foregroundColor(.gray)
                }
                .padding(.top, 10)

                VStack(alignment: .leading, spacing: 16) {
                    if state.forgotPasswordStep == 1 {
                        // Step 1: Country, Mobile, Email
                        VStack(alignment: .leading, spacing: 6) {
                            Text("Select Country")
                                .font(.system(size: 14, weight: .semibold))

                            Button(action: {
                                if state.countryCodes.isEmpty {
                                    viewModel.onIntent(AuthUiIntentLoadCountryCodes.shared)
                                }
                                showCountryPickerSheet = true
                            }) {
                                HStack {
                                    Text(state.selectedCountry?.countryName ?? "Select Country")
                                        .foregroundColor(state.selectedCountry == nil ? .gray : .primary)
                                    Spacer()
                                    Image(systemName: "chevron.down")
                                        .foregroundColor(.gray)
                                }
                                .padding()
                                .background(Color(.systemGray6))
                                .cornerRadius(10)
                            }
                        }

                        VStack(alignment: .leading, spacing: 6) {
                            Text("Mobile Number")
                                .font(.system(size: 14, weight: .semibold))

                            HStack {
                                Text(state.selectedCountry != nil ? "+\(state.countryCode)" : "+")
                                    .font(.system(size: 15, weight: .bold))
                                    .foregroundColor(Color(red: 0.29, green: 0.718, blue: 0.714))

                                Divider()
                                    .frame(height: 20)

                                TextField("Enter mobile number", text: Binding(
                                    get: { state.mobileNumber },
                                    set: { viewModel.onIntent(AuthUiIntentOnMobileChanged(number: $0)) }
                                ))
                                .keyboardType(.phonePad)
                            }
                            .padding()
                            .background(Color(.systemGray6))
                            .cornerRadius(10)
                        }

                        VStack(alignment: .leading, spacing: 6) {
                            Text("Email Address (Optional)")
                                .font(.system(size: 14, weight: .semibold))

                            TextField("Enter email address", text: Binding(
                                get: { state.email },
                                set: { viewModel.onIntent(AuthUiIntentOnEmailChanged(email: $0)) }
                            ))
                            .keyboardType(.emailAddress)
                            .padding()
                            .background(Color(.systemGray6))
                            .cornerRadius(10)
                        }
                    } else if state.forgotPasswordStep == 2 {
                        // Step 2: OTP Verification
                        VStack(alignment: .leading, spacing: 6) {
                            Text("Enter 6-Digit OTP")
                                .font(.system(size: 14, weight: .semibold))

                            TextField("Enter OTP", text: Binding(
                                get: { state.otpCode },
                                set: { viewModel.onIntent(AuthUiIntentOnOtpCodeChanged(otp: $0)) }
                            ))
                            .keyboardType(.numberPad)
                            .padding()
                            .background(Color(.systemGray6))
                            .cornerRadius(10)
                        }
                    } else if state.forgotPasswordStep == 3 {
                        // Step 3: Password & Confirm Password
                        VStack(alignment: .leading, spacing: 6) {
                            Text("New Password")
                                .font(.system(size: 14, weight: .semibold))

                            HStack {
                                if showPassword {
                                    TextField("Enter new password", text: Binding(
                                        get: { state.password },
                                        set: { viewModel.onIntent(AuthUiIntentOnPasswordChanged(password: $0)) }
                                    ))
                                } else {
                                    SecureField("Enter new password", text: Binding(
                                        get: { state.password },
                                        set: { viewModel.onIntent(AuthUiIntentOnPasswordChanged(password: $0)) }
                                    ))
                                }
                                Button(action: { showPassword.toggle() }) {
                                    Image(systemName: showPassword ? "eye.slash" : "eye")
                                        .foregroundColor(.gray)
                                }
                            }
                            .padding()
                            .background(Color(.systemGray6))
                            .cornerRadius(10)
                        }

                        VStack(alignment: .leading, spacing: 6) {
                            Text("Confirm Password")
                                .font(.system(size: 14, weight: .semibold))

                            HStack {
                                if showConfirmPassword {
                                    TextField("Re-enter new password", text: Binding(
                                        get: { state.confirmPassword },
                                        set: { viewModel.onIntent(AuthUiIntentOnConfirmPasswordChanged(confirmPassword: $0)) }
                                    ))
                                } else {
                                    SecureField("Re-enter new password", text: Binding(
                                        get: { state.confirmPassword },
                                        set: { viewModel.onIntent(AuthUiIntentOnConfirmPasswordChanged(confirmPassword: $0)) }
                                    ))
                                }
                                Button(action: { showConfirmPassword.toggle() }) {
                                    Image(systemName: showConfirmPassword ? "eye.slash" : "eye")
                                        .foregroundColor(.gray)
                                }
                            }
                            .padding()
                            .background(Color(.systemGray6))
                            .cornerRadius(10)
                        }
                    }

                    if let error = state.error {
                        Text(error)
                            .foregroundColor(.red)
                            .font(.caption)
                    }

                    Spacer(minLength: 20)

                    // Action Button
                    Button(action: {
                        if state.forgotPasswordStep == 1 {
                            viewModel.onIntent(AuthUiIntentSendForgotPasswordOtp.shared)
                        } else if state.forgotPasswordStep == 2 {
                            viewModel.onIntent(AuthUiIntentVerifyForgotPasswordOtp.shared)
                        } else if state.forgotPasswordStep == 3 {
                            viewModel.onIntent(AuthUiIntentSubmitChangePassword.shared)
                        }
                    }) {
                        HStack {
                            if state.isLoading {
                                ProgressView()
                                    .progressViewStyle(CircularProgressViewStyle(tint: .white))
                            } else {
                                Text(buttonTitle(step: Int(state.forgotPasswordStep)))
                                    .font(.system(size: 16, weight: .bold))
                            }
                        }
                        .frame(maxWidth: .infinity)
                        .padding()
                        .background(Color(red: 0.29, green: 0.718, blue: 0.714))
                        .foregroundColor(.white)
                        .cornerRadius(10)
                    }
                    .disabled(state.isLoading)
                }
            }
            .padding(24)
        }
        .onAppear {
            viewModel.onIntent(AuthUiIntentLoadCountryCodes.shared)
            viewModel.observeEffects { effect in
                if effect is AuthUiEffectPasswordChangedSuccess {
                    onBack()
                }
            }
        }
        .sheet(isPresented: $showCountryPickerSheet) {
            CountryPickerSheet(
                countries: state.filteredCountryCodes,
                searchQuery: Binding(
                    get: { state.countrySearchQuery },
                    set: { viewModel.onIntent(AuthUiIntentOnCountrySearchQueryChanged(query: $0)) }
                ),
                onSelectCountry: { country in
                    viewModel.onIntent(AuthUiIntentSelectCountry(country: country))
                    showCountryPickerSheet = false
                },
                onCancel: {
                    showCountryPickerSheet = false
                    viewModel.onIntent(AuthUiIntentOnCountrySearchQueryChanged(query: ""))
                }
            )
        }
    }

    private func stepSubtitle(step: Int) -> String {
        switch step {
        case 1:
            return "Enter your registered details to reset password"
        case 2:
            return "Enter 6-digit verification code sent to +\(viewModel.state.countryCode) \(viewModel.state.mobileNumber)"
        case 3:
            return "Create a new password for your account"
        default:
            return "Enter details to reset password"
        }
    }

    private func buttonTitle(step: Int) -> String {
        switch step {
        case 1:
            return "Send OTP"
        case 2:
            return "Confirm"
        case 3:
            return "Confirm"
        default:
            return "Submit"
        }
    }
}
