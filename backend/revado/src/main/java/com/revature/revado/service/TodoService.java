package com.revature.revado.service;

import com.revature.revado.dto.request.TodoRequest;
import com.revature.revado.dto.response.SubtaskResponse;
import com.revature.revado.dto.response.TodoResponse;
import com.revature.revado.exception.ResourceNotFoundException;
import com.revature.revado.model.Subtask;
import com.revature.revado.model.Todo;
import com.revature.revado.model.User;
import com.revature.revado.repository.TodoRepository;
import com.revature.revado.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TodoService {

    private final TodoRepository todoRepository;
    private final UserRepository userRepository;

    public List<TodoResponse> getAllTodos(Long userId) {
        return todoRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::mapToTodoResponse)
                .toList();
    }

    public List<TodoResponse> getTodosByCompleted(Long userId, boolean completed) {
        return todoRepository.findByUserIdAndCompletedOrderByCreatedAtDesc(userId, completed)
                .stream()
                .map(this::mapToTodoResponse)
                .toList();
    }

    public TodoResponse getTodoById(Long todoId, Long userId) {
        Todo todo = todoRepository.findByIdAndUserId(todoId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Todo", "id", todoId));
        return mapToTodoResponse(todo);
    }

    @Transactional
    public TodoResponse createTodo(TodoRequest request, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Todo todo = Todo.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .user(user)
                .build();

        todo = todoRepository.save(todo);
        return mapToTodoResponse(todo);
    }

    @Transactional
    public TodoResponse updateTodo(Long todoId, TodoRequest request, Long userId) {
        Todo todo = todoRepository.findByIdAndUserId(todoId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Todo", "id", todoId));

        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());

        todo = todoRepository.save(todo);
        return mapToTodoResponse(todo);
    }

    @Transactional
    public TodoResponse toggleTodoComplete(Long todoId, Long userId) {
        Todo todo = todoRepository.findByIdAndUserId(todoId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Todo", "id", todoId));

        todo.setCompleted(!todo.isCompleted());
        todo = todoRepository.save(todo);
        return mapToTodoResponse(todo);
    }

    @Transactional
    public void deleteTodo(Long todoId, Long userId) {
        Todo todo = todoRepository.findByIdAndUserId(todoId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Todo", "id", todoId));
        todoRepository.delete(todo);
    }

    private TodoResponse mapToTodoResponse(Todo todo) {
        List<SubtaskResponse> subtaskResponses = todo.getSubtasks() != null
                ? todo.getSubtasks().stream().map(this::mapToSubtaskResponse).toList()
                : List.of();

        return TodoResponse.builder()
                .id(todo.getId())
                .title(todo.getTitle())
                .description(todo.getDescription())
                .completed(todo.isCompleted())
                .subtasks(subtaskResponses)
                .createdAt(todo.getCreatedAt())
                .updatedAt(todo.getUpdatedAt())
                .build();
    }

    private SubtaskResponse mapToSubtaskResponse(Subtask subtask) {
        return SubtaskResponse.builder()
                .id(subtask.getId())
                .title(subtask.getTitle())
                .completed(subtask.isCompleted())
                .todoId(subtask.getTodo().getId())
                .createdAt(subtask.getCreatedAt())
                .updatedAt(subtask.getUpdatedAt())
                .build();
    }
}
