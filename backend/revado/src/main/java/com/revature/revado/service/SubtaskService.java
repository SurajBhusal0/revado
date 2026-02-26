package com.revature.revado.service;

import com.revature.revado.dto.request.SubtaskRequest;
import com.revature.revado.dto.response.SubtaskResponse;
import com.revature.revado.exception.ResourceNotFoundException;
import com.revature.revado.exception.UnauthorizedException;
import com.revature.revado.model.Subtask;
import com.revature.revado.model.Todo;
import com.revature.revado.repository.SubtaskRepository;
import com.revature.revado.repository.TodoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SubtaskService {

    private final SubtaskRepository subtaskRepository;
    private final TodoRepository todoRepository;

    public List<SubtaskResponse> getSubtasksByTodoId(Long todoId, Long userId) {
        Todo todo = getTodoAndVerifyOwnership(todoId, userId);
        return subtaskRepository.findByTodoIdOrderByCreatedAtAsc(todo.getId())
                .stream()
                .map(this::mapToSubtaskResponse)
                .toList();
    }

    public SubtaskResponse getSubtaskById(Long todoId, Long subtaskId, Long userId) {
        getTodoAndVerifyOwnership(todoId, userId);
        Subtask subtask = subtaskRepository.findByIdAndTodoId(subtaskId, todoId)
                .orElseThrow(() -> new ResourceNotFoundException("Subtask", "id", subtaskId));
        return mapToSubtaskResponse(subtask);
    }

    @Transactional
    public SubtaskResponse createSubtask(Long todoId, SubtaskRequest request, Long userId) {
        Todo todo = getTodoAndVerifyOwnership(todoId, userId);

        Subtask subtask = Subtask.builder()
                .title(request.getTitle())
                .todo(todo)
                .build();

        subtask = subtaskRepository.save(subtask);
        return mapToSubtaskResponse(subtask);
    }

    @Transactional
    public SubtaskResponse updateSubtask(Long todoId, Long subtaskId, SubtaskRequest request, Long userId) {
        getTodoAndVerifyOwnership(todoId, userId);
        Subtask subtask = subtaskRepository.findByIdAndTodoId(subtaskId, todoId)
                .orElseThrow(() -> new ResourceNotFoundException("Subtask", "id", subtaskId));

        subtask.setTitle(request.getTitle());
        subtask = subtaskRepository.save(subtask);
        return mapToSubtaskResponse(subtask);
    }

    @Transactional
    public SubtaskResponse toggleSubtaskComplete(Long todoId, Long subtaskId, Long userId) {
        getTodoAndVerifyOwnership(todoId, userId);
        Subtask subtask = subtaskRepository.findByIdAndTodoId(subtaskId, todoId)
                .orElseThrow(() -> new ResourceNotFoundException("Subtask", "id", subtaskId));

        subtask.setCompleted(!subtask.isCompleted());
        subtask = subtaskRepository.save(subtask);
        return mapToSubtaskResponse(subtask);
    }

    @Transactional
    public void deleteSubtask(Long todoId, Long subtaskId, Long userId) {
        getTodoAndVerifyOwnership(todoId, userId);
        Subtask subtask = subtaskRepository.findByIdAndTodoId(subtaskId, todoId)
                .orElseThrow(() -> new ResourceNotFoundException("Subtask", "id", subtaskId));
        subtaskRepository.delete(subtask);
    }

    private Todo getTodoAndVerifyOwnership(Long todoId, Long userId) {
        Todo todo = todoRepository.findById(todoId)
                .orElseThrow(() -> new ResourceNotFoundException("Todo", "id", todoId));
        if (!todo.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You don't have permission to access this todo's subtasks");
        }
        return todo;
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
