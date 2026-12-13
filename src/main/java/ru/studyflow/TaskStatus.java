package ru.studyflow;

public enum TaskStatus {
  OPEN,
  DONE;

  public static TaskStatus fromCompleted(boolean completed) {
    return completed ? DONE : OPEN;
  }
}
