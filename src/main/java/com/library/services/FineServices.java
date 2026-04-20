package com.library.services;

import com.library.dao.FineDAO;
import com.library.modules.Fine;

import java.sql.Connection;
import java.util.List;

public class FineServices {
    private final FineDAO fineDAO;

    public FineServices(Connection connection) {
        this.fineDAO = new FineDAO(connection);
    }

    public List<Fine> getAllFines() {
        return fineDAO.getAllFines();  // No need to catch SQLException here, handled in DAO
    }

    public Fine getFineById(int fineId) {
        return fineDAO.getFineById(fineId);  // SQLException handled in DAO
    }

    public boolean payFine(int fineId) {
        return fineDAO.payFine(fineId);  // SQLException handled in DAO
    }

    public List<Fine> getFinesByUserId(int userId) {
        return fineDAO.getFinesByUserId(userId);  // SQLException handled in DAO
    }

    public void viewFineNotifications(int userId) {
        List<Fine> fines = getFinesByUserId(userId);
        if (fines.isEmpty()) {
            System.out.println("No fines to display.");
        } else {
            System.out.println("Fines for User ID " + userId + ":");
            for (Fine fine : fines) {
                System.out.println("Fine ID: " + fine.getFineId() + ", Amount: " + fine.getAmount());
            }
        }
    }
}
