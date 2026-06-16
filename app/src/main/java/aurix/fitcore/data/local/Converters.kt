package com.aurix.fitcore.data.local

import androidx.room.TypeConverter
import com.aurix.fitcore.data.model.*
import java.time.LocalDate

class Converters {

    // LocalDate <-> epochDay (Long)
    @TypeConverter
    fun fromLocalDate(date: LocalDate?): Long? {
        return date?.toEpochDay()
    }

    @TypeConverter
    fun toLocalDate(epochDay: Long?): LocalDate? {
        return epochDay?.let { LocalDate.ofEpochDay(it) }
    }

    // Gender enum
    @TypeConverter
    fun fromGender(gender: Gender?): String? {
        return gender?.name
    }

    @TypeConverter
    fun toGender(value: String?): Gender? {
        return value?.let { Gender.valueOf(it) }
    }

    // ActivityLevel enum
    @TypeConverter
    fun fromActivityLevel(level: ActivityLevel?): String? {
        return level?.name
    }

    @TypeConverter
    fun toActivityLevel(value: String?): ActivityLevel? {
        return value?.let { ActivityLevel.valueOf(it) }
    }

    // Goal enum
    @TypeConverter
    fun fromGoal(goal: Goal?): String? {
        return goal?.name
    }

    @TypeConverter
    fun toGoal(value: String?): Goal? {
        return value?.let { Goal.valueOf(it) }
    }

    // BmiCategory enum
    @TypeConverter
    fun fromBmiCategory(category: BmiCategory?): String? {
        return category?.name
    }

    @TypeConverter
    fun toBmiCategory(value: String?): BmiCategory? {
        return value?.let { BmiCategory.valueOf(it) }
    }
}
