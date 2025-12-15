package com.example.vestrajava;

public class CashFlow {
    public int id;
    public double amount;
    public String type;   // "IN" or "OUT"
    public String source; // e.g. "Salary", "Rent"

    public CashFlow(int id, double amount, String type, String source) {
        this.id = id;
        this.amount = amount;
        this.type = type;
        this.source = source;
    }
}