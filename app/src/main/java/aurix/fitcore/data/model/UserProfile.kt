package com.aurix.fitcore.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey
    val id: Int = 1,
    val name: String = "",
    val age: Int = 0,
    val gender: Gender = Gender.MALE,
    val heightCm: Float = 0f,
    val weightKg: Float = 0f,
    val activityLevel: ActivityLevel = ActivityLevel.SEDENTARY,
    val goal: Goal = Goal.MAINTAIN,
    val dailyStepGoal: Int = 10000
)
