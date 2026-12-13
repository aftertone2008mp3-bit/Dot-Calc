package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.local.CalcDatabase
import com.example.data.network.CurrencyApiService
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.CalcRepository
import com.example.data.repository.CurrencyRepository
import com.example.ui.DotCalcApp
import com.example.ui.viewmodel.ConverterViewModel
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val db = CalcDatabase.getInstance(applicationContext)
        val prefsRepo = UserPreferencesRepository(applicationContext)
        val calcRepo = CalcRepository(db.calcDao())
        val currencyApi = CurrencyApiService.create()
        val currencyRepo = CurrencyRepository(currencyApi, prefsRepo)

        val mainViewModel = ViewModelProvider(
            this,
            MainViewModel.Factory(prefsRepo, calcRepo)
        )[MainViewModel::class.java]

        val converterViewModel = ViewModelProvider(
            this,
            ConverterViewModel.Factory(currencyRepo, calcRepo, prefsRepo)
        )[ConverterViewModel::class.java]

        setContent {
            DotCalcApp(
                mainViewModel = mainViewModel,
                converterViewModel = converterViewModel
            )
        }
    }
}
