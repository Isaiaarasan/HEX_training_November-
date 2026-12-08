package com.model;

import java.time.LocalDate;

public class LearnerCourse {
    private Learner learner;
    private Course course;
    private LocalDate dateOfEnroll;
    private double amountPaid;
    private String coupon;
    private int discount;

    public LearnerCourse() {
    }

    public LearnerCourse(Learner learner, LocalDate dateOfEnroll,
                         Course course, double amountPaid,
                         String coupon, int discount) {
        this.learner = learner;
        this.dateOfEnroll = dateOfEnroll;
        this.course = course;
        this.amountPaid = amountPaid;
        this.coupon = coupon;
        this.discount = discount;
    }

    public Learner getLearner() {
        return learner;
    }

    public void setLearner(Learner learner) {
        this.learner = learner;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(double amountPaid) {
        this.amountPaid = amountPaid;
    }

    public LocalDate getDateOfEnroll() {
        return dateOfEnroll;
    }

    public void setDateOfEnroll(LocalDate dateOfEnroll) {
        this.dateOfEnroll = dateOfEnroll;
    }

    public String getCoupon() {
        return coupon;
    }

    public void setCoupon(String coupon) {
        this.coupon = coupon;
    }

    public int getDiscount() {
        return discount;
    }

    public void setDiscount(int discount) {
        this.discount = discount;
    }

    @Override
    public String toString() {
        return "LearnerCourse{" +
                "learner=" + learner +
                ", course=" + course +
                ", dateOfEnroll=" + dateOfEnroll +
                ", amountPaid=" + amountPaid +
                ", coupon='" + coupon + '\'' +
                ", discount=" + discount +
                '}';
    }
}