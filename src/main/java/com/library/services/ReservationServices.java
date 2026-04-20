package com.library.services;

import com.library.dao.ReservationDAO;
import com.library.modules.Reservation;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;

public class ReservationServices {
    private final ReservationDAO reservationDAO;

    public ReservationServices(Connection connection) {
        this.reservationDAO = new ReservationDAO(connection);
    }

    public List<Reservation> getAllReservations() {
        return reservationDAO.getAllReservations();  
    }

    public Reservation getReservationById(int reservationId) {
        return reservationDAO.getReservationById(reservationId);  
    }

    public boolean addReservation(Reservation reservation) {
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation cannot be null");
        }
        return reservationDAO.addReservation(reservation); 
    }

    public boolean cancelReservation(int reservationId) {
        return reservationDAO.deleteReservation(reservationId);  
    }

    public boolean updateReservationDate(int reservationId, LocalDate newDate) {
        Reservation reservation = getReservationById(reservationId);
        if (reservation != null) {
            reservation.setReserveDate(newDate);
            return reservationDAO.updateReservation(reservation);
        }
        return false;
    }

    public boolean isBookAlreadyReserved(int bookId) {
        List<Reservation> reservations = reservationDAO.getAllReservations();
        for (Reservation res : reservations) {
            if (res.getBookId() == bookId) {
                return true;
            }
        }
        return false;
    }


    public void notifyMember(Reservation reservation) {
        // Placeholder for notification system
        System.out.println("Notification sent to user " + reservation.getUserId());
    }
}
