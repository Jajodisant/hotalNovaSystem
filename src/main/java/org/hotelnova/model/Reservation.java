package org.hotelnova.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Reservation {

    private Integer reservationId;
    private Guest guest;
    private Room room;
    private LocalDateTime checkInDate;
    private LocalDateTime checkOutDate;
    private BigDecimal totalAmount;
    private LocalDateTime creatAT;

    public Reservation() {}
    public Reservation(Integer reservationID, Guest guest, Room room, LocalDateTime checkInDate, LocalDateTime checkOutDate, BigDecimal totalAmount, LocalDateTime creatAT) {
        this.reservationId = reservationID;
        this.guest = guest;
        this.room = room;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.totalAmount = totalAmount;
        this.creatAT = creatAT;
    }

    public Integer getReservationID() {return reservationId;}
    public void setReservationID(Integer reservationID) {this.reservationId = reservationID;}

    public Integer getReservationId() {return reservationId;}
    public void setReservationId(Integer reservationId) {this.reservationId = reservationId;}

    public Guest getUser() {return guest;}
    public void setUser(Guest guest) {this.guest = guest;}

    public Guest getGuest() {return guest;}
    public void setGuest(Guest guest) {this.guest = guest;}

    public Room getRoom() {return room;}
    public void setRoom(Room room) {this.room = room;}

    public LocalDateTime getCheckInDate() {return checkInDate;}
    public void setCheckInDate(LocalDateTime checkInDate) {this.checkInDate = checkInDate;}

    public LocalDateTime getCheckOutDate() {return checkOutDate;}
    public void setCheckOutDate(LocalDateTime checkOutDate) {this.checkOutDate = checkOutDate;}

    public BigDecimal getTotalAmount() {return totalAmount;}
    public void setTotalAmount(BigDecimal totalAmount) {this.totalAmount = totalAmount;}

    public LocalDateTime getCreatAt() {return creatAT;}
    public void setCreatAt(LocalDateTime creatAt) {this.creatAT = creatAt;}

    public LocalDateTime getCreatedAt() {return creatAT;}
    public void setCreatedAt(LocalDateTime createdAt) {this.creatAT = createdAt;}
}
