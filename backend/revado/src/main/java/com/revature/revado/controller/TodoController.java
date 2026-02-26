package com.revature.revado.controller;

import com.revature.revado.dto.request.TodoRequest;
import com.revature.revado.dto.response.ApiResponse;
import com.revature.revado.dto.response.TodoResponse;
import com.revature.revado.security.UserPrincipal;
import com.revature.revado.service.TodoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/todos")
@RequiredArgsConstructor
public class TodoController {

    private final TodoService todoService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<TodoResponse>>> getAllTodos(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) Boolean completed) {
        List<TodoResponse> todos;
        if (completed != null) {
            todos = todoService.getTodosByCompleted(currentUser.getId(), completed);
        } else {
            todos = todoService.getAllTodos(currentUser.getId());
        }
        return ResponseEntity.ok(ApiResponse.success(todos));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TodoResponse>> getTodoById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        TodoResponse todo = todoService.getTodoById(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success(todo));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TodoResponse>> createTodo(
            @Valid @RequestBody TodoRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        TodoResponse todo = todoService.createTodo(request, currentUser.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Todo created successfully", todo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TodoResponse>> updateTodo(
            @PathVariable Long id,
            @Valid @RequestBody TodoRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        TodoResponse todo = todoService.updateTodo(id, request, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Todo updated successfully", todo));
    }

    @PatchMapping("/{id}/toggle")
    public ResponseEntity<ApiResponse<TodoResponse>> toggleTodoComplete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        TodoResponse todo = todoService.toggleTodoComplete(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Todo status toggled", todo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTodo(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        todoService.deleteTodo(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Todo deleted successfully", null));
    }
}
