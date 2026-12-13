package ru.studyflow;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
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

  Optional<Task> edit(long id, String title, String subject, LocalDate dueDate) {
    return db
        .query(
            "UPDATE tasks SET title = ?, subject = ?, due_date = ? WHERE id = ? RETURNING *",
            Task::map,
            title,
            subject,
            dueDate,
            id)
        .stream()
        .findFirst();
  }

  List<Task> list() {
    return db.query("SELECT * FROM tasks ORDER BY due_date, id", Task::map);
  }

  Optional<Task> changeStatus(long id, boolean completed) {
    return db
        .query("UPDATE tasks SET completed = ? WHERE id = ? RETURNING *", Task::map, completed, id)
        .stream()
        .findFirst();
  }
}
