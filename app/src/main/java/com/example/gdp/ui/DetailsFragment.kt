package com.example.gdp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.gdp.Adapter.GdpHistoryAdapter
import com.example.gdp.DATA.local.AppDatabase
import com.example.gdp.R
import com.example.gdp.Repository.Repository
import com.example.gdp.viewModel.GdpViewModel
import java.util.*

class DetailsFragment : Fragment() {

    private lateinit var viewModel: GdpViewModel
    private lateinit var historyAdapter: GdpHistoryAdapter
    private var countryCode: String? = null
    private var countryName: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        countryCode = arguments?.getString("country_code")
        countryName = arguments?.getString("country_name")

        val titleTextView = view.findViewById<TextView>(R.id.countryNameTextView)
        val latestGdpValue = view.findViewById<TextView>(R.id.latestGdpValueTextView)
        val latestGdpYear = view.findViewById<TextView>(R.id.latestGdpYearTextView)
        val historyRecyclerView = view.findViewById<RecyclerView>(R.id.historyRecyclerView)
        val yearAutoComplete = view.findViewById<AutoCompleteTextView>(R.id.yearAutoCompleteTextView)
        val progressBar = view.findViewById<android.widget.ProgressBar>(R.id.detailsProgressBar)

        titleTextView.text = countryName ?: "Unknown Country"

        // Setup History List
        historyAdapter = GdpHistoryAdapter(emptyList())
        historyRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        historyRecyclerView.adapter = historyAdapter

        // Setup ViewModel
        val database = AppDatabase.getDatabase(requireContext())
        val repo = Repository(database.countryDao())
        viewModel = ViewModelProvider(this, GdpViewModel.Factory(repo))[GdpViewModel::class.java]

        // --- Observe Loading State ---
        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        // --- Observe Error State ---
        viewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            errorMsg?.let {
                android.widget.Toast.makeText(requireContext(), it, android.widget.Toast.LENGTH_LONG).show()
            }
        }

        // --- Observe History Data ---
        viewModel.countryHistory.observe(viewLifecycleOwner) { history ->
            if (history != null && history.isNotEmpty()) {
                historyAdapter.updateData(history)
                
                // Show latest
                val latest = history.first()
                latestGdpValue.text = formatGdpValue(latest.value ?: 0.0)
                latestGdpYear.text = "(${latest.date})"

                // Setup Year Selector
                val years = history.map { it.date }
                val arrayAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, years)
                yearAutoComplete.setAdapter(arrayAdapter)
                
                yearAutoComplete.setOnItemClickListener { _, _, position, _ ->
                    val selectedYear = years[position]
                    val selectedGdp = history.find { it.date == selectedYear }
                    if (selectedGdp != null) {
                        latestGdpValue.text = formatGdpValue(selectedGdp.value ?: 0.0)
                        latestGdpYear.text = "($selectedYear)"
                    }
                }
            } else if (history != null && history.isEmpty()) {
                // If history is empty and not loading, it might be a no-data case handled by ViewModel
            }
        }

        countryCode?.let {
            viewModel.fetchCountryHistory(it)
        }
    }

    private fun formatGdpValue(value: Double): String {
        return when {
            value >= 1_000_000_000_000 -> String.format(Locale.US, "$%.2f T", value / 1_000_000_000_000)
            value >= 1_000_000_000 -> String.format(Locale.US, "$%.2f B", value / 1_000_000_000)
            value >= 1_000_000 -> String.format(Locale.US, "$%.2f M", value / 1_000_000)
            else -> String.format(Locale.US, "$%.2f", value)
        }
    }
}
