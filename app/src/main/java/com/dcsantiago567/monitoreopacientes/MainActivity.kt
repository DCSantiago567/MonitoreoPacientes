package com.dcsantiago567.monitoreopacientes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.dcsantiago567.monitoreopacientes.navigation.AppNavigation
import com.dcsantiago567.monitoreopacientes.view.theme.MonitoreoPacientesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MonitoreoPacientesTheme {
                AppNavigation()
            }
        }
    }
}