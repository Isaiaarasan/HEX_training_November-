package com.controller;

import com.dao.AuthDao;
import com.dao.impl.AuthDaoImpl;
import com.enums.Role;
import com.exception.InvalidCredentialsException;
import com.exception.InvalidInputException;
import com.model.Client;
import com.model.Freelancer;
import com.model.User;
import com.utility.InputUtil;

import java.util.List;
import java.util.Scanner;

public class AuthController {
    AuthDao authDao = new AuthDaoImpl();
    Scanner sc = new Scanner(System.in);
    AdminController adminController = new AdminController();
    ClientController clientController = new ClientController();
    FreelancerController freelancerController = new FreelancerController();

    public void displayMenu() {
        IO.println("----------GIG WORKFLOW LOGIN------------");
        IO.println("1 to Login");
        IO.println("2 to Register as Client");
        IO.println("3 to Register as Freelancer");
        IO.println("0 to Exit");
        IO.println("----------------------------------------");
    }

    public void login() {
        String username = InputUtil.readLine(sc, "Username:");
        String password = InputUtil.readLine(sc, "Password:");
        try {
            Role role = authDao.login(username, password);
            IO.println("Welcome " + username);
            switch (role) {
                case CLIENT:
                    clientController.process(username);
                    break;
                case FREELANCER:
                    freelancerController.process(username);
                    break;
                case ADMIN:
                    adminController.process();
                    break;
            }
        } catch (InvalidCredentialsException e) {
            IO.println(e.getMessage());
        }
    }

    public void registerClient() {
        try {
            Client client = new Client();
            client.setFullName(InputUtil.readLine(sc, "Enter full name:"));
            String username = InputUtil.readLine(sc, "Enter username:");
            String password = InputUtil.readLine(sc, "Enter password:");
            client.setEmail(InputUtil.readLine(sc, "Enter email:"));
            client.setPhone(InputUtil.readLine(sc, "Enter phone:"));
            client.setCompanyName(InputUtil.readLine(sc, "Enter company name:"));
            client.setUser(new User(username, password, Role.CLIENT, true));

            authDao.registerClient(client);
            IO.println("Client registration successful, please login.");
        } catch (InvalidInputException e) {
            IO.println("Registration failed: " + e.getMessage());
        }
    }

    public void registerFreelancer() {
        try {
            Freelancer freelancer = new Freelancer();
            freelancer.setFullName(InputUtil.readLine(sc, "Enter full name:"));
            String username = InputUtil.readLine(sc, "Enter username:");
            String password = InputUtil.readLine(sc, "Enter password:");
            freelancer.setEmail(InputUtil.readLine(sc, "Enter email:"));
            freelancer.setPhone(InputUtil.readLine(sc, "Enter phone:"));
            freelancer.setBio(InputUtil.readLine(sc, "Enter short bio:"));
            freelancer.setHourlyRate(InputUtil.readDouble(sc, "Enter hourly rate:"));
            freelancer.setExperienceYears(InputUtil.readInt(sc, "Enter years of experience:"));
            List<String> skills = InputUtil.readCommaList(sc, "Enter skills (comma separated, e.g. Java, SQL):");
            freelancer.setUser(new User(username, password, Role.FREELANCER, true));

            authDao.registerFreelancer(freelancer, skills);
            IO.println("Freelancer registration successful, please login.");
        } catch (InvalidInputException e) {
            IO.println("Registration failed: " + e.getMessage());
        }
    }
}
