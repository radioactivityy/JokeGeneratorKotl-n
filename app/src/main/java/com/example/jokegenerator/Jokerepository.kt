package com.example.jokegenerator

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

enum class FilterMode {
    SAFE,           // Filter everything offensive
    CUSTOM,         // Custom blacklist
    NO_FILTER       // No filtering (educational only)
}

class JokeRepository {
    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
    }

    suspend fun getRandomJoke(filterMode: FilterMode = FilterMode.SAFE): Result<JokeResponse> {
        return try {
            val url = when (filterMode) {
                FilterMode.SAFE ->
                    "https://v2.jokeapi.dev/joke/Any?safe-mode"

                FilterMode.CUSTOM ->

                    "https://v2.jokeapi.dev/joke/Any?blacklistFlags=nsfw,explicit"

                FilterMode.NO_FILTER ->
                    "https://v2.jokeapi.dev/joke/Any"
            }

            val response: JokeResponse = client.get(url).body()
            if (response.error) {
                Result.failure(Exception("Failed to fetch joke"))
            } else {
                Result.success(response)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getJokeByCategory(category: String, filterMode: FilterMode = FilterMode.SAFE): Result<JokeResponse> {
        return try {
            val url = when (filterMode) {
                FilterMode.SAFE ->
                    "https://v2.jokeapi.dev/joke/$category?safe-mode"

                FilterMode.CUSTOM ->
                    "https://v2.jokeapi.dev/joke/$category?blacklistFlags=nsfw,explicit"

                FilterMode.NO_FILTER ->
                    "https://v2.jokeapi.dev/joke/$category"
            }

            val response: JokeResponse = client.get(url).body()
            if (response.error) {
                Result.failure(Exception("Failed to fetch joke"))
            } else {
                Result.success(response)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun close() {
        client.close()
    }
}