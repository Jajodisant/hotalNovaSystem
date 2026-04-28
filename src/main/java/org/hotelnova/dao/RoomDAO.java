package org.hotelnova.dao;

import org.hotelnova.model.Room;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RoomDAO extends GenericDAO<Room, Integer>{
    Optional<Room> findByNumberRoom(Integer numberRoom);
    List<Room> findByFilter(String type, String status);
    List<Room> findAvailableRooms(String type, Integer minimumCapacity, LocalDate checkIn, LocalDate checkOut, Integer excludeReservationId);
    void updateStatus(Integer roomNumber, String status);
    void deleteByNumberRoom(Integer roomNumber);
}
