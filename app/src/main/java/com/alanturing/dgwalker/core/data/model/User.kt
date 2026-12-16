package com.alanturing.dgwalker.core.data.model

data class User(
    val id: String,
    val username: String,
    val email: String,
    val bio: String? = null,
    val createdAt: String? = null
)
