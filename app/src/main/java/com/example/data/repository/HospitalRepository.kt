package com.example.data.repository

import com.example.data.local.HospitalDao
import com.example.data.local.LanguagePreferences
import com.example.data.model.BedStatus
import com.example.data.model.Department
import com.example.data.model.MedicalSupplyEntity
import com.example.data.model.OpdTokenEntity
import com.example.data.model.TokenPriority
import com.example.data.model.TokenStatus
import com.example.data.model.TriageEngine
import com.example.data.model.VitalRecordEntity
import com.example.data.model.WardBedEntity
import com.example.data.model.WardType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class HospitalRepository(
    private val dao: HospitalDao,
    private val languagePreferences: LanguagePreferences
) {
    private val seedMutex = Mutex()

    val tokens: Flow<List<OpdTokenEntity>> = dao.observeAllTokens()
    val beds: Flow<List<WardBedEntity>> = dao.observeAllBeds()
    val recentVitals: Flow<List<VitalRecordEntity>> = dao.observeRecentVitals()
    val supplies: Flow<List<MedicalSupplyEntity>> = dao.observeAllSupplies()
    val isGujarati: Flow<Boolean> = languagePreferences.isGujarati

    suspend fun toggleLanguage(currentlyGujarati: Boolean) {
        languagePreferences.setGujarati(!currentlyGujarati)
    }

    suspend fun ensureSeeded() = seedMutex.withLock {
        if (dao.getBedCount() == 0 && dao.getTokenCount() == 0 && dao.getSupplyCount() == 0) {
            seedDemoData()
        }
    }

    suspend fun resetDemoData() = seedMutex.withLock {
        dao.clearTokens()
        dao.clearBeds()
        dao.clearVitals()
        dao.clearSupplies()
        seedDemoData()
    }

    private suspend fun seedDemoData() {
        val now = System.currentTimeMillis()
        dao.insertTokens(
            listOf(
                OpdTokenEntity(
                    tokenCode = "T-101",
                    patientName = "Rameshbhai Patel",
                    age = 66,
                    department = Department.CARDIOLOGY,
                    priority = TokenPriority.SENIOR,
                    status = TokenStatus.SERVING,
                    createdAtMillis = now - 600_000
                ),
                OpdTokenEntity(
                    tokenCode = "T-102",
                    patientName = "Kavitaben Shah",
                    age = 34,
                    department = Department.GENERAL,
                    priority = TokenPriority.NORMAL,
                    status = TokenStatus.WAITING,
                    createdAtMillis = now - 400_000
                ),
                OpdTokenEntity(
                    tokenCode = "T-103",
                    patientName = "Aarav Mehta",
                    age = 7,
                    department = Department.PEDIATRICS,
                    priority = TokenPriority.NORMAL,
                    status = TokenStatus.WAITING,
                    createdAtMillis = now - 200_000
                ),
                OpdTokenEntity(
                    tokenCode = "T-104",
                    patientName = "Maheshbhai Solanki",
                    age = 52,
                    department = Department.ORTHO,
                    priority = TokenPriority.EMERGENCY,
                    status = TokenStatus.WAITING,
                    createdAtMillis = now - 100_000
                )
            )
        )

        dao.insertBeds(
            listOf(
                WardBedEntity(bedCode = "ICU-01", wardType = WardType.ICU, status = BedStatus.OCCUPIED, patientName = "Hasmukhbhai", oxygenConnected = true),
                WardBedEntity(bedCode = "ICU-02", wardType = WardType.ICU, status = BedStatus.AVAILABLE, patientName = "", oxygenConnected = true),
                WardBedEntity(bedCode = "EMG-01", wardType = WardType.EMERGENCY, status = BedStatus.AVAILABLE, patientName = "", oxygenConnected = true),
                WardBedEntity(bedCode = "EMG-02", wardType = WardType.EMERGENCY, status = BedStatus.CLEANING, patientName = "", oxygenConnected = true),
                WardBedEntity(bedCode = "PED-01", wardType = WardType.PEDIATRIC, status = BedStatus.OCCUPIED, patientName = "Diya Parmar", oxygenConnected = false),
                WardBedEntity(bedCode = "PED-02", wardType = WardType.PEDIATRIC, status = BedStatus.AVAILABLE, patientName = "", oxygenConnected = false),
                WardBedEntity(bedCode = "GEN-01", wardType = WardType.GENERAL, status = BedStatus.OCCUPIED, patientName = "Sureshbhai", oxygenConnected = false),
                WardBedEntity(bedCode = "GEN-02", wardType = WardType.GENERAL, status = BedStatus.AVAILABLE, patientName = "", oxygenConnected = false),
                WardBedEntity(bedCode = "GEN-03", wardType = WardType.GENERAL, status = BedStatus.AVAILABLE, patientName = "", oxygenConnected = false),
                WardBedEntity(bedCode = "GEN-04", wardType = WardType.GENERAL, status = BedStatus.OCCUPIED, patientName = "Neha Joshi", oxygenConnected = false)
            )
        )

        val normalEval = TriageEngine.evaluate(98.4f, 99, 76, 118)
        val feverEval = TriageEngine.evaluate(101.8f, 96, 104, 128)
        dao.insertVitals(
            listOf(
                VitalRecordEntity(
                    patientLabel = "T-102 • Kavitaben",
                    temperatureF = 101.8f,
                    spo2Percent = 96,
                    heartRateBpm = 104,
                    systolicBp = 128,
                    mewsScore = feverEval.mewsScore,
                    riskLevel = feverEval.risk,
                    recordedAtMillis = now - 300_000
                ),
                VitalRecordEntity(
                    patientLabel = "T-103 • Aarav",
                    temperatureF = 98.4f,
                    spo2Percent = 99,
                    heartRateBpm = 76,
                    systolicBp = 118,
                    mewsScore = normalEval.mewsScore,
                    riskLevel = normalEval.risk,
                    recordedAtMillis = now - 500_000
                )
            )
        )

        dao.insertSupplies(
            listOf(
                MedicalSupplyEntity(nameEn = "Oxygen Cylinders", nameGu = "ઓક્સિજન સિલિન્ડર", unitEn = "Cyl", unitGu = "સિલિ.", quantity = 14, maxCapacity = 20, minThreshold = 5),
                MedicalSupplyEntity(nameEn = "Paracetamol 500mg", nameGu = "પેરાસિટામોલ 500mg", unitEn = "Strips", unitGu = "પત્તા", quantity = 48, maxCapacity = 60, minThreshold = 15),
                MedicalSupplyEntity(nameEn = "ORS Hydration Packs", nameGu = "ORS પાવડર પેક", unitEn = "Packs", unitGu = "પેક", quantity = 35, maxCapacity = 50, minThreshold = 12),
                MedicalSupplyEntity(nameEn = "Insulin Vials", nameGu = "ઇન્સ્યુલિન વાયલ", unitEn = "Vials", unitGu = "શીશી", quantity = 4, maxCapacity = 20, minThreshold = 5),
                MedicalSupplyEntity(nameEn = "Sterile Bandage Kits", nameGu = "પાટા-મલમ કિટ", unitEn = "Kits", unitGu = "કિટ", quantity = 22, maxCapacity = 30, minThreshold = 8)
            )
        )
    }

    suspend fun addToken(
        patientName: String,
        age: Int,
        department: Department,
        priority: TokenPriority
    ): String {
        val currentTokens = dao.observeAllTokens().first()
        val nextNum = 101 + currentTokens.size
        val code = "T-$nextNum"
        val autoPriority = if (age >= 60 && priority == TokenPriority.NORMAL) {
            TokenPriority.SENIOR
        } else {
            priority
        }
        val hasServing = currentTokens.any { it.status == TokenStatus.SERVING }
        val status = if (!hasServing && autoPriority == TokenPriority.EMERGENCY) {
            TokenStatus.SERVING
        } else {
            TokenStatus.WAITING
        }

        dao.insertToken(
            OpdTokenEntity(
                tokenCode = code,
                patientName = patientName.trim(),
                age = age,
                department = department,
                priority = autoPriority,
                status = status
            )
        )
        return code
    }

    suspend fun callNextPatient() {
        val all = dao.observeAllTokens().first()
        val currentServing = all.firstOrNull { it.status == TokenStatus.SERVING }
        if (currentServing != null) {
            dao.updateToken(currentServing.copy(status = TokenStatus.COMPLETED))
        }
        val nextWaiting = all
            .filter { it.status == TokenStatus.WAITING }
            .sortedWith(compareByDescending<OpdTokenEntity> { it.priority.weight }.thenBy { it.createdAtMillis })
            .firstOrNull()
        if (nextWaiting != null) {
            dao.updateToken(nextWaiting.copy(status = TokenStatus.SERVING))
        }
    }

    suspend fun completeToken(token: OpdTokenEntity) {
        dao.updateToken(token.copy(status = TokenStatus.COMPLETED))
    }

    suspend fun deleteToken(id: Int) {
        dao.deleteTokenById(id)
    }

    suspend fun saveVitalRecord(
        patientLabel: String,
        temperatureF: Float,
        spo2Percent: Int,
        heartRateBpm: Int,
        systolicBp: Int
    ) {
        val eval = TriageEngine.evaluate(temperatureF, spo2Percent, heartRateBpm, systolicBp)
        dao.insertVital(
            VitalRecordEntity(
                patientLabel = patientLabel.ifBlank { "Walk-in Patient" },
                temperatureF = temperatureF,
                spo2Percent = spo2Percent,
                heartRateBpm = heartRateBpm,
                systolicBp = systolicBp,
                mewsScore = eval.mewsScore,
                riskLevel = eval.risk
            )
        )
    }

    suspend fun cycleBedStatus(bed: WardBedEntity, defaultPatientLabel: String) {
        val updated = when (bed.status) {
            BedStatus.AVAILABLE -> bed.copy(
                status = BedStatus.OCCUPIED,
                patientName = defaultPatientLabel
            )
            BedStatus.OCCUPIED -> bed.copy(
                status = BedStatus.CLEANING,
                patientName = ""
            )
            BedStatus.CLEANING -> bed.copy(
                status = BedStatus.AVAILABLE,
                patientName = ""
            )
        }
        dao.updateBed(updated)
    }

    suspend fun reserveEmergencyIcuBed(emergencyLabel: String): WardBedEntity? {
        val allBeds = dao.observeAllBeds().first()
        val target = allBeds.firstOrNull {
            it.status == BedStatus.AVAILABLE && (it.wardType == WardType.ICU || it.wardType == WardType.EMERGENCY)
        } ?: allBeds.firstOrNull { it.status == BedStatus.AVAILABLE }

        if (target != null) {
            val reserved = target.copy(status = BedStatus.OCCUPIED, patientName = emergencyLabel)
            dao.updateBed(reserved)
            return reserved
        }
        return null
    }

    suspend fun adjustSupply(supply: MedicalSupplyEntity, delta: Int) {
        val newQty = (supply.quantity + delta).coerceIn(0, supply.maxCapacity)
        dao.updateSupply(supply.copy(quantity = newQty))
    }
}
