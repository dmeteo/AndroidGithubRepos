package com.example.androidproj.data.models

data class Repository(
    val id: Long,
    val name: String,
    val owner: String,
    val avatarUrl: String = "",
    val description: String,
    val stars: Int,
    val forks: Int,
    val language: String,
    val updatedAt: String,
    val license: String? = null,
    val topics: List<String> = emptyList(),
    val readme: String = ""
)