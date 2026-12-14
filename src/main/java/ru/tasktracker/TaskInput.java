package ru.tasktracker;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record TaskInput(
    @NotBlank @Size(max = 200) String title,
    @NotBlank @Size(max = 100) String subject,
    @NotNull LocalDate dueDate) {
  public TaskInput {
    title = normalize(title);
    subject = normalize(subject);
  }

  private static String normalize(String text) {
    return text == null ? null : text.strip();
  }
}
