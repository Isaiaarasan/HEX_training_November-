package com.oops.entity;
// Encalsulation- U have encapsulated your instance variables and provided with getters
// and setters.
public class Customer {
    private long id; // instance variable
    private String name;
    private int age;
    private static double discount;

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public void setId(long id) { //local variable
        this.id = id; //instance = local
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public static double getDiscount() {
        return discount;
    }

    public static void setDiscount(double discount) {
        Customer.discount = discount;
    }
}

// Each customer in a bank is an object
// Each customer who has a policy is an object
// Each Customer that buys the product is an object
