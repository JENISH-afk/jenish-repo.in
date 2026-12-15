package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.MedicalSupplyEntity
import com.example.data.model.OpdTokenEntity
import com.example.data.model.VitalRecordEntity
import com.example.data.model.WardBedEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HospitalDao {

    // OPD Tokens
    @Query("SELECT * FROM opd_tokens ORDER BY createdAtMillis ASC")
    fun observeAllTokens(): Flow<List<OpdTokenEntity>>

    @Query("SELECT COUNT(*) FROM opd_tokens")
    suspend fun getTokenCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertToken(token: OpdTokenEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTokens(tokens: List<OpdTokenEntity>)

    @Update
    suspend fun updateToken(token: OpdTokenEntity)

    @Query("DELETE FROM opd_tokens WHERE id = :id")
    suspend fun deleteTokenById(id: Int)

    @Query("DELETE FROM opd_tokens")
    suspend fun clearTokens()

    // Ward Beds
    @Query("SELECT * FROM ward_beds ORDER BY id ASC")
    fun observeAllBeds(): Flow<List<WardBedEntity>>

    @Query("SELECT COUNT(*) FROM ward_beds")
    suspend fun getBedCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBeds(beds: List<WardBedEntity>)

    @Update
    suspend fun updateBed(bed: WardBedEntity)

    @Query("DELETE FROM ward_beds")
    suspend fun clearBeds()

    // Vitals Log
    @Query("SELECT * FROM vital_records ORDER BY recordedAtMillis DESC LIMIT 20")
    fun observeRecentVitals(): Flow<List<VitalRecordEntity>>

    @Query("SELECT COUNT(*) FROM vital_records")
    suspend fun getVitalCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVital(record: VitalRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVitals(records: List<VitalRecordEntity>)

    @Query("DELETE FROM vital_records")
    suspend fun clearVitals()

    // Medical Supplies
    @Query("SELECT * FROM medical_supplies ORDER BY id ASC")
    fun observeAllSupplies(): Flow<List<MedicalSupplyEntity>>

    @Query("SELECT COUNT(*) FROM medical_supplies")
    suspend fun getSupplyCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupplies(supplies: List<MedicalSupplyEntity>)

    @Update
    suspend fun updateSupply(supply: MedicalSupplyEntity)

    @Query("DELETE FROM medical_supplies")
    suspend fun clearSupplies()
}
