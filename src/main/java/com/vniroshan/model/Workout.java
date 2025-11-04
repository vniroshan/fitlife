package com.vniroshan.model;

public class Workout {
    private Integer id;
    private Integer userId;
    private String type;
    private Integer duration;
    private Integer calories;
    private String date;
    private String notes;

    public Workout() {
    }

    public Workout(Integer id, Integer userId, String type, Integer duration, Integer calories, String date,
            String notes) {
        this.id = id;
        this.userId = userId;
        this.type = type;
        this.duration = duration;
        this.calories = calories;
        this.date = date;
        this.notes = notes;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public Integer getCalories() {
        return calories;
    }

    public void setCalories(Integer calories) {
        this.calories = calories;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}