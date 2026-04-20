package com.library.modules;

import java.time.LocalDate;

public class Reservation {
    private int id;
    private int userId;
    private int bookId;
    private LocalDate reserveDate;

    public Reservation(int userId, int bookId) {
        this.userId = userId;
        this.bookId = bookId;
        this.reserveDate = LocalDate.now(); // Set current date as reserve date
    }

    public Reservation(int id, int userId, int bookId, LocalDate reserveDate) {
        this.id = id;
        this.userId = userId;
        this.bookId = bookId;
        this.reserveDate = reserveDate;
    }

    // Getters and setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public LocalDate getReserveDate() {
        return reserveDate;
    }

    public void setReserveDate(LocalDate reserveDate) {
        this.reserveDate = reserveDate;
    }
}
