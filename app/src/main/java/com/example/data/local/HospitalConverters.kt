package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.BedStatus
import com.example.data.model.Department
import com.example.data.model.TokenPriority
import com.example.data.model.TokenStatus
import com.example.data.model.TriageRisk
import com.example.data.model.WardType

class HospitalConverters {
    @TypeConverter fun fromDepartment(v: Department): String = v.name
    @TypeConverter fun toDepartment(v: String): Department = Department.valueOf(v)

    @TypeConverter fun fromPriority(v: TokenPriority): String = v.name
    @TypeConverter fun toPriority(v: String): TokenPriority = TokenPriority.valueOf(v)

    @TypeConverter fun fromTokenStatus(v: TokenStatus): String = v.name
    @TypeConverter fun toTokenStatus(v: String): TokenStatus = TokenStatus.valueOf(v)

    @TypeConverter fun fromWardType(v: WardType): String = v.name
    @TypeConverter fun toWardType(v: String): WardType = WardType.valueOf(v)

    @TypeConverter fun fromBedStatus(v: BedStatus): String = v.name
    @TypeConverter fun toBedStatus(v: String): BedStatus = BedStatus.valueOf(v)

    @TypeConverter fun fromTriageRisk(v: TriageRisk): String = v.name
    @TypeConverter fun toTriageRisk(v: String): TriageRisk = TriageRisk.valueOf(v)
}
