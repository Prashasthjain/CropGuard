package com.example.cropguard.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.cropguard.data.dao.CropAdvisoryDao
import com.example.cropguard.data.dao.DiseaseDetectionDao
import com.example.cropguard.data.dao.MandiPriceDao
import com.example.cropguard.data.dao.WeatherAlertDao
import com.example.cropguard.data.model.CropAdvisory
import com.example.cropguard.data.model.DiseaseDetection
import com.example.cropguard.data.model.MandiPrice
import com.example.cropguard.data.model.WeatherAlert

@Database(
    entities = [
        DiseaseDetection::class,
        WeatherAlert::class,
        MandiPrice::class,
        CropAdvisory::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class CropGuardDatabase : RoomDatabase() {

    abstract fun diseaseDetectionDao(): DiseaseDetectionDao
    abstract fun weatherAlertDao(): WeatherAlertDao
    abstract fun mandiPriceDao(): MandiPriceDao
    abstract fun cropAdvisoryDao(): CropAdvisoryDao

    companion object {
        @Volatile
        private var INSTANCE: CropGuardDatabase? = null

        fun getDatabase(context: Context): CropGuardDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CropGuardDatabase::class.java,
                    "cropguard_database",
                )
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
