package ru.studyflow;

import java.time.LocalDate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class TaskRepository {
  private final JdbcTemplate db;

  public TaskRepository(JdbcTemplate db) {
    this.db = db;
  }

  Task insert(String title, String subject, LocalDate dueDate) {
    return db.queryForObject(
        "INSERT INTO tasks(title, subject, due_date) VALUES (?, ?, ?) RETURNING *",
        Task::map,
        title,
        subject,
        dueDate);
  }
}
