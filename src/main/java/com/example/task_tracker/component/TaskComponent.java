package com.example.task_tracker.component;

import com.example.task_tracker.domain.Task;
import com.example.task_tracker.service.TaskService;
import jdk.dynalink.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

@Component
public class TaskComponent implements CommandLineRunner {

    @Autowired
    TaskService taskService;

    private final int QUOTES = 34;
    private final int HYPHEN = 45;
    private final int SPACE = 32;
    Scanner scanner = new Scanner(System.in);

    @Override
    public void run(String... args) throws Exception {
        printBanner();
        System.out.println("welcome to Task Manager");
        System.out.println(" ");

        startCli();
    }

    public void printBanner() {
        System.out.println("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
        System.out.println("!  _______         _          _    _           !");
        System.out.println("! |__   __|       | |        | |  | |          !");
        System.out.println("!    | | __ _ _ __| | _____  | |  | | ___ _ __ !");
        System.out.println("!    | |/ _` | '__| |/ / __| | |  | |/ _ \\ '__|!");
        System.out.println("!    | | (_| | |  |   <\\__ \\ | |__| |  __/ |   !");
        System.out.println("!    |_|\\__,_|_|  |_|\\_\\___/  \\____/ \\___|_|   !");
        System.out.println("!                                               !");
        System.out.println("!  _______        _               _            !");
        System.out.println("! |__   __|      | |             | |           !");
        System.out.println("!    | |_   _ ___| | ___  ___  __| | ___ _ __  !");
        System.out.println("!    | | | | / __| |/ _ \\/ __|/ _` |/ _ \\ '__| !");
        System.out.println("!    | | |_| \\__ \\ |  __/\\__ \\ (_| |  __/ |    !");
        System.out.println("!    |_|\\__,_|___/_|\\___||___/\\__,_|\\___|_|    !");
        System.out.println("!                                               !");
        System.out.println("!----------- TASK TRACKER CLI V1.0 ------------!");
        System.out.println("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
    }

    /**
     * main method that displays the menu
     */
    public void startCli() {
        boolean running = true;

        while (running) {
            System.out.print("task-tracker>");
            String instruction = scanner.nextLine();

            String command = getCommand(instruction);

            switch (command) {
                case "list" -> listTask(getArgument(instruction));
                case "add" -> addTask(getArgument(instruction));
                case "update" -> updateTask(getArgumentId(instruction), getArgument(instruction));
                case "remove" -> removeTask(getArgumentId(instruction));
                case "mark" -> markStatus(getArgumentId(instruction), getArgumentStatus(instruction));
                case "exit" -> running = false; // El bucle termina y el programa sale
                default -> {
                    System.err.println(" ERROR: Command '" + command + "' not recognized.");
                }
            };
        }
        System.out.println("Exiting Task Manager. Goodbye!");
        System.exit(0);
    }

    /**
     * method to display the task list
     */
    public void listTask(String status){
        List<Task> taskList;
        if(status !=null){
            taskList = taskService.getTaskListByStatus(status);
        } else {
            taskList = taskService.getTaskList();
        }

        for(Task task: taskList){
            System.out.println(
                    "'id' : '" + task.getId() + "'" + "\n" +
                            "'description' : '" + task.getDescription() + "'" + "\n" +
                            "'status' : '" + task.getStatus() + "'" + "\n" +
                            "'createdAt' : '" + task.getCreatedAt() + "'" + "\n" +
                            "'updateAt' : '" + task.getUpdateAt() + "'" + "\n");
        }

    }

    public void  addTask(String argumento){
        Task task = new Task();
        task.setDescription(argumento);
        taskService.saveTask(task);

    }

    public void updateTask(String idString, String argument){
        Task task = new Task();
        task.setDescription(argument);
        int idTask = Integer.parseInt(idString);
        taskService.updateTask(idTask, task);

    }

    public void removeTask(String id){
        int idTask = Integer.parseInt(id);
        taskService.deleteTask(idTask);
    }

    public void markStatus(String idString, String statusTask){
        Task task = new Task();
        task.setStatus(statusTask);
        int idTask = Integer.parseInt(idString);
        taskService.updateTask(idTask, task);

    }

    private String getCommand(String textInput){
        if(textInput.length() > 3){
            String command = textInput.substring(0,4);
            if(command.equals("list")){
                return command;
            }
            if(command.equals("mark")){
                return command;
            }
            int indexCommand = textInput.indexOf(SPACE);
            if(indexCommand != -1){
                return textInput.substring(0,indexCommand);
            }
        }
        return textInput;
    }

    private String getArgumentId(String textInput){
        int indexArgumentId = textInput.indexOf(SPACE);
        int indexLastArgumentId = textInput.indexOf(QUOTES);
        String verifyNumber;
        if(indexLastArgumentId == -1){
            //verificar est alinea de codigo para comprovar que es numero
           // verifyNumber = textInput.substring(indexArgumentId+1);
            return textInput.substring(indexArgumentId+1);
        }
        return textInput.substring(indexArgumentId+1, indexLastArgumentId-1);
    }

    private String getArgument(String textInput){
        int indexInstruction = textInput.indexOf(QUOTES);
        if(indexInstruction != -1){
            int indexLastInstruction = textInput.lastIndexOf(QUOTES);
            return textInput.substring(indexInstruction+1, indexLastInstruction);
        }
        int indexSpace = textInput.indexOf(SPACE);

        if(indexSpace != -1) {
            return textInput.substring(indexSpace+1);
        } else {
            return null;
        }
    }

    private String getArgumentStatus(String textInput){
        int indexInstruction = textInput.indexOf(HYPHEN);
        int indexLastInstruction = textInput.lastIndexOf(SPACE);
        return textInput.substring(indexInstruction+1,indexLastInstruction);
    }


}


