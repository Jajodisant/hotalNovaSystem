package org.hotelnova.model;

public abstract class Person {

    protected Integer idPerson;
    protected String name;
    protected String lastName;
    protected String email;
    protected String phoneNumber;
    protected String address;


    // public void updateContactInfo(String email, String phoneNumber, String address){
    // this.email = email;
    // this.phoneNumber = phoneNumber;
    // this.address = address;
    // }

    public Person() {}
    public Person(Integer idPerson, String name, String lastName, String email, String phoneNumber, String address) {
        this.idPerson = idPerson;
        this.name = name;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.address = address;
    }

    public Integer getIdPerson() {return idPerson;}
    public void setIdPerson(Integer idPerson) {this.idPerson = idPerson;}

    public String getName() {return name;}
    public void setName(String name) {this.name = name;}

    public String getLastName() {return lastName;}
    public void setLastName(String lastName) {this.lastName = lastName;}

    public String getEmail() {return email;}
    public void setEmail(String email) {this.email = email;}

    public String getPhoneNumber() {return phoneNumber;}
    public void setPhoneNumber(String phoneNumber) {this.phoneNumber = phoneNumber;}

    public String getAddress() {return address;}
    public void setAddress(String address) {this.address = address;}
}
