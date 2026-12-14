package ru.tasktracker;

public enum TaskStatus {
  OPEN,
  DONE;

  public static TaskStatus fromCompleted(boolean completed) {
    return completed ? DONE : OPEN;
  }
}
