package com.example.task_tracker.domain;

public enum TaskStatus {
    TODO("todo"),
    IN_PROGRESS("in-progress"),
    DONE("done");

    private final  String descriptionStatus;

    TaskStatus(String descriptionStatus){
        this.descriptionStatus = descriptionStatus;
    }

    public String getDescriptionStatus(){
        return descriptionStatus;
    }
}
