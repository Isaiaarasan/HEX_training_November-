package com.main;

import com.controller.AuthController;
import com.dao.AuthDao;
import com.dao.impl.AuthDaoImpl;
import com.enums.Role;
import com.exception.InvalidCredentialsException;

import java.util.Scanner;

public class LMSApp {
    void main() {
        Scanner sc = new Scanner(System.in);
        AuthController authController = new AuthController();
        while (true) {
            authController.displayMenu();
            int input = sc.nextInt();
            if (input == 0)
                break;
            switch (input) {
                case 1 -> {
                    authController.login();
                }
                case 2 -> {
                    authController.signUp();
                    IO.println("SignUp success , please login");
                }
                default -> {
                }
            }
        }
        sc.close();
    }
}
