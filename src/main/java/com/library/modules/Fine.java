package com.library.modules;

public class Fine {
    private int fineId;
    private int userId;
    private double amount;
    private String status;

    public Fine(int fineId, int userId, double amount, String status) {
        this.fineId = fineId;
        this.userId = userId;
        this.amount = amount;
        this.status = status;
    }

    // Getters and setters
    public int getFineId() {
        return fineId;
    }

    public void setFineId(int fineId) {
        this.fineId = fineId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
