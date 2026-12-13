package ru.studyflow;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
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
    api = MockMvcBuilders.standaloneSetup(new TaskController(tasks)).build();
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
}
