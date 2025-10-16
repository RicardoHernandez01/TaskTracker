package com.example.task_tracker.component;

import com.example.task_tracker.domain.Task;
import com.example.task_tracker.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

@Component
public class TaskComponent implements CommandLineRunner {

    private static final String BANNER = """
            !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!
            !  _______         _          _    _           !
            ! |__   __|       | |        | |  | |          !
            !    | | __ _ _ __| | _____  | |  | | ___ _ __ !
            !    | |/ _` | '__| |/ / __| | |  | |/ _ \\ '__|!
            !    | | (_| | |  |   <\\__ \\ | |__| |  __/ |   !
            !    |_|\\__,_|_|  |_|\\_\\___/  \\____/ \\___|_|   !
            !                                               !
            !  _______        _               _            !
            ! |__   __|      | |             | |           !
            !    | |_   _ ___| | ___  ___  __| | ___ _ __  !
            !    | | | | / __| |/ _ \\/ __|/ _` |/ _ \\ '__| !
            !    | | |_| \\__ \\ |  __/\\__ \\ (_| |  __/ |    !
            !    |_|\\__,_|___/_|\\___||___/\\__,_|\\___|_|    !
            !                                               !
            !----------- TASK TRACKER CLI V1.0 ------------!
            !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!
            """;

    private static final String PROMPT = "task-tracker> ";
    private static final String EXIT_MESSAGE = "Exiting Task Manager. Goodbye!";

    // Command constants
    private static final String COMMAND_LIST = "list";
    private static final String COMMAND_ADD = "add";
    private static final String COMMAND_UPDATE = "update";
    private static final String COMMAND_REMOVE = "remove";
    private static final String COMMAND_MARK_TODO = "mark-todo";
    private static final String COMMAND_MARK_IN_PROGRESS = "mark-in-progress";
    private static final String COMMAND_MARK_DONE = "mark-done";
    private static final String COMMAND_EXIT = "exit";

    // Character constants
    private static final char QUOTE = '"';
    private static final char SPACE = ' ';

    private final TaskService taskService;
    private final Scanner scanner;

    @Autowired
    public TaskComponent(TaskService taskService) {
        this.taskService = taskService;
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void run(String... args) {
        printBanner();
        System.out.println("Welcome to Task Manager\n");
        startCli();
    }

    private void printBanner() {
        System.out.println(BANNER);
    }

    /**
     * Main method that displays the menu and processes commands
     */
    private void startCli() {
        boolean running = true;

        while (running) {
            System.out.print(PROMPT);
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                continue;
            }

            String command = extractCommand(input);

            switch (command) {
                case COMMAND_LIST -> listTasks(extractArgument(input));
                case COMMAND_ADD -> addTask(extractArgument(input));
                case COMMAND_UPDATE -> updateTaskWithValidation(extractId(input), extractArgument(input));
                case COMMAND_REMOVE -> removeTaskWithValidation(extractId(input));
                case COMMAND_MARK_TODO -> markStatusWithValidation(extractId(input), "todo");
                case COMMAND_MARK_IN_PROGRESS -> markStatusWithValidation(extractId(input), "in-progress");
                case COMMAND_MARK_DONE -> markStatusWithValidation(extractId(input), "done");
                case COMMAND_EXIT -> running = false;
                default -> System.err.printf("ERROR: Command '%s' not recognized.%n", command);
            }
        }

        exitApplication();
    }

    /**
     * Displays the task list, optionally filtered by status
     */
    private void listTasks(String status) {
        List<Task> tasks;

        if (status != null && !status.trim().isEmpty()) {
            String normalizedStatus = status.trim().toLowerCase();
            if (isValidStatus(normalizedStatus)) {
                tasks = taskService.getTaskListByStatus(normalizedStatus);
            } else {
                System.err.printf("ERROR: Invalid status '%s'. Use: todo, in-progress, or done.%n", status);
                return;
            }
        } else {
            tasks = taskService.getTaskList();
        }

        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
            return;
        }

        System.out.printf("Found %d task(s):%n%n", tasks.size());
        tasks.forEach(this::printTask);
    }

    private boolean isValidStatus(String status) {
        return "todo".equals(status) || "in-progress".equals(status) || "done".equals(status);
    }

    private void printTask(Task task) {
        System.out.printf("""
            ID: %d
            Description: %s
            Status: %s
            Created: %s
            Updated: %s
            ----------------------------
            %n""",
                task.getId(),
                task.getDescription(),
                task.getStatus(),
                task.getCreatedAt(),
                task.getUpdateAt());
    }

    private void addTask(String description) {
        if (isBlank(description)) {
            System.err.println("ERROR: Task description cannot be empty.");
            return;
        }

        try {
            Task task = new Task();
            task.setDescription(description.trim());
            taskService.saveTask(task);
            System.out.println("Task added successfully.");
        } catch (Exception e) {
            System.err.printf("ERROR: Could not add task: %s%n", e.getMessage());
        }
    }

    private void updateTaskWithValidation(String idString, String description) {
        if (!isValidId(idString)) {
            System.err.println("ERROR: ID must be a positive number.");
            return;
        }

        if (isBlank(description)) {
            System.err.println("ERROR: Task description cannot be empty.");
            return;
        }

        updateTask(idString, description);
    }

    private void updateTask(String idString, String description) {
        try {
            int taskId = Integer.parseInt(idString);
            Task task = new Task();
            task.setDescription(description.trim());
            taskService.updateTask(taskId, task);
            System.out.printf("Task %d updated successfully.%n", taskId);
        } catch (NumberFormatException e) {
            System.err.println("ERROR: Invalid task ID format.");
        } catch (Exception e) {
            System.err.printf("ERROR: Could not update task: %s%n", e.getMessage());
        }
    }

    private void removeTaskWithValidation(String idString) {
        if (!isValidId(idString)) {
            System.err.println("ERROR: ID must be a positive number.");
            return;
        }

        removeTask(idString);
    }

    private void removeTask(String idString) {
        try {
            int taskId = Integer.parseInt(idString);
            taskService.deleteTask(taskId);
            System.out.printf("Task %d removed successfully.%n", taskId);
        } catch (NumberFormatException e) {
            System.err.println("ERROR: Invalid task ID format.");
        } catch (Exception e) {
            System.err.printf("ERROR: Could not remove task: %s%n", e.getMessage());
        }
    }

    private void markStatusWithValidation(String idString, String status) {
        if (!isValidId(idString)) {
            System.err.println("ERROR: ID must be a positive number.");
            return;
        }

        markStatus(idString, status);
    }

    private void markStatus(String idString, String status) {
        try {
            int taskId = Integer.parseInt(idString);
            Task task = new Task();
            task.setStatus(status);
            taskService.updateTask(taskId, task);
            System.out.printf("Task %d status updated to '%s'.%n", taskId, status);
        } catch (NumberFormatException e) {
            System.err.println("ERROR: Invalid task ID format.");
        } catch (Exception e) {
            System.err.printf("ERROR: Could not update task status: %s%n", e.getMessage());
        }
    }

    /**
     * Extracts the command from user input
     */
    private String extractCommand(String input) {
        int firstSpace = input.indexOf(SPACE);
        if (firstSpace == -1) {
            return input.toLowerCase(); // Comando sin argumentos
        }

        return input.substring(0, firstSpace).toLowerCase();
    }

    /**
     * Extracts argument from quoted text or space-separated text
     */
    private String extractArgument(String input) {
        // Check for quoted argument first
        int firstQuote = input.indexOf(QUOTE);
        if (firstQuote != -1) {
            int lastQuote = input.lastIndexOf(QUOTE);
            if (lastQuote > firstQuote) {
                return input.substring(firstQuote + 1, lastQuote).trim();
            }
        }

        // Fall back to space-separated argument
        String[] parts = input.split("\\s+", 2);
        return (parts.length > 1) ? parts[1].trim() : null;
    }

    /**
     * Extracts ID from command (first argument after command)
     */
    private String extractId(String input) {
        String command = extractCommand(input);
        String argumentPart = input.substring(command.length()).trim();

        // Take the first word as ID
        String[] argumentParts = argumentPart.split("\\s+");
        return (argumentParts.length > 0 && !argumentParts[0].isEmpty()) ? argumentParts[0] : "";
    }

    /**
     * Validates if the ID string is a positive integer
     */
    private boolean isValidId(String id) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }

        try {
            int number = Integer.parseInt(id.trim());
            return number > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Checks if a string is null, empty, or only whitespace
     */
    private boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * Cleanly exits the application
     */
    private void exitApplication() {
        System.out.println(EXIT_MESSAGE);
        scanner.close();
        System.exit(0);
    }
}