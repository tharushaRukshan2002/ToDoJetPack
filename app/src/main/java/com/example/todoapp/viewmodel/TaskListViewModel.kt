package com.example.todoapp.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class TaskListUiState(
    val tasks: List<String> = emptyList(),
    val inputText: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class TaskListViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(TaskListUiState())
    val uiState: StateFlow<TaskListUiState> = _uiState.asStateFlow()

    fun onTextChange(newText: String) {
        _uiState.update { currentState ->
            currentState.copy(inputText = newText)
        }
    }

    fun addTask() {
        val currentText = _uiState.value.inputText
        if (currentText.isNotBlank()) {
            _uiState.update { currentState ->
                currentState.copy(
                    tasks = currentState.tasks + currentText,
                    inputText = "" // Reset the input field
                )
            }
        }
    }
}