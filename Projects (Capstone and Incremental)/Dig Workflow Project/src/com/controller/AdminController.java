package com.controller;

import com.dao.AdminDao;
import com.dao.impl.AdminDaoImpl;
import com.dto.PaymentDto;

import java.util.List;
import java.util.Scanner;

public class AdminController {
    Scanner sc = new Scanner(System.in);
    AdminDao adminDao = new AdminDaoImpl();

    public void process() {
        while (true) {
            IO.println("----------PLATFORM ADMIN------------");
            IO.println("1. View All Clients");
            IO.println("2. View All Freelancers");
            IO.println("3. View All Jobs");
            IO.println("4. View All Payments & Commissions");
            IO.println("5. View All Reviews");
            IO.println("0. Exit");
            IO.println("------------------------------------");

            int input;
            try {
                input = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                IO.println("Invalid input. Please enter a number.");
                continue;
            }
            if (input == 0) {
                break;
            }
            switch (input) {
                case 1 -> adminDao.getAllClients().forEach(System.out::println);
                case 2 -> adminDao.getAllFreelancers().forEach(System.out::println);
                case 3 -> adminDao.getAllJobs().forEach(System.out::println);
                case 4 -> {
                    List<PaymentDto> payments = adminDao.getAllPayments();
                    payments.forEach(System.out::println);
                    double totalCommission = payments.stream().mapToDouble(PaymentDto::commission).sum();
                    IO.println("Total Platform Commission: " + totalCommission);
                }
                case 5 -> adminDao.getAllReviews().forEach(System.out::println);
                default -> IO.println("Invalid input, try again.");
            }
        }
    }
}
