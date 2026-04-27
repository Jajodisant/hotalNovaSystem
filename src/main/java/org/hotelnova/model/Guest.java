package org.hotelnova.model;

public class Guest extends Person{
    public Guest() {}
    public Guest(Integer idPerson, String name, String lastName, String email, String phoneNumber, String address) {
        super(idPerson, name, lastName, email, phoneNumber, address);
    }
}
