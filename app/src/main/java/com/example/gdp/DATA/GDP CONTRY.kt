package com.example.gdp.DATA

data class Country(
    val id: String,
    val value: String // Hada huwa smiyt d-dawla (mitalan: Morocco)
)
data class GDPItem(
    val country: Country,
    val countryiso3code: String,
    val date: String,
    val value: Double?, // Double? hit iqdar ykon null b7al f-2025
    val region: RegionInfo? // Zid hada bach n-filter-iw bih
)

data class RegionInfo(
    val id: String,
    val value: String
)

data class Contry(
    val name :Contryname,
    val cca2: String,
    val flags: Flags
)

data class Flags(
    val png: String,
    val svg: String
)
data class Contryname(
    val common: String,
    val official : String
)