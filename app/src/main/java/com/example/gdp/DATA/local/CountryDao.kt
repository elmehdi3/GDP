package com.example.gdp.DATA.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CountryDao {
    // Countries
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCountries(countries: List<CountryEntity>)

    @Query("SELECT * FROM countries")
    suspend fun getAllCountries(): List<CountryEntity>

    @Query("SELECT * FROM countries WHERE nameCommon LIKE :query OR nameOfficial LIKE :query")
    suspend fun searchCountries(query: String): List<CountryEntity>

    // GDP History
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGdpHistory(items: List<GdpEntity>)

    @Query("SELECT * FROM gdp_history WHERE countryCode = :countryCode ORDER BY year DESC")
    suspend fun getGdpHistory(countryCode: String): List<GdpEntity>
    
    @Query("DELETE FROM gdp_history WHERE countryCode = :countryCode")
    suspend fun deleteGdpHistory(countryCode: String)
}
