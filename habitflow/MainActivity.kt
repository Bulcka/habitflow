package com.example.habitflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.habitflow.ui.App
import com.example.habitflow.ui.HabitTheme
import com.example.habitflow.ui.MainVm

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val vm: MainVm = viewModel()
            val dark by vm.dark.collectAsState()
            HabitTheme(dark) { App(vm) }
        }
    }
}
