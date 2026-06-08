package com.example.gdp.DATA.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "countries")
data class CountryEntity(
    @PrimaryKey val cca2: String,
    val nameCommon: String,
    val nameOfficial: String,
    val flagPng: String
)

@Entity(tableName = "gdp_history")
data class GdpEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val countryCode: String,
    val year: String,
    val value: Double,
    val countryName: String
)
