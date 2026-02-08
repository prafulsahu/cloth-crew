package com.socialseller.newclothcrew.utility

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import androidx.core.content.edit

@Singleton
class PreferenceManager @Inject constructor(
    @ApplicationContext private val context: Context
){

    private val prefs = context.getSharedPreferences("clothcrew_prefs", Context.MODE_PRIVATE)

    fun saveToken(token: String) {
        prefs.edit { putString("jwt_token", token) }
    }

    fun getToken(): String? = prefs.getString("jwt_token", null)

    fun savePhone(phone: String) {
        prefs.edit { putString("phone", phone) }
    }

    fun getPhone(): String? = prefs.getString("phone", null)

    var email : String?
        get() = prefs.getString("email", null)
        set(value) = prefs.edit { putString("email", value) }

    fun clear() {
        prefs.edit { clear() }
    }

    // 🔹 Add login status
    var isLoggedIn: Boolean
        get() = prefs.getBoolean("is_logged_in", false)
        set(value) = prefs.edit { putBoolean("is_logged_in", value) }

    var isPremiumMember: Boolean
        get() = prefs.getBoolean("is_premium_member", false)
        set(value) = prefs.edit { putBoolean("is_premium_member", value) }

    var planName : String?
        get() = prefs.getString("plan_name", null)
        set(value) = prefs.edit { putString("plan_name", value) }

    // 🔹 Add profile completion status
    var isProfileCompleted: Boolean
        get() = prefs.getBoolean("is_profile_completed", false)
        set(value) = prefs.edit { putBoolean("is_profile_completed", value) }

    var userId : Int
        get() = prefs.getInt("user_id", 0)
        set(value) = prefs.edit { putInt("user_id", value) }

    var userName : String?
        get() = prefs.getString("user_name", null)
        set(value) = prefs.edit { putString("user_name", value) }

    var mobileNumber : String?
        get() = prefs.getString("mobile_number", null)
        set(value) = prefs.edit { putString("mobile_number", value) }

    var gstNumber : String?
        get() = prefs.getString("gst_Number", null)
        set(value) = prefs.edit { putString("gst_Number", value) }

    /** Returns only first name if available */
    fun getFirstName(): String? {
        val fullName = userName
        return fullName?.split(" ")?.firstOrNull()
    }

    var walletBalance : Int
        get() = prefs.getInt("wallet_balance", 0)
        set(value) = prefs.edit { putInt("wallet_balance", value) }

    var coins : Int
        get() = prefs.getInt("coins", 0)
        set(value) = prefs.edit { putInt("coins", value) }

    var profileUrl : String?
        get() = prefs.getString("profile_url", null)
        set(value) = prefs.edit { putString("profile_url", value) }

    var avatarId : Int
        get() = prefs.getInt("avatar_id", 0)
        set(value) = prefs.edit { putInt("avatar_id", value) }

    var avatarUrl : String?
        get() = prefs.getString("avatar_url", null)
        set(value) = prefs.edit { putString("avatar_url", value) }

    var deliveryAddress : String?
        get() = prefs.getString("delivery_address", null)
        set(value) = prefs.edit { putString("delivery_address", value) }

    var addressId : Int
        get() = prefs.getInt("address_id", 0)
        set(value) = prefs.edit { putInt("address_id", value) }

    fun logout() {
        prefs.edit {
            remove("jwt_token")
            remove("phone")
            remove("user_id")
            remove("user_name")
            remove("wallet_balance")
            remove("profile_url")
            remove("avatar_id")
            remove("avatar_url")
            putBoolean("is_logged_in", false)
            putBoolean("is_profile_completed", false)
        }
    }


}