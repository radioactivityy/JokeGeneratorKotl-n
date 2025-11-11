package com.example.jokegenerator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class JokeState {
    object Initial : JokeState()
    object Loading : JokeState()
    data class Success(val joke: JokeResponse) : JokeState()
    data class Error(val message: String) : JokeState()
}

class JokeViewModel : ViewModel() {
    private val repository = JokeRepository()

    private val _jokeState = MutableStateFlow<JokeState>(JokeState.Initial)
    val jokeState: StateFlow<JokeState> = _jokeState.asStateFlow()

    fun fetchRandomJoke() {
        viewModelScope.launch {
            _jokeState.value = JokeState.Loading
            val result = repository.getRandomJoke(FilterMode.NO_FILTER)  // Using NO_FILTER
            _jokeState.value = if (result.isSuccess) {
                JokeState.Success(result.getOrThrow())
            } else {
                JokeState.Error(result.exceptionOrNull()?.message ?: "Unknown error")
            }
        }
    }

    fun fetchJokeByCategory(category: String) {
        viewModelScope.launch {
            _jokeState.value = JokeState.Loading
            val result = repository.getJokeByCategory(category, FilterMode.NO_FILTER)  // Using NO_FILTER
            _jokeState.value = if (result.isSuccess) {
                JokeState.Success(result.getOrThrow())
            } else {
                JokeState.Error(result.exceptionOrNull()?.message ?: "Unknown error")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        repository.close()
    }
}