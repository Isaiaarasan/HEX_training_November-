package com.main;

import com.controller.AuthController;

import java.util.Scanner;

public class GigWorkflowApp {
    void main() {
        Scanner sc = new Scanner(System.in);
        AuthController authController = new AuthController();
        while (true) {
            authController.displayMenu();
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
                case 1 -> authController.login();
                case 2 -> authController.registerClient();
                case 3 -> authController.registerFreelancer();
                default -> IO.println("Invalid option, please try again.");
            }
        }
        sc.close();
    }
}
