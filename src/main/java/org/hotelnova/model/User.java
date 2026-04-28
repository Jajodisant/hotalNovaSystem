package org.hotelnova.model;

public class User extends Person{

    protected String userName;
    protected  String passHash;
    protected  String accounType;

    public User(){}
    public User(Integer idPerson, String name, String lastName, String email, String phoneNumber, String address, String userName, String passHash, String accounType) {
        super(idPerson, name, lastName, email, phoneNumber, address);
        this.userName = userName;
        this.passHash = passHash;
        this.accounType = accounType;
    }

    public String getUserName() {return userName;}
    public void setUserName(String userName) {this.userName = userName;}

    public String getPassHash() {return passHash;}
    public void setPassHash(String passHash) {this.passHash = passHash;}

    public String getAccounType() {return accounType;}
    public void setAccounType(String accounType) {this.accounType = accounType;}

    public String getAccountType() {return accounType;}
    public void setAccountType(String accountType) {this.accounType = accountType;}
}
