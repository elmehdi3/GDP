package com.example.gdp.DATA

import com.google.gson.JsonElement
import retrofit2.http.GET

interface apiservice {
    @GET("country/all/indicator/NY.GDP.MKTP.CD?format=json&per_page=300&date=2023")
    suspend fun getAll(): List<JsonElement>

    @GET("all?fields=name,cca2,flags")
    suspend fun getAllContry():List<Contry>

    @GET("country/{countryCode}/indicator/NY.GDP.MKTP.CD?format=json&per_page=300")
    suspend fun getCountryHistory(@retrofit2.http.Path("countryCode") countryCode: String): List<com.google.gson.JsonElement>
}