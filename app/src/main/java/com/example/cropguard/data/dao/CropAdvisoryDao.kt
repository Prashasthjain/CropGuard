package com.example.cropguard.data.dao

import androidx.room.*
import com.example.cropguard.data.model.CropAdvisory
import kotlinx.coroutines.flow.Flow

@Dao
interface CropAdvisoryDao {
    @Query("SELECT * FROM crop_advisories ORDER BY id ASC")
    fun getAllAdvisories(): Flow<List<CropAdvisory>>

    @Query("SELECT * FROM crop_advisories WHERE category = :category ORDER BY id ASC")
    fun getAdvisoriesByCategory(category: String): Flow<List<CropAdvisory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdvisory(advisory: CropAdvisory): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(advisories: List<CropAdvisory>)
}
