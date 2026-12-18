package com.example.cropguard.data.dao

import androidx.room.*
import com.example.cropguard.data.model.MandiPrice
import kotlinx.coroutines.flow.Flow

@Dao
interface MandiPriceDao {
    @Query("SELECT * FROM mandi_prices ORDER BY cropName ASC")
    fun getAllPrices(): Flow<List<MandiPrice>>

    @Query("SELECT * FROM mandi_prices WHERE cropName LIKE '%' || :query || '%' OR mandiName LIKE '%' || :query || '%' OR state LIKE '%' || :query || '%' ORDER BY cropName ASC")
    fun searchPrices(query: String): Flow<List<MandiPrice>>

    @Query("SELECT DISTINCT state FROM mandi_prices ORDER BY state ASC")
    fun getAllStates(): Flow<List<String>>

    @Query("SELECT * FROM mandi_prices WHERE state = :state ORDER BY cropName ASC")
    fun getPricesByState(state: String): Flow<List<MandiPrice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrice(price: MandiPrice): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(prices: List<MandiPrice>)

    @Delete
    suspend fun deletePrice(price: MandiPrice)
}
