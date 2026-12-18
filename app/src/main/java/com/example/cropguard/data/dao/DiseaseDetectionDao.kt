package com.example.cropguard.data.dao

import androidx.room.*
import com.example.cropguard.data.model.DiseaseDetection
import kotlinx.coroutines.flow.Flow

@Dao
interface DiseaseDetectionDao {
    @Query("SELECT * FROM disease_detections ORDER BY timestamp DESC")
    fun getAllDetections(): Flow<List<DiseaseDetection>>

    @Query("SELECT * FROM disease_detections WHERE isFavorite = 1 ORDER BY timestamp DESC")
    fun getFavoriteDetections(): Flow<List<DiseaseDetection>>

    @Query("SELECT * FROM disease_detections WHERE cropName LIKE '%' || :query || '%' OR diseaseName LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    fun searchDetections(query: String): Flow<List<DiseaseDetection>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDetection(detection: DiseaseDetection): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(detections: List<DiseaseDetection>)

    @Update
    suspend fun updateDetection(detection: DiseaseDetection)

    @Delete
    suspend fun deleteDetection(detection: DiseaseDetection)

    @Query("DELETE FROM disease_detections WHERE id = :id")
    suspend fun deleteById(id: Long)
}
