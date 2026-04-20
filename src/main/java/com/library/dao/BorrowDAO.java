package com.library.dao;

import com.library.modules.Borrow;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BorrowDAO {
    private final Connection connection;

    public BorrowDAO(Connection connection) {
        this.connection = connection;
    }

    public Connection getConnection() {
        return connection;
    }

    public boolean borrowBook(Borrow borrow) {
        String sql = "INSERT INTO borrows (userId, book_id, borrow_date, return_date) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, borrow.getUserId());
            pstmt.setInt(2, borrow.getBookId());
            pstmt.setDate(3, Date.valueOf(borrow.getBorrowDate()));
            pstmt.setDate(4, borrow.getReturnDate() != null ? Date.valueOf(borrow.getReturnDate()) : null);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void returnBook(int borrowId) {
        String query = "UPDATE borrows SET return_date = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setDate(1, Date.valueOf(LocalDate.now()));
            stmt.setInt(2, borrowId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Borrow> getBorrowedBooksByUserId(int userId) {
        List<Borrow> borrows = new ArrayList<>();
        String query = "SELECT * FROM borrows WHERE userId = ? AND return_date IS NULL";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                borrows.add(new Borrow(
                        rs.getInt("id"),
                        rs.getInt("userId"),
                        rs.getInt("book_id"),
                        rs.getDate("borrow_date").toLocalDate(),
                        rs.getDate("return_date") != null ? rs.getDate("return_date").toLocalDate() : null
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return borrows;
    }

    public boolean issueBook(Connection conn, int bookId, int userId) {
        String insertQuery = "INSERT INTO borrows (userId, book_id, borrow_date, return_date) VALUES (?, ?, ?, ?)";
        String updateBookStatus = "UPDATE books SET status = 'borrowed' WHERE id = ?";
        LocalDate borrowDate = LocalDate.now();
        LocalDate dueDate = borrowDate.plusWeeks(2);

        try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery);
             PreparedStatement updateStmt = conn.prepareStatement(updateBookStatus)) {
            insertStmt.setInt(1, userId);
            insertStmt.setInt(2, bookId);
            insertStmt.setDate(3, Date.valueOf(borrowDate));
            insertStmt.setDate(4, Date.valueOf(dueDate));

            insertStmt.executeUpdate();
            updateStmt.setInt(1, bookId);
            updateStmt.executeUpdate();

            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Check if a book is available for borrowing
    public boolean isBookAvailable(int bookId) {
        String query = "SELECT status FROM books WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, bookId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return "available".equalsIgnoreCase(rs.getString("status"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Get details of a specific borrow transaction
    public Borrow getBorrowDetails(int borrowId) {
        String query = "SELECT * FROM borrows WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, borrowId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Borrow(
                        rs.getInt("id"),
                        rs.getInt("userId"),
                        rs.getInt("book_id"),
                        rs.getDate("borrow_date").toLocalDate(),
                        rs.getDate("return_date") != null ? rs.getDate("return_date").toLocalDate() : null
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Extend due date for an existing borrow
    public boolean extendDueDate(int borrowId, LocalDate newDueDate) {
        String query = "UPDATE borrows SET return_date = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setDate(1, Date.valueOf(newDueDate));
            stmt.setInt(2, borrowId);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
