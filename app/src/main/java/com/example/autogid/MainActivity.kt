package com.example.autogid


import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.Fragment
import com.example.autogid.databinding.ActivityMainBinding


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding




    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)


        setContentView(binding.root)

        val btnGarage = binding.ibGarage
        val btnSettings = binding.ibSettings
        val btnMap = binding.ibMap



        btnGarage.setOnClickListener {
            openFragment(GarageFragment())
        }
        btnSettings.setOnClickListener {
            openFragment(SettingsFragment())
        }
        btnMap.setOnClickListener {
            openFragment(MappingFragment())
        }

    }

        private fun  openFragment(fragment: Fragment){
            supportFragmentManager.beginTransaction().replace(R.id.fcv,fragment).commit()
        }

    }
