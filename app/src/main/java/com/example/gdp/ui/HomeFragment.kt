package com.example.gdp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.gdp.Adapter.GdpAdapter
import com.example.gdp.DATA.Contry
import com.example.gdp.DATA.local.AppDatabase
import com.example.gdp.R
import com.example.gdp.Repository.Repository
import com.example.gdp.viewModel.GdpViewModel

class HomeFragment : Fragment() {

    private lateinit var viewModel: GdpViewModel
    private lateinit var adapter: GdpAdapter
    private var allCountries: List<Contry> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.countriesRecyclerView)
        val progressBar = view.findViewById<ProgressBar>(R.id.progressBar)
        val searchEditText = view.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.searchEditText)
        val statusIcon = view.findViewById<android.widget.ImageView>(R.id.statusIcon)
        val toolbar = view.findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)

        // 1. Setup Toolbar (Logout)
        toolbar.inflateMenu(R.menu.main_menu)
        toolbar.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.action_logout -> {
                    com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
                    findNavController().navigate(R.id.action_homeFragment_to_loginFragment)
                    true
                }
                else -> false
            }
        }

        // 2. Setup Adapter
        adapter = GdpAdapter(emptyList()) { country ->
            val bundle = Bundle().apply {
                putString("country_code", country.cca2)
                putString("country_name", country.name.common)
            }
            findNavController().navigate(R.id.action_homeFragment_to_detailsFragment, bundle)
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        // 3. Setup ViewModel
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
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
            }
        }

        // --- Observe Data ---
        viewModel.allContry.observe(viewLifecycleOwner) { countries ->
            if (countries != null) {
                allCountries = countries
                adapter.updateData(countries)
            }
        }

        // 4. Search logic with validation
        searchEditText.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) {
                val query = s.toString().trim()
                filterCountries(query)
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // 5. Network check & Initial Fetch
        if (com.example.gdp.DATA.NetworkUtils.isNetworkAvailable(requireContext())) {
            statusIcon.setImageResource(android.R.drawable.presence_online)
            viewModel.fetchCountry()
        } else {
            statusIcon.setImageResource(android.R.drawable.presence_offline)
            Toast.makeText(requireContext(), "Makaynch l-internet (No internet)", Toast.LENGTH_LONG).show()
        }
    }

    private fun filterCountries(query: String) {
        if (query.isEmpty()) {
            adapter.updateData(allCountries)
            return
        }

        // Validation: Only allow letters and spaces
        if (!query.matches(Regex("^[a-zA-Z\\s]*$"))) {
            Toast.makeText(requireContext(), "Please use only letters for search", Toast.LENGTH_SHORT).show()
            return
        }

        val filtered = allCountries.filter {
            it.name.common.contains(query, ignoreCase = true) || 
            it.name.official.contains(query, ignoreCase = true)
        }
        adapter.updateData(filtered)
    }
}
