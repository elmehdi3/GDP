package com.example.gdp

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.gdp.Adapter.GdpAdapter
import com.example.gdp.viewModel.GdpViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: GdpViewModel
    private lateinit var adapter: GdpAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
    }
}