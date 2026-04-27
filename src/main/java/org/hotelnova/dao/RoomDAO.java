package org.hotelnova.dao;

import org.hotelnova.model.Room;

import java.util.List;
import java.util.Optional;

public interface RoomDAO extends GenericDAO<Room, Integer>{
    Optional<Room> findByNumberRoom(Integer numberRoom);
    List<Room> findByFilter(String type, String status);
}
