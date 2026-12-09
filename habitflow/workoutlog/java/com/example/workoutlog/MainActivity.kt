package com.example.workoutlog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.workoutlog.ui.WorkoutApp
import com.example.workoutlog.ui.WorkoutTheme
import com.example.workoutlog.ui.WorkoutVm

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: WorkoutVm = viewModel()
            val theme by vm.theme.collectAsState()
            WorkoutTheme(themeMode = theme) {
                WorkoutApp(vm)
            }
        }
    }
}
