package com.asfalis.app.domain.model

data class User(
    val id: String,
    val displayName: String,
    val email: String,
    val emailVerified: Boolean
)
