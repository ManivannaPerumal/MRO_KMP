package org.example.mro.sharedLogic.core.datastore

import com.russhwolf.settings.Settings
import com.russhwolf.settings.set

class AuthLocalDataSource(private val settings: Settings) {

    companion object {
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_AUTH_TOKEN = "auth_token"
        private const val KEY_PARTY_ID = "party_id"
        private const val KEY_MOBILE_NUMBER = "mobile_number"
        private const val KEY_COUNTRY_CODE = "country_code"
        private const val KEY_CURRENCY_CODE = "currency_code"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_EMAIL_ID = "email_id"
        private const val KEY_ROLE = "user_role"
        private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
    }

    var isLoggedIn: Boolean
        get() = settings.getBoolean(KEY_IS_LOGGED_IN, false)
        set(value) = settings.set(KEY_IS_LOGGED_IN, value)

    var authToken: String
        get() = settings.getString(KEY_AUTH_TOKEN, "")
        set(value) = settings.set(KEY_AUTH_TOKEN, value)

    var partyId: String
        get() = settings.getString(KEY_PARTY_ID, "")
        set(value) = settings.set(KEY_PARTY_ID, value)

    var mobileNumber: String
        get() = settings.getString(KEY_MOBILE_NUMBER, "")
        set(value) = settings.set(KEY_MOBILE_NUMBER, value)

    var countryCode: String
        get() = settings.getString(KEY_COUNTRY_CODE, "IN")
        set(value) = settings.set(KEY_COUNTRY_CODE, value)

    var currencyCode: String
        get() = settings.getString(KEY_CURRENCY_CODE, "INR")
        set(value) = settings.set(KEY_CURRENCY_CODE, value)

    var userName: String
        get() = settings.getString(KEY_USER_NAME, "")
        set(value) = settings.set(KEY_USER_NAME, value)

    var emailId: String
        get() = settings.getString(KEY_EMAIL_ID, "")
        set(value) = settings.set(KEY_EMAIL_ID, value)

    var userRole: String
        get() = settings.getString(KEY_ROLE, "")
        set(value) = settings.set(KEY_ROLE, value)

    var isBiometricEnabled: Boolean
        get() = settings.getBoolean(KEY_BIOMETRIC_ENABLED, false)
        set(value) = settings.set(KEY_BIOMETRIC_ENABLED, value)

    fun saveUserSession(
        token: String,
        partyId: String,
        mobile: String,
        name: String = "",
        email: String = "",
        country: String = "IN",
        currency: String = "INR",
        role: String = ""
    ) {
        this.authToken = token
        this.partyId = partyId
        this.mobileNumber = mobile
        this.userName = name
        this.emailId = email
        this.countryCode = country
        this.currencyCode = currency
        this.userRole = role
        this.isLoggedIn = true
    }

    fun clearSession() {
        settings.remove(KEY_IS_LOGGED_IN)
        settings.remove(KEY_AUTH_TOKEN)
        settings.remove(KEY_PARTY_ID)
        settings.remove(KEY_MOBILE_NUMBER)
        settings.remove(KEY_USER_NAME)
        settings.remove(KEY_EMAIL_ID)
        settings.remove(KEY_ROLE)
    }
}
