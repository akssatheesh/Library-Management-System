package com.library.dao;

import com.library.modules.Fine;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FineDAO {
    private final Connection connection;

    public FineDAO(Connection connection) {
        this.connection = connection;
    }

    public List<Fine> getFinesByUserId(int userId) {
        List<Fine> fines = new ArrayList<>();
        String sql = "SELECT id, userId, amount, status FROM fines WHERE userId = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                fines.add(new Fine(
                        rs.getInt("id"),   // fineId
                        rs.getInt("userId"),
                        rs.getDouble("amount"),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return fines;
    }

    public List<Fine> getAllFines() {
        List<Fine> fines = new ArrayList<>();
        String sql = "SELECT id, userId, amount, status FROM fines";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                fines.add(new Fine(
                        rs.getInt("id"),   // fineId
                        rs.getInt("userId"),
                        rs.getDouble("amount"),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return fines;
    }

    
    
    public Fine getFineById(int fineId) {
        Fine fine = null; // Initialize fine as null
        String sql = "SELECT id, userId, amount, status FROM fines WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, fineId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                fine = new Fine(
                        rs.getInt("id"),   // fineId
                        rs.getInt("userId"),
                        rs.getDouble("amount"),
                        rs.getString("status")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return fine;
    }

    public boolean payFine(int fineId) {
        String sql = "UPDATE fines SET status = 'Paid' WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, fineId);
            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
