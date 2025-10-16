package com.example.task_tracker.service;

import com.example.task_tracker.domain.Task;
import com.example.task_tracker.domain.TaskStatus;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class TaskServiceImp implements TaskService {

   // private final ObjectMapper objectMapper = new ObjectMapper();
    private final String PATH = "src/main/resources/task.json";


    /**
     * method to save task in file json
     * @param taskList
     * @return
     */
    private boolean writeFile(List<Task> taskList){
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            objectMapper.writeValue(new File(PATH),taskList);
            return true;
        }catch (IOException e){
            System.out.println(e.getMessage());
            return false;
        }
    }

    /**
     * method to get list the task and save inside a array
     * @return an array with tasks
     */
    private List<Task> getlist(){
        ObjectMapper objectMapper = new ObjectMapper();
        File jsonFile = new File(PATH);
        try{
            if(!jsonFile.exists() || jsonFile.length() ==0){
                return Collections.emptyList();
            }
            return objectMapper.readValue(jsonFile,
                    new TypeReference<List<Task>>() {});
        }catch (IOException e){
            System.out.println("Error reading file " + e.getMessage());
        }
        return Collections.emptyList();
    }

    /**
     * method to search lhe position the task in a List for id the task
     * @param idTask
     * @return
     */
    private int findThePositionTaskInArray(int idTask){
        List<Task> taskList = getlist();

        Task taskFind = taskList.stream()
                .filter(task -> task.getId() == idTask)
                .findFirst()
                .orElse(null);

        if (taskFind == null) {
            return -1;
        }

        return taskList.indexOf(taskFind);
    }

   private Task addData(Task task){
        task.setId(createdIdTask());
        task.setCreatedAt(getDateNow().toString());
        task.setStatus(TaskStatus.TODO.getDescriptionStatus());
        return task;
   }


   private int createdIdTask(){
        List<Task> taskList= getlist();
       int newId;
       if(taskList.isEmpty()){
           return 1;
       }else{
           newId = taskList.stream()
                   .map(Task::getId)
                   .max(Integer::compare)
                   .get();
           return newId+1;
       }
   }

    /**
     * method to get current date
     * @return current date
     */
    private LocalDateTime getDateNow(){
        return LocalDateTime.now();
    }


    /**
     * method to get the task list
     * @return
     */
    @Override
    public List<Task> getTaskList() {
        return getlist();
    }

    /**
     * method to search a task for the status
     * @param status the task
     * @return the task list with the status
     */
    @Override
    public List<Task> getTaskListByStatus(String status) {
        List<Task> taskList = getlist();
        return taskList.stream()
                .filter(task -> task.getStatus().equals(status))
                .collect(Collectors.toList());
    }

    /**
     * method to save a new task
     * @param task
     * @return a booelan
     */
    @Override
    public boolean saveTask(Task task) {
        List<Task> taskList = getlist();
        taskList.add(addData(task));
        return writeFile(taskList);
    }

    @Override
    public boolean updateTask(Integer id, Task task) {
        List<Task> taskList = getlist();
        int taskPosition = findThePositionTaskInArray(id);

        if (taskPosition == -1) {
            System.err.println("Error: Task with ID '" + id + "' not found. Update failed.");
            return false;
        }

        Task taskModify = taskList.get(taskPosition);
        if(task.getDescription()!=null){
            taskModify.setDescription(task.getDescription());
        }
        if(task.getStatus()!=null){
            taskModify.setStatus(task.getStatus());
        }

        taskModify.setUpdateAt(getDateNow().toString());
        taskList.set(taskPosition, taskModify);
        return writeFile(taskList);
    }

    @Override
    public void deleteTask(int id) {
        List<Task> taskList = getlist();
        int taskPosition = findThePositionTaskInArray(id);
        if (taskPosition == -1) {
            System.err.println("Error: Task with ID '" + id + "' not found. Update failed.");
        }else{
            taskList.remove(taskPosition);
            writeFile(taskList);
        }

    }


}
