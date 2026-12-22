import SwiftUI
import SharedLogic

struct PhoneNumberView: View {
    @ObservedObject var viewModel: ObservableAuthViewModel
    var onNavigateToOtp: (String, String) -> Void
    var onNavigateToHome: () -> Void
    var onNavigateToForgotPassword: () -> Void

    @State private var showCountryPickerSheet: Bool = false

    enum Field: Hashable {
        case phone
        case email
        case password
    }

    @FocusState private var focusedField: Field?

    var body: some View {
        let state = viewModel.state

        ScrollView {
            VStack(spacing: 20) {
                Spacer(minLength: 20)

                Image("logo")
                    .resizable()
                    .scaledToFit()
                    .frame(width: 165, height: 165)

                Text("Welcome")
                    .font(.system(size: 28, weight: .bold))
                    .foregroundColor(Color(red: 0.039, green: 0.247, blue: 0.459))

                Text(state.userExists ? "Welcome back! Enter password to login." : "Enter your details to proceed")
                    .font(.system(size: 14))
                    .foregroundColor(.gray)

                Spacer(minLength: 10)

                // Country Selector Button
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

                // Mobile Number Input with Prefix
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
                        .focused($focusedField, equals: .phone)
                    }
                    .padding()
                    .background(Color(.systemGray6))
                    .cornerRadius(10)
                }

                // Dynamic Input: Email if new, Password if existing user
                if !state.userExists {
                    VStack(alignment: .leading, spacing: 6) {
                        Text("Email Address (Optional)")
                            .font(.system(size: 14, weight: .semibold))

                        TextField("Enter email address", text: Binding(
                            get: { state.email },
                            set: { viewModel.onIntent(AuthUiIntentOnEmailChanged(email: $0)) }
                        ))
                        .keyboardType(.emailAddress)
                        .focused($focusedField, equals: .email)
                        .padding()
                        .background(Color(.systemGray6))
                        .cornerRadius(10)
                    }
                } else {
                    VStack(alignment: .leading, spacing: 6) {
                        Text("Password")
                            .font(.system(size: 14, weight: .semibold))

                        SecureField("Enter password", text: Binding(
                            get: { state.password },
                            set: { viewModel.onIntent(AuthUiIntentOnPasswordChanged(password: $0)) }
                        ))
                        .focused($focusedField, equals: .password)
                        .padding()
                        .background(Color(.systemGray6))
                        .cornerRadius(10)

                        HStack {
                            Spacer()
                            Button(action: {
                                viewModel.onIntent(AuthUiIntentOnForgotPasswordClicked.shared)
                            }) {
                                Text("Forgot Password?")
                                    .font(.system(size: 13, weight: .bold))
                                    .underline()
                                    .foregroundColor(Color(red: 0.29, green: 0.718, blue: 0.714))
                            }
                        }
                        .padding(.top, 4)
                    }
                }

                if let error = state.error {
                    Text(error)
                        .foregroundColor(.red)
                        .font(.caption)
                }

                Spacer(minLength: 20)

                // Submit Button
                Button(action: {
                    viewModel.onIntent(AuthUiIntentSubmitPhoneOrCheckUser.shared)
                }) {
                    HStack {
                        if state.isLoading {
                            ProgressView()
                                .progressViewStyle(CircularProgressViewStyle(tint: .white))
                        } else {
                            Text(state.userExists ? "Login" : "Proceed")
                                .font(.system(size: 16, weight: .bold))
                        }
                    }
                    .frame(maxWidth: .infinity)
                    .padding()
                    .background(Color(red: 0.29, green: 0.718, blue: 0.714))
                    .foregroundColor(.white)
                    .cornerRadius(10)
                }
                .disabled(state.selectedCountry == nil || state.mobileNumber.count < 7 || state.isLoading)

                Spacer()
            }
            .padding(24)
        }
        .onAppear {
            viewModel.onIntent(AuthUiIntentLoadCountryCodes.shared)
            viewModel.observeEffects { effect in
                if effect is AuthUiEffectNavigateToOtpScreen {
                    onNavigateToOtp(state.mobileNumber, state.countryCode)
                } else if effect is AuthUiEffectNavigateToHomeScreen {
                    onNavigateToHome()
                } else if effect is AuthUiEffectNavigateToForgotPasswordScreen {
                    onNavigateToForgotPassword()
                }
            }
        }
        .onChange(of: state.userExists) { exists in
            if exists {
                focusedField = .password
            } else {
                if state.mobileNumber.count < 10 {
                    focusedField = nil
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
                    DispatchQueue.main.asyncAfter(deadline: .now() + 0.3) {
                        focusedField = .phone
                    }
                },
                onCancel: {
                    showCountryPickerSheet = false
                    viewModel.onIntent(AuthUiIntentOnCountrySearchQueryChanged(query: ""))
                }
            )
        }
    }
}

struct CountryPickerSheet: View {
    let countries: [CountryCode]
    @Binding var searchQuery: String
    let onSelectCountry: (CountryCode) -> Void
    let onCancel: () -> Void

    var body: some View {
        NavigationView {
            List(countries, id: \.countryCode) { country in
                Button(action: {
                    onSelectCountry(country)
                }) {
                    HStack {
                        Text(country.countryName)
                            .foregroundColor(.primary)
                        Spacer()
                        Text("+\(country.countryCode)")
                            .foregroundColor(.gray)
                    }
                }
            }
            .searchable(text: $searchQuery, prompt: "Search country...")
            .navigationTitle("Select Country")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") {
                        onCancel()
                    }
                }
            }
        }
    }
}
