package com.vniroshan.model;

public class User {
    private Integer id;
    private String name;
    private String email;
    private String password;
    private Integer age;
    private String gender;
    private Double height;
    private Double weight;
    private Integer goalWorkouts;
    private Integer goalCalories;
    private Integer goalDuration;
    private String createdAt;

    public User() {}

    public User(Integer id, String name, String email, String password) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
    }

    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public Double getHeight() { return height; }
    public void setHeight(Double height) { this.height = height; }

    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }

    public Integer getGoalWorkouts() { return goalWorkouts; }
    public void setGoalWorkouts(Integer goalWorkouts) { this.goalWorkouts = goalWorkouts; }

    public Integer getGoalCalories() { return goalCalories; }
    public void setGoalCalories(Integer goalCalories) { this.goalCalories = goalCalories; }

    public Integer getGoalDuration() { return goalDuration; }
    public void setGoalDuration(Integer goalDuration) { this.goalDuration = goalDuration; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
