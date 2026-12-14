package ru.tasktracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = "jdbc:postgresql://.+/tasktracker_test")
class TaskScenarioTest {
  @Autowired MockMvc api;
  @Autowired ObjectMapper mapper;

  private String data(String name, int day) {
    return """
        {"title":"%s","subject":"Java","dueDate":"2026-12-%d"}
        """
        .formatted(name, day);
  }

  private long create(String name, int day) throws Exception {
    var response =
        api.perform(post("/api/tasks").contentType("application/json").content(data(name, day)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("OPEN"))
            .andReturn()
            .getResponse();
    return mapper.readTree(response.getContentAsByteArray()).get("id").asLong();
  }

  @Test
  void rejectsInvalidInputWithoutPersisting() throws Exception {
    api.perform(post("/api/tasks").contentType("application/json").content(data(" ", 12)))
        .andExpect(status().isUnprocessableEntity());
    api.perform(get("/api/tasks")).andExpect(jsonPath("$").isEmpty());
  }

  @Test
  void ordersByDateThenId() throws Exception {
    create("Late", 15);
    long first = create("First", 12);
    long second = create("Second", 12);
    api.perform(get("/api/tasks"))
        .andExpect(jsonPath("$[0].id").value(first))
        .andExpect(jsonPath("$[1].id").value(second))
        .andExpect(jsonPath("$[2].title").value("Late"));
  }

  @Test
  void limitsNearestTasks() throws Exception {
    create("Late", 15);
    create("First", 12);
    api.perform(get("/api/tasks?limit=1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].title").value("First"));
    api.perform(get("/api/tasks?limit=0")).andExpect(status().isBadRequest());
    api.perform(get("/api/tasks?limit=201")).andExpect(status().isBadRequest());
  }

  private void complete(long id, boolean done) throws Exception {
    api.perform(
            patch("/api/tasks/{id}/status", id)
                .contentType("application/json")
                .content("{\"completed\":" + done + "}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value(done ? "DONE" : "OPEN"));
  }

  @Test
  void editPreservesCompletionAndReopens() throws Exception {
    long id = create("Initial", 12);
    complete(id, true);
    api.perform(
            put("/api/tasks/{id}", id)
                .contentType("application/json")
                .content(data("Updated", 16).replace("Java", "SQL")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(id));
    api.perform(get("/api/tasks"))
        .andExpect(jsonPath("$[0].title").value("Updated"))
        .andExpect(jsonPath("$[0].subject").value("SQL"))
        .andExpect(jsonPath("$[0].dueDate").value("2026-12-16"))
        .andExpect(jsonPath("$[0].status").value("DONE"));
    complete(id, false);
    api.perform(get("/api/tasks")).andExpect(jsonPath("$[0].status").value("OPEN"));
  }

  @Test
  void missingTaskDoesNotCreateOne() throws Exception {
    api.perform(put("/api/tasks/-1").contentType("application/json").content(data("Missing", 12)))
        .andExpect(status().isNotFound());
    assertEquals(
        "[]", api.perform(get("/api/tasks")).andReturn().getResponse().getContentAsString());
  }
}
