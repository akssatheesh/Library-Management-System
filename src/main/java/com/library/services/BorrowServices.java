package com.library.services;

import com.library.dao.BorrowDAO;
import com.library.dao.ReservationDAO;
import com.library.modules.Borrow;
import com.library.modules.Reservation;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.time.LocalDate;

public class BorrowServices {
    private final BorrowDAO borrowDAO;
    private final ReservationDAO reservationDAO;

    public BorrowServices(Connection connection) {
        this.borrowDAO = new BorrowDAO(connection);
        this.reservationDAO = new ReservationDAO(connection);
    }

    public boolean borrowBook(Borrow borrow) {
        return borrowDAO.borrowBook(borrow);
    }

    public void returnBook(int borrowId) {
        borrowDAO.returnBook(borrowId);
    }

    public List<Borrow> getBorrowedBooksByUserId(int userId) {
        return borrowDAO.getBorrowedBooksByUserId(userId);
    }

    public boolean issueBookBasedOnReservation(int bookId, int userId) {
        Connection conn = null;
        try {
            conn = borrowDAO.getConnection();  // Now you can call this if you've added the method
            conn.setAutoCommit(false);

            Reservation reservation = reservationDAO.getReservationByUserIdAndBookId(userId, bookId);
            if (reservation != null) {
                boolean issued = borrowDAO.issueBook(conn, bookId, userId);  // Pass the connection
                if (issued) {
                    boolean removed = reservationDAO.deleteReservation(reservation.getId());
                    if (removed) {
                        conn.commit();
                        return true;
                    } else {
                        conn.rollback();
                        System.out.println("Failed to remove reservation after issuing book.");
                    }
                } else {
                    System.out.println("Failed to issue book.");
                }
            } else {
                System.out.println("No reservation found for userId: " + userId + " and bookId: " + bookId);
            }
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                }
            }
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    // Do NOT close the connection here if you are sharing it with DAO
                    // conn.close(); 
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return false;
    }

    // Check if a book can be borrowed
    public boolean canBorrowBook(int bookId) {
        return borrowDAO.isBookAvailable(bookId);
    }

    // Get details of a borrow transaction
    public Borrow getBorrowDetails(int borrowId) {
        return borrowDAO.getBorrowDetails(borrowId);
    }

    // Extend due date for an existing borrow
    public boolean extendDueDate(int borrowId, LocalDate newDueDate) {
        return borrowDAO.extendDueDate(borrowId, newDueDate);
    }
}
