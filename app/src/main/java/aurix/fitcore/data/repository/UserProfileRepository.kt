package com.aurix.fitcore.data.repository

import android.util.Log
import com.aurix.fitcore.data.local.UserProfileDao
import com.aurix.fitcore.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserProfileRepository @Inject constructor(
    private val userProfileDao: UserProfileDao
) {
    fun getProfile(): Flow<UserProfile?> = userProfileDao.get()

    suspend fun saveProfile(profile: UserProfile) {
        Log.d("FitCore", "Saving profile: $profile")
        userProfileDao.insert(profile)
        Log.d("FitCore", "Profile saved successfully")
    }

    suspend fun isOnboarded(): Boolean {
        val profile = getProfile().first()
        return profile != null && profile.name.isNotBlank()
    }
}
