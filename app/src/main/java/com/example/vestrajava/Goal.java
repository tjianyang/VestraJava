package com.example.vestrajava;

public class Goal {
    int id;
    String name;
    double targetAmount;
    double savedAmount;

    public Goal(int id, String name, double targetAmount, double savedAmount) {
        this.id = id;
        this.name = name;
        this.targetAmount = targetAmount;
        this.savedAmount = savedAmount;
    }
}