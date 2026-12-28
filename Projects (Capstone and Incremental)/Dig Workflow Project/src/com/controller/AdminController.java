package com.controller;

import com.dao.AdminDao;
import com.dao.impl.AdminDaoImpl;
import com.dto.PaymentDto;
import com.exception.InvalidInputException;
import com.utility.InputUtil;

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
            IO.println("6. View All Users");
            IO.println("7. Activate / Deactivate User");
            IO.println("0. Exit");
            IO.println("------------------------------------");

            int input = InputUtil.readInt(sc, "Choose option:");
            if (input == 0) {
                break;
            }
            switch (input) {
                case 1:
                    adminDao.getAllClients().forEach(System.out::println);
                    break;
                case 2:
                    adminDao.getAllFreelancers().forEach(System.out::println);
                    break;
                case 3:
                    adminDao.getAllJobs().forEach(System.out::println);
                    break;
                case 4:
                    showPayments();
                    break;
                case 5:
                    adminDao.getAllReviews().forEach(System.out::println);
                    break;
                case 6:
                    adminDao.getAllUsers().forEach(System.out::println);
                    break;
                case 7:
                    toggleUserStatus();
                    break;
                default:
                    IO.println("Invalid input, try again.");
                    break;
            }
        }
    }

    private void showPayments() {
        List<PaymentDto> payments = adminDao.getAllPayments();
        payments.forEach(System.out::println);
        double totalCommission = payments.stream().mapToDouble(PaymentDto::commission).sum();
        IO.println("Total Platform Commission: " + totalCommission);
    }

    private void toggleUserStatus() {
        try {
            adminDao.getAllUsers().forEach(System.out::println);
            int userId = InputUtil.readInt(sc, "Enter User ID:");
            int action = InputUtil.readInt(sc, "Enter 1 to Activate or 0 to Deactivate:");
            if (action != 0 && action != 1) {
                IO.println("Invalid choice. Enter 1 or 0.");
                return;
            }
            boolean isActive = (action == 1);
            adminDao.setUserActiveStatus(userId, isActive);
            IO.println("User " + userId + " is now " + (isActive ? "ACTIVE" : "INACTIVE") + ".");
        } catch (InvalidInputException e) {
            IO.println("Failed to update user status: " + e.getMessage());
        }
    }
}
