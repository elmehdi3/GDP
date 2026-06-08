package com.example.gdp.Repository

import com.example.gdp.DATA.Contry
import com.example.gdp.DATA.Contryname
import com.example.gdp.DATA.Country
import com.example.gdp.DATA.Flags
import com.example.gdp.DATA.GDPItem
import com.example.gdp.DATA.local.CountryDao
import com.example.gdp.DATA.local.CountryEntity
import com.example.gdp.DATA.local.GdpEntity
import com.example.gdp.DATA.retrofit
import com.example.gdp.DATA.retrofit2
import com.google.gson.Gson

class Repository(private val dao: CountryDao) {

    val repo = retrofit.Instance
    val repoC = retrofit2.Instance

    // 1. Beddel String? l- List<GDPItem>
    suspend fun getAlldata(): List<GDPItem> {
        return try {
            val response = repo.getAll()
            if (response.size > 1) {
                val gdpArray = response[1].asJsonArray

                gdpArray.map { element ->
                    Gson().fromJson(element, GDPItem::class.java)
                }.filter { item ->
                    // 1. Khali ghir li 3ndhom GDP (Value machi null)
                    // 2. 7iyd dawk l-Regions li kiy-bdaw b "Africa" wla "Central"
                    val name = item.country.value
                    item.value != null &&
                            !name.contains("Africa") &&
                            !name.contains("World") &&
                            !name.contains("Europe") && !name.contains("members")&& !name.contains("Caribbean")&&

                            !name.contains("income") // kiy-7iyed Low/Middle income groups
                }
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getALLContry(): List<Contry> {
        return try {
            val response = repoC.getAllContry()
            // Save to Room
            val entities = response.map {
                CountryEntity(
                    cca2 = it.cca2,
                    nameCommon = it.name.common,
                    nameOfficial = it.name.official,
                    flagPng = it.flags.png
                )
            }
            dao.insertCountries(entities)
            response
        } catch (e: Exception) {
            // Load from Room if offline
            val cached = dao.getAllCountries()
            cached.map {
                Contry(
                    name = Contryname(it.nameCommon, it.nameOfficial),
                    cca2 = it.cca2,
                    flags = Flags(it.flagPng, "") // svg is not stored for now
                )
            }
        }
    }

    suspend fun getCountryHistory(countryCode: String): List<GDPItem> {
        return try {
            val response = repo.getCountryHistory(countryCode)
            if (response.size > 1) {
                val gdpArray = response[1].asJsonArray
                val items = gdpArray.map { element ->
                    Gson().fromJson(element, GDPItem::class.java)
                }.filter { it.value != null }
                 .sortedByDescending { it.date }
                
                // Save to Room
                if (items.isNotEmpty()) {
                    dao.deleteGdpHistory(countryCode) // Clear old cache for this country
                    val entities = items.map {
                        GdpEntity(
                            countryCode = countryCode,
                            year = it.date,
                            value = it.value ?: 0.0,
                            countryName = it.country.value
                        )
                    }
                    dao.insertGdpHistory(entities)
                }
                items
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            // Load from Room
            val cached = dao.getGdpHistory(countryCode)
            cached.map {
                GDPItem(
                    country = Country(it.countryCode, it.countryName),
                    countryiso3code = "",
                    date = it.year,
                    value = it.value,
                    region = null
                )
            }
        }
    }
}