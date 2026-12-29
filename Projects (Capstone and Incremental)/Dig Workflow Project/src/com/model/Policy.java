package com.model;

public class Policy {
    private int id;
    private Policy type;
    private double premium;


public Policy(){
}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public double getPremium() {
        return premium;
    }

    public void setPremium(double premium) {
        this.premium = premium;
    }

    public Policy getType() {
        return type;
    }

    public void setType(Policy type) {
        this.type = type;
    }

    @Override
    public String toString(){
    return "Policy{id =}"+ id + "type ="+ type +"Premium= "+ premium+ "}";
    }

}