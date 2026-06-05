package com.pasajero.app.ui.main

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pasajero.app.databinding.ActivityMainBinding

/** Hosts the Navigation graph (map is the start destination). */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}
