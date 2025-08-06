package com.example.todoapp.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todoapp.viewmodel.TaskListViewModel

@Composable
fun MainInputListView(modifier: Modifier, viewModel: TaskListViewModel = viewModel()) {
    // Collect the entire UI state as a single object
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = modifier.padding(12.dp))
    {
        TaskInputView(
            modifier = Modifier.weight(1f),
            taskText = uiState.inputText,
            onTaskTextChange = viewModel::onTextChange,
            onTaskAdd = viewModel::addTask
        )
        Spacer(modifier = Modifier.padding(vertical = 8.dp))
        TaskList(
            modifier = Modifier.weight(6f),
            tasks = uiState.tasks
        )
    }
}