package ru.tasktracker;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public record Task(long id, String title, String subject, LocalDate dueDate, TaskStatus status) {
  static Task map(ResultSet row, int rowNumber) throws SQLException {
    return new Task(
        row.getLong("id"),
        row.getString("title"),
        row.getString("subject"),
        row.getObject("due_date", LocalDate.class),
        TaskStatus.fromCompleted(row.getBoolean("completed")));
  }
}
