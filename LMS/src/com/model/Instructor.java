package com.model;

public class Instructor {
    private long id;
    private String name;
    private double salary;
    private User user;
    private Contact contact;
    private Address address;

    public Instructor() {
    }

    public Instructor(long id, String name, double salary,
                      User user, Contact contact, Address address) {
        this.id = id;
        this.name = name;
        this.salary = salary;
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

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public Contact getContact() {
        return contact;
    }

    public void setContact(Contact contact) {
        this.contact = contact;
    }

    @Override
    public String toString() {
        return "Instructor{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", salary=" + salary +
                ", user=" + user +
                ", contact=" + contact +
                ", address=" + address +
                '}';
    }
}