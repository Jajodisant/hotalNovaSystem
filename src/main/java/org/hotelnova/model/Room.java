package org.hotelnova.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Room {

    private Integer roomId;
    private Integer numberRoom;
    private String typeRoom;
    private BigDecimal pricePerNight;
    private String status;
    private boolean isActive;
    private LocalDateTime createdAT;
    private Integer capacity;

    public Room(Integer roomId, Integer numberRoom, String typeRoom, BigDecimal pricePerNight, String status, boolean isActive, LocalDateTime createdAT, Integer capacity) {
        this.roomId = roomId;
        this.numberRoom = numberRoom;
        this.typeRoom = typeRoom;
        this.pricePerNight = pricePerNight;
        this.status = status;
        this.isActive = isActive;
        this.createdAT = createdAT;
        this.capacity = capacity;
    }

    public Integer getRoomId() {return roomId;}
    public void setRoomId(Integer roomId) {this.roomId = roomId;}

    public Integer getNumberRoom() {return numberRoom;}
    public void setNumberRoom(Integer numberRoom) {this.numberRoom = numberRoom;}

    public String getTypeRoom() {return typeRoom;}
    public void setTypeRoom(String typeRoom) {this.typeRoom = typeRoom;}

    public BigDecimal getPricePerNight() {return pricePerNight;}
    public void setPricePerNight(BigDecimal pricePerNight) {this.pricePerNight = pricePerNight;}

    public String getStatus() {return status;}
    public void setStatus(String status) {this.status = status;}

    public boolean isActive() {return isActive;}
    public void setActive(boolean active) {isActive = active;}

    public LocalDateTime getCreatedAT() {return createdAT;}
    public void setCreatedAT(LocalDateTime createdAT) {this.createdAT = createdAT;}

    public Integer getCapacity() {return capacity;}
    public void setCapacity(Integer capacity) {this.capacity = capacity;}
}
