package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.dto.TaskDTO;
import org.example.entity.Task;
import org.example.repository.TaskRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskRepository taskRepository;

    @GetMapping
    public ResponseEntity<List<TaskDTO>> getAll(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        List<Task> tasks = taskRepository.findByUserIdOrderBySortOrderAscCreatedAtDesc(userId);
        List<TaskDTO> dtos = tasks.stream().map(t -> TaskDTO.builder()
                .id(t.getId())
                .text(t.getText())
                .done(t.getDone())
                .tag(t.getTag())
                .priority(t.getPriority())
                .remindTime(t.getRemindTime())
                .sortOrder(t.getSortOrder())
                .build()
        ).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PostMapping
    public ResponseEntity<TaskDTO> create(Authentication auth, @RequestBody TaskDTO dto) {
        Long userId = (Long) auth.getPrincipal();
        Task task = Task.builder()
                .userId(userId)
                .text(dto.getText())
                .done(dto.getDone() != null ? dto.getDone() : false)
                .tag(dto.getTag())
                .priority(dto.getPriority() != null ? dto.getPriority() : 0)
                .remindTime(dto.getRemindTime())
                .sortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0)
                .build();
        task = taskRepository.save(task);
        dto.setId(task.getId());
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskDTO> update(Authentication auth, @PathVariable Long id, @RequestBody TaskDTO dto) {
        Long userId = (Long) auth.getPrincipal();
        Task task = taskRepository.findById(id).orElse(null);
        if (task == null || !task.getUserId().equals(userId)) {
            return ResponseEntity.notFound().build();
        }
        if (dto.getText() != null) task.setText(dto.getText());
        if (dto.getDone() != null) task.setDone(dto.getDone());
        if (dto.getTag() != null) task.setTag(dto.getTag());
        if (dto.getPriority() != null) task.setPriority(dto.getPriority());
        if (dto.getRemindTime() != null) task.setRemindTime(dto.getRemindTime());
        if (dto.getSortOrder() != null) task.setSortOrder(dto.getSortOrder());
        taskRepository.save(task);
        dto.setId(task.getId());
        return ResponseEntity.ok(dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(Authentication auth, @PathVariable Long id) {
        Long userId = (Long) auth.getPrincipal();
        Task task = taskRepository.findById(id).orElse(null);
        if (task == null || !task.getUserId().equals(userId)) {
            return ResponseEntity.notFound().build();
        }
        taskRepository.delete(task);
        return ResponseEntity.ok().build();
    }
}
