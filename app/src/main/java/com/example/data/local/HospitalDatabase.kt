package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.model.MedicalSupplyEntity
import com.example.data.model.OpdTokenEntity
import com.example.data.model.VitalRecordEntity
import com.example.data.model.WardBedEntity

@Database(
    entities = [
        OpdTokenEntity::class,
        WardBedEntity::class,
        VitalRecordEntity::class,
        MedicalSupplyEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(HospitalConverters::class)
abstract class HospitalDatabase : RoomDatabase() {
    abstract fun hospitalDao(): HospitalDao

    companion object {
        @Volatile
        private var INSTANCE: HospitalDatabase? = null

        fun getInstance(context: Context): HospitalDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HospitalDatabase::class.java,
                    "smart_hospital_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
