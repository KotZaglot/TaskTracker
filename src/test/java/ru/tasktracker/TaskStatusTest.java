package ru.tasktracker;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TaskStatusTest {
  @Test
  void mapsCompletionToStatus() {
    assertEquals(TaskStatus.OPEN, TaskStatus.fromCompleted(false));
    assertEquals(TaskStatus.DONE, TaskStatus.fromCompleted(true));
  }
}
