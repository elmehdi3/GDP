package com.example.gdp.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gdp.DATA.Contry
import com.example.gdp.DATA.GDPItem
import com.example.gdp.Repository.Repository
import kotlinx.coroutines.launch

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras

class GdpViewModel(private val repository: Repository) : ViewModel() {

    private val _gdpList = MutableLiveData<List<GDPItem>>()
    val allGdp: LiveData<List<GDPItem>> = _gdpList

    private val _allcontry = MutableLiveData<List<Contry>>()
    val allContry: LiveData<List<Contry>> = _allcontry

    private val _history = MutableLiveData<List<GDPItem>>()
    val countryHistory: LiveData<List<GDPItem>> = _history

    // Zid hado bach t-gerer l-error f l-UI
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    fun fetchALl() {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repository.getAlldata()
                _gdpList.value = response
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Moshkil f l-donnes dyal GDP"
            } finally {
                _loading.value = false
            }
        }
    }

    fun fetchCountry() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                val response = repository.getALLContry()
                if (response.isEmpty()) {
                    _error.value = "Makayna 7ta dawla"
                } else {
                    _allcontry.value = response
                }
            } catch (e: Exception) {
                if (e is java.net.SocketTimeoutException) {
                    _error.value = "L-internet tqila bzzaf (Timeout)"
                } else {
                    _error.value = "Moshkil f l-ittissal b l-internet"
                }
                android.util.Log.e("GdpViewModel", "Error fetching country", e)
            } finally {
                _loading.value = false
            }
        }
    }

    fun fetchCountryHistory(countryCode: String) {
        viewModelScope.launch {
            _loading.value = true
            try {
                android.util.Log.d("GdpViewModel", "Fetching history for: $countryCode")
                val response = repository.getCountryHistory(countryCode)
                android.util.Log.d("GdpViewModel", "History received: ${response.size} items")
                _history.value = response
                if (response.isEmpty()) {
                    _error.value = "Makaynach bayanat l-GDP l had d-dawla"
                } else {
                    _error.value = null
                }
            } catch (e: Exception) {
                android.util.Log.e("GdpViewModel", "Error fetching history", e)
                _error.value = "Moshkil f tarikh d-dawla"
            } finally {
                _loading.value = false
            }
        }
    }

    class Factory(private val repository: Repository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(GdpViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return GdpViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}