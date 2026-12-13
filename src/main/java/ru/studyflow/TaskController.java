package ru.studyflow;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
  private final TaskRepository tasks;

  public TaskController(TaskRepository tasks) {
    this.tasks = tasks;
  }

  public record NewTask(
      @NotBlank @Size(max = 200) String title,
      @NotBlank @Size(max = 100) String subject,
      @NotNull LocalDate dueDate) {}

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Task create(@Valid @RequestBody NewTask input) {
    return tasks.insert(input.title().strip(), input.subject().strip(), input.dueDate());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
  public String invalid(MethodArgumentNotValidException error) {
    return "Некорректные поля: "
        + error.getBindingResult().getFieldErrors().stream().map(e -> e.getField()).toList();
  }

  @PutMapping("/{id}")
  public Task edit(@PathVariable long id, @Valid @RequestBody NewTask input) {
    return tasks
        .edit(id, input.title().strip(), input.subject().strip(), input.dueDate())
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Задача не найдена"));
  }

  @GetMapping
  public List<Task> list() {
    return tasks.list();
  }

  public record Completion(@NotNull Boolean completed) {}

  @PatchMapping("/{id}/status")
  public Task changeStatus(@PathVariable long id, @Valid @RequestBody Completion command) {
    return tasks
        .changeStatus(id, command.completed())
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Задача не найдена"));
  }
}
