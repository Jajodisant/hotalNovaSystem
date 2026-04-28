package org.hotelnova.dao;

import org.hotelnova.model.Reservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReservationDAO {
    void save(Reservation reservation);
    void update(Reservation reservation);
    Optional<Reservation> findById(Integer id);
    List<Reservation> findAll();
    List<Reservation> findByRoomNumber(Integer roomNumber);
    boolean hasOverlappingReservation(Integer roomId, LocalDate checkIn, LocalDate checkOut, Integer excludeReservationId);
}
