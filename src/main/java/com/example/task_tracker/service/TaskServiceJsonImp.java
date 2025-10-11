package com.example.task_tracker.service;

import com.example.task_tracker.domain.Task;
import com.example.task_tracker.domain.TaskStatus;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;


public class TaskServiceJsonImp implements TaskService{

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String PATH = "src/main/resources/task.json";



    @Override
    public List<Task> getTaskList() {
        return getList();
    }

    @Override
    public List<Task> getTaskListByStatus(String status) {
        List<Task> taskList = getTaskList();

        return taskList.stream()
                .filter(task -> task.getStatus().equals(status))
                .collect(Collectors.toList());
    }

    @Override
    public boolean saveTask(Task task) {
        List<Task> taskList = getList();
        Task taskSave = addData(task, taskList);
        taskList.add(taskSave);
        return updateWrite(taskList);
    }

    @Override
    public boolean updateTask(Integer id, Task task) {
        List<Task> taskList = getTaskList();
        Task taskModify = findById(id);
        if(!taskModify.getDescription().equals(task.getDescription())){
            taskModify.setDescription(task.getDescription());
        }
        if(!taskModify.getStatus().equals(task.getStatus())){
            taskModify.setStatus(task.getStatus());
        }
        taskList.set(id,task);
        return updateWrite(taskList);
    }

    @Override
    public void deleteTask(int id) {
        List<Task> taskList = getTaskList();
        taskList.remove(id);
        updateWrite(taskList);
    }

    /**
     * method to update file json
     * @param taskList
     * @return
     */
    private boolean updateWrite(List<Task> taskList){
        try {
            objectMapper.writeValue(new File(PATH),taskList);
            return true;
        }catch (IOException e){
            System.out.println(e.getMessage());
            return false;
        }
    }

    /**
     * method to get the task list
     * @return task list
     */
    private List<Task> getList(){
        try {
            return objectMapper.readValue(this.getClass().getResourceAsStream("/task.json"),
                    new TypeReference<List<Task>>(){});
        }catch (IOException e){
            System.out.println(e.getMessage());
        }
        return Collections.emptyList();
    }

    /**
     * method to add the task id  and the creation date
     * @param task
     * @param taskList
     * @return
     */
    private Task addData(Task task, List<Task> taskList){
        int newId;
        if(taskList.isEmpty()){
            newId=1;
        }else{
            newId = taskList.stream()
                    .map(Task::getId)
                    .max(Integer::compare)
                    .get();
        }
        task.setId(newId+1);
        task.setCreatedAt(getDateNow().toString());
        return task;
    }

    /**
     * method to search a task for id
     * @param id
     * @return the task
     */
    private Task findById(int id){
        List<Task> taskList = getTaskList();
        return taskList.stream()
                .filter(task -> task.getId()==id)
                .findFirst().orElseThrow(()->new RuntimeException("the task is not available"));
    }

    /**
     * method to get current date
     * @return current date
     */
    private LocalDate getDateNow(){
        return LocalDate.now();
    }
}
