package ru.tisbi.auraspa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.tisbi.auraspa.ui.MainViewModel
import ru.tisbi.auraspa.ui.navigation.AuraSpaNav
import ru.tisbi.auraspa.ui.theme.AuraSpaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AuraSpaTheme {
                val vm: MainViewModel = viewModel()
                AuraSpaNav(vm)
            }
        }
    }
}
