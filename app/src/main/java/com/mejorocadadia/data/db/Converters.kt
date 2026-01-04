package com.mejorocadadia.data.db

import androidx.room.TypeConverter
import com.mejorocadadia.data.db.entities.AnnualGoalState
import com.mejorocadadia.data.db.entities.GoalType
import com.mejorocadadia.data.db.entities.Priority

/**
 * Converters de Room para tipos enum.
 * 
 * Room no soporta enums directamente, así que convertimos a/desde String.
 */
class Converters {

    // === GoalType ===
    @TypeConverter
    fun fromGoalType(value: GoalType): String = value.name

    @TypeConverter
    fun toGoalType(value: String): GoalType = GoalType.valueOf(value)

    // === Priority ===
    @TypeConverter
    fun fromPriority(value: Priority): String = value.name

    @TypeConverter
    fun toPriority(value: String): Priority = Priority.valueOf(value)

    // === AnnualGoalState ===
    @TypeConverter
    fun fromAnnualGoalState(value: AnnualGoalState): String = value.name

    @TypeConverter
    fun toAnnualGoalState(value: String): AnnualGoalState = AnnualGoalState.valueOf(value)
}

