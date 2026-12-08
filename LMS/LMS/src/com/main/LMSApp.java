package com.main;

import com.dao.AuthDao;
import com.dao.impl.AuthDaoImpl;
import com.enums.Role;
import com.exception.InvalidCredentialsException;

import java.util.Scanner;

public class LMSApp {

    void main() {

        Scanner sc = new Scanner(System.in);

        AuthDao authDao = new AuthDaoImpl();

        while (true) {

            IO.println("LOGIN");
            IO.println("1 to Login");
            IO.println("2 to SignUp");
            IO.println("0 to Exit");

            int input = sc.nextInt();

            if (input == 0)
                break;

            switch (input) {

                case 1 -> {
                    IO.println("Username:");
                    String username = sc.next();

                    IO.println("Password:");
                    String password = sc.next();

                    try {
                        Role role = authDao.login(username, password);

                        IO.println("Welcome " + username);
                        IO.println("Menu of " + role + " will be displayed");
                    }
                    catch (InvalidCredentialsException e) {
                        IO.println(e.getMessage());
                    }
                }

                case 2 -> {
                }

                default -> {
                }
            }
        }

        IO.println("");

        sc.close();
    }
}