package com.example.suitschoolapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UsersUiState(
    val users: List<User> = emptyList(),
    val page: Int = 0,
    val totalPages: Int = 1,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null
) {
    val hasMore get() = page < totalPages
}

class UsersViewModel : ViewModel() {
    private val repository = UserRepository()
    private val _state = MutableStateFlow(UsersUiState())
    val state = _state.asStateFlow()
    private var job: Job? = null

    init { loadNext() }

    fun refresh() {
        job?.cancel()
        fetch(page = 1, refreshing = true)
    }

    fun loadNext() {
        val s = _state.value
        if (!s.isLoading && s.hasMore) fetch(page = s.page + 1, refreshing = false)
    }

    private fun fetch(page: Int, refreshing: Boolean) {
        _state.update { it.copy(isLoading = true, isRefreshing = refreshing, error = null) }
        job = viewModelScope.launch {
            try {
                val result = repository.getUsers(page)
                _state.update {
                    it.copy(
                        users = if (page == 1) result.users else it.users + result.users,
                        page = page,
                        totalPages = result.totalPages,
                        isLoading = false,
                        isRefreshing = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, isRefreshing = false, error = e.toMessage()) }
            }
        }
    }
}