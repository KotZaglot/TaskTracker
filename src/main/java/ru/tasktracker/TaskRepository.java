package ru.tasktracker;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.support.DataAccessUtils;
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
    return updateOne(
        "UPDATE tasks SET title = ?, subject = ?, due_date = ? WHERE id = ? RETURNING *",
        title,
        subject,
        dueDate,
        id);
  }

  boolean delete(long id) {
    return db.update("DELETE FROM tasks WHERE id = ?", id) == 1;
  }

  List<Task> list(Integer limit, String subject, TaskStatus status, String query) {
    if (subject.isEmpty() && status == null && query.isEmpty()) {
      return db.query("SELECT * FROM tasks ORDER BY due_date, id LIMIT ?", Task::map, limit);
    }
    return db.query(
        """
        SELECT * FROM tasks
        WHERE (? = '' OR lower(subject) = lower(?))
          AND completed = coalesce(?, completed)
          AND strpos(lower(title), lower(?)) > 0
        ORDER BY due_date, id LIMIT ?
        """,
        Task::map,
        subject,
        subject,
        status == null ? null : status == TaskStatus.DONE,
        query,
        limit);
  }

  Optional<Task> changeStatus(long id, boolean completed) {
    return updateOne("UPDATE tasks SET completed = ? WHERE id = ? RETURNING *", completed, id);
  }

  private Optional<Task> updateOne(String sql, Object... params) {
    return DataAccessUtils.optionalResult(db.query(sql, Task::map, params));
  }
}
