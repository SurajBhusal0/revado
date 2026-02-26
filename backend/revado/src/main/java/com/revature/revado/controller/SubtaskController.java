package com.revature.revado.controller;

import com.revature.revado.dto.request.SubtaskRequest;
import com.revature.revado.dto.response.ApiResponse;
import com.revature.revado.dto.response.SubtaskResponse;
import com.revature.revado.security.UserPrincipal;
import com.revature.revado.service.SubtaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/todos/{todoId}/subtasks")
@RequiredArgsConstructor
public class SubtaskController {

    private final SubtaskService subtaskService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<SubtaskResponse>>> getSubtasks(
            @PathVariable Long todoId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        List<SubtaskResponse> subtasks = subtaskService.getSubtasksByTodoId(todoId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success(subtasks));
    }

    @GetMapping("/{subtaskId}")
    public ResponseEntity<ApiResponse<SubtaskResponse>> getSubtask(
            @PathVariable Long todoId,
            @PathVariable Long subtaskId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        SubtaskResponse subtask = subtaskService.getSubtaskById(todoId, subtaskId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success(subtask));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<SubtaskResponse>> createSubtask(
            @PathVariable Long todoId,
            @Valid @RequestBody SubtaskRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        SubtaskResponse subtask = subtaskService.createSubtask(todoId, request, currentUser.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Subtask created successfully", subtask));
    }

    @PutMapping("/{subtaskId}")
    public ResponseEntity<ApiResponse<SubtaskResponse>> updateSubtask(
            @PathVariable Long todoId,
            @PathVariable Long subtaskId,
            @Valid @RequestBody SubtaskRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        SubtaskResponse subtask = subtaskService.updateSubtask(todoId, subtaskId, request, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Subtask updated successfully", subtask));
    }

    @PatchMapping("/{subtaskId}/toggle")
    public ResponseEntity<ApiResponse<SubtaskResponse>> toggleSubtaskComplete(
            @PathVariable Long todoId,
            @PathVariable Long subtaskId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        SubtaskResponse subtask = subtaskService.toggleSubtaskComplete(todoId, subtaskId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Subtask status toggled", subtask));
    }

    @DeleteMapping("/{subtaskId}")
    public ResponseEntity<ApiResponse<Void>> deleteSubtask(
            @PathVariable Long todoId,
            @PathVariable Long subtaskId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        subtaskService.deleteSubtask(todoId, subtaskId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Subtask deleted successfully", null));
    }
}
