package com.example.lab1.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val userName: String,
    val email: String,
    val password: String,
    val sex: Boolean,
): java.io.Serializable
