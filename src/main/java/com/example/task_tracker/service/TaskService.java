package com.example.task_tracker.service;

import com.example.task_tracker.domain.Task;
import com.example.task_tracker.domain.TaskStatus;

import java.util.List;

public interface TaskService {

    List<Task> getTaskList();
    List<Task> getTaskListByStatus(String status);
    boolean saveTask(Task task);
    boolean updateTask(Integer id, Task task);
    void deleteTask(int id);

}
