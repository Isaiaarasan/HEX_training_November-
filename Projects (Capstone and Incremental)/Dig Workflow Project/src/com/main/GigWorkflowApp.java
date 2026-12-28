package com.main;

import com.controller.AuthController;
import com.utility.InputUtil;

import java.util.Scanner;

public class GigWorkflowApp {
    void main() {
        Scanner sc = new Scanner(System.in);
        AuthController authController = new AuthController();
        while (true) {
            authController.displayMenu();
            int input = InputUtil.readInt(sc, "Choose option:");
            if (input == 0) {
                break;
            }
            switch (input) {
                case 1:
                    authController.login();
                    break;
                case 2:
                    authController.registerClient();
                    break;
                case 3:
                    authController.registerFreelancer();
                    break;
                default:
                    IO.println("Invalid option, please try again.");
                    break;
            }
        }
        sc.close();
    }
}
