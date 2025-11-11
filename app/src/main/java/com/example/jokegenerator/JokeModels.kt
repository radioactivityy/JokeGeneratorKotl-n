package com.example.jokegenerator

import kotlinx.serialization.Serializable

@Serializable
data class JokeResponse(
    val type: String,
    val setup: String? = null,
    val delivery: String? = null,
    val joke: String? = null,
    val error: Boolean = false,
    val category: String? = null,
    val flags: Flags? = null
)

@Serializable
data class Flags(
    val nsfw: Boolean = true,
    val religious: Boolean = true,
    val political: Boolean = true,
    val racist: Boolean = true,
    val sexist: Boolean = false,
    val explicit: Boolean = false
)