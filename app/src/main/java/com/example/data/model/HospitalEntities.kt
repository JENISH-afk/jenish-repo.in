package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class Department {
    GENERAL,
    PEDIATRICS,
    CARDIOLOGY,
    ORTHO,
    EYE
}

enum class TokenPriority(val weight: Int) {
    EMERGENCY(3),
    SENIOR(2),
    NORMAL(1)
}

enum class TokenStatus {
    SERVING,
    WAITING,
    COMPLETED
}

enum class WardType {
    ICU,
    EMERGENCY,
    PEDIATRIC,
    GENERAL
}

enum class BedStatus {
    AVAILABLE,
    OCCUPIED,
    CLEANING
}

enum class TriageRisk {
    NORMAL,
    CONSULT,
    CRITICAL
}

@Entity(tableName = "opd_tokens")
data class OpdTokenEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tokenCode: String,
    val patientName: String,
    val age: Int,
    val department: Department,
    val priority: TokenPriority,
    val status: TokenStatus,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "ward_beds")
data class WardBedEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bedCode: String,
    val wardType: WardType,
    val status: BedStatus,
    val patientName: String = "",
    val oxygenConnected: Boolean = false
)

@Entity(tableName = "vital_records")
data class VitalRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val patientLabel: String,
    val temperatureF: Float,
    val spo2Percent: Int,
    val heartRateBpm: Int,
    val systolicBp: Int,
    val mewsScore: Int,
    val riskLevel: TriageRisk,
    val recordedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "medical_supplies")
data class MedicalSupplyEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nameEn: String,
    val nameGu: String,
    val unitEn: String,
    val unitGu: String,
    val quantity: Int,
    val maxCapacity: Int,
    val minThreshold: Int
)
