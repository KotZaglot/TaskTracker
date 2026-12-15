package ru.tasktracker;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class TaskControllerTest {
  private final TaskRepository tasks = mock(TaskRepository.class);
  private final LocalDate date = LocalDate.of(2026, 12, 14);
  private MockMvc api;

  @BeforeEach
  void setUp() {
    api =
        MockMvcBuilders.standaloneSetup(new TaskController(tasks))
            .setControllerAdvice(new TaskErrors())
            .build();
  }

  @Test
  void createReturnsIdAndOpenStatus() throws Exception {
    when(tasks.insert("Lab", "Java", date))
        .thenReturn(new Task(1, "Lab", "Java", date, TaskStatus.OPEN));
    api.perform(
            post("/api/tasks")
                .contentType("application/json")
                .content(
                    """
        {"title":" Lab ","subject":"Java","dueDate":"2026-12-14"}
        """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.status").value("OPEN"));
  }

  @Test
  void rejectsWhitespaceBeforeInsert() throws Exception {
    api.perform(
            post("/api/tasks")
                .contentType("application/json")
                .content(
                    """
        {"title":"   ","subject":"Java","dueDate":"2026-12-14"}
        """))
        .andExpect(status().isUnprocessableEntity());
    verifyNoInteractions(tasks);
  }

  @Test
  void emptyListIsAnArray() throws Exception {
    when(tasks.list(null, "", null, "")).thenReturn(List.of());
    api.perform(get("/api/tasks"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray())
        .andExpect(jsonPath("$").isEmpty());
  }

  @Test
  void returnsDatesInRepositoryOrder() throws Exception {
    when(tasks.list(null, "", null, ""))
        .thenReturn(
            List.of(
                new Task(2, "First", "Java", date, TaskStatus.OPEN),
                new Task(1, "Later", "Java", date.plusDays(1), TaskStatus.DONE)));
    api.perform(get("/api/tasks"))
        .andExpect(jsonPath("$[0].id").value(2))
        .andExpect(jsonPath("$[1].id").value(1));
  }

  @Test
  void completesAndReopens() throws Exception {
    for (boolean completed : new boolean[] {true, false}) {
      String expected = completed ? "DONE" : "OPEN";
      when(tasks.changeStatus(1, completed))
          .thenReturn(Optional.of(new Task(1, "Lab", "Java", date, TaskStatus.valueOf(expected))));
      api.perform(
              patch("/api/tasks/1/status")
                  .contentType("application/json")
                  .content("{\"completed\":" + completed + "}"))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.status").value(expected));
    }
  }

  @Test
  void missingStatusIsNotReopen() throws Exception {
    api.perform(patch("/api/tasks/1/status").contentType("application/json").content("{}"))
        .andExpect(status().isUnprocessableEntity());
    verifyNoInteractions(tasks);
  }

  @Test
  void unknownTaskReturns404() throws Exception {
    when(tasks.changeStatus(99, true)).thenReturn(Optional.empty());
    api.perform(
            patch("/api/tasks/99/status")
                .contentType("application/json")
                .content("{\"completed\":true}"))
        .andExpect(status().isNotFound());
  }
}
