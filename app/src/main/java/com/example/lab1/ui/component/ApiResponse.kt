package com.example.lab1.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

interface ApiResponse {

    val id: Any

    @Composable
    fun Content(modifier: Modifier = Modifier)
}
