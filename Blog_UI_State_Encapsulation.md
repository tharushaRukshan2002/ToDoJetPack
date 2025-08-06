# Implementing UI State Encapsulation and Single Source of Truth in Android Apps

As Android development evolves, managing application state effectively has become increasingly important. In this blog post, I'll share how I implemented UI State Encapsulation and Single Source of Truth in a simple Todo app using Jetpack Compose and Kotlin, and why this pattern dramatically improves your application architecture.

## The Problem with Fragmented State

In many Android applications, state management starts simple but quickly becomes complex. Consider this initial implementation of a ViewModel for a Todo app:

```kotlin
class TaskListViewModel : ViewModel() {
    private val _tasks = MutableStateFlow<List<String>>(emptyList())
    val tasks: StateFlow<List<String>> = _tasks

    private val _text = MutableStateFlow("")
    val text: StateFlow<String> = _text

    fun onTextChange(newText: String) {
        _text.value = newText
    }

    fun addTask() {
        val current = _tasks.value.toMutableList()
        if (_text.value.isNotBlank()) {
            current.add(_text.value)
            _tasks.value = current
            _text.value = ""
        }
    }
}
```

While this works for simple use cases, it has several drawbacks:
- State is fragmented across multiple `StateFlow` objects
- Updates to related pieces of state aren't atomic
- It's harder to maintain consistency between different state properties
- Adding new state properties requires creating new flows

## Enter UI State Encapsulation

UI State Encapsulation addresses these issues by consolidating all UI-related state into a single data class and managing it as one unit. Here's how I refactored the Todo app:

```kotlin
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
```

## Benefits of Single Source of Truth

### 1. Consistency and Predictability

With a single state object, there's no risk of inconsistency between related state properties. When adding a task, both the task list update and the input field clearing happen atomically in a single state update.

### 2. Simplified UI Observation

In my Compose UI, I now only need to observe a single state flow:

```kotlin
@Composable
fun MainInputListView(modifier: Modifier, viewModel: TaskListViewModel = viewModel()) {
    // Collect the entire UI state as a single object
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = modifier.padding(12.dp)) {
        TaskInputView(
            modifier = Modifier.weight(1f), 
            taskText = uiState.inputText,
            onTaskTextChange = viewModel::onTextChange,
            onTaskAdd = viewModel::addTask
        )
        // ...
        TaskList(
            modifier = Modifier.weight(6f), 
            tasks = uiState.tasks
        )
    }
}
```

This simplifies the UI layer and makes the relationship between state and UI clearer.

### 3. Improved Testability

Testing becomes much more straightforward since you can verify the entire state after an action:

```kotlin
@Test
fun addTask_addsTaskAndClearsInput() {
    // Given
    val viewModel = TaskListViewModel()
    viewModel.onTextChange("Buy groceries")
    
    // When
    viewModel.addTask()
    
    // Then
    val currentState = viewModel.uiState.value
    assertEquals("", currentState.inputText)
    assertEquals(listOf("Buy groceries"), currentState.tasks)
}
```

### 4. Enhanced Error and Loading State Management

By including `isLoading` and `errorMessage` in the state class, I've prepared the app for asynchronous operations and error handling:

```kotlin
if (uiState.isLoading) {
    CircularProgressIndicator()
}

uiState.errorMessage?.let { error ->
    ErrorMessage(message = error)
}
```

## Unidirectional Data Flow in Action

One of the most powerful aspects of this pattern is how it enforces unidirectional data flow. Here's how data flows through my Todo app:

1. **State lives in the ViewModel** - The `TaskListUiState` is the single source of truth
2. **UI observes and renders based on state** - Compose UI collects the state flow and renders accordingly
3. **UI sends events up to the ViewModel** - User interactions trigger function calls on the ViewModel
4. **ViewModel updates state in response** - State updates trigger UI recomposition

This creates a clear, predictable cycle:
- User types "Buy groceries" → `onTextChange("Buy groceries")` → state updates → UI shows "Buy groceries"
- User clicks Add → `addTask()` → state updates with new task and empty input → UI shows updated task list and empty input field

## Is This Approach Memory-Heavy?

A common concern is that creating new state objects for each update might be memory-intensive. In practice, for most applications, the memory impact is negligible:

- Modern garbage collectors efficiently handle short-lived objects
- Kotlin's data classes are optimized for these use cases
- The benefits in code quality and maintainability far outweigh the minor memory overhead

For larger applications with complex state, consider:
- Using immutable collections libraries like Kotlin's `kotlinx.collections.immutable`
- Splitting large state objects into logical sub-states if needed

## Conclusion

Implementing UI State Encapsulation and Single Source of Truth has significantly improved my Todo app's architecture. The code is more maintainable, predictable, and ready for future enhancements.

By consolidating state into a single data class and enforcing unidirectional data flow, I've eliminated an entire category of potential bugs while making the codebase easier to understand and extend.

If you're building Android apps with Jetpack Compose, I highly recommend adopting this pattern from the start—it sets a solid foundation that will pay dividends as your application grows in complexity.

_What patterns do you use for state management in your Android applications? Share your experiences in the comments below!_
