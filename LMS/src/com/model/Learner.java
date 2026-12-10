package com.model;

public class Learner{
    private long id;
    private String name;

    private User user; // Reference of User instead of foreign key user_id
    private Contact contact;
    private Address address;

    public Learner() {
    }

    public Learner(long id, String name, User user, Contact contact, Address address) {
        this.id = id;
        this.name = name;
        this.user = user;
        this.contact = contact;
        this.address = address;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Contact getContact() {
        return contact;
    }

    public void setContact(Contact contact) {
        this.contact = contact;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    @Override
    public String toString() {
        return "Learner{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", user=" + user +
                ", contact=" + contact +
                ", address=" + address +
                '}';
    }
}