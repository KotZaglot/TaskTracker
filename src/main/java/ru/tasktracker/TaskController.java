package ru.tasktracker;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
  private final TaskRepository tasks;

  public TaskController(TaskRepository tasks) {
    this.tasks = tasks;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Task create(@Valid @RequestBody TaskInput input) {
    return tasks.insert(input.title(), input.subject(), input.dueDate());
  }

  @PutMapping("/{id}")
  public Task edit(@PathVariable long id, @Valid @RequestBody TaskInput input) {
    return tasks
        .edit(id, input.title(), input.subject(), input.dueDate())
        .orElseThrow(TaskErrors::missing);
  }

  @GetMapping
  public List<Task> list(@RequestParam(required = false) @Min(1) @Max(200) Integer limit) {
    return tasks.list(limit);
  }

  public record Completion(@NotNull Boolean completed) {}

  @PatchMapping("/{id}/status")
  public Task changeStatus(@PathVariable long id, @Valid @RequestBody Completion command) {
    return tasks.changeStatus(id, command.completed()).orElseThrow(TaskErrors::missing);
  }
}
