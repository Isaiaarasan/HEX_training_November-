package com.controller;

import com.dao.AuthDao;
import com.dao.impl.AuthDaoImpl;
import com.enums.Role;
import com.exception.InvalidCredentialsException;
import com.exception.InvalidInputException;
import com.model.Client;
import com.model.Freelancer;
import com.model.User;

import java.util.Arrays;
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
        IO.println("Username:");
        String username = sc.nextLine().trim();
        IO.println("Password:");
        String password = sc.nextLine();
        try {
            Role role = authDao.login(username, password);
            IO.println("Welcome " + username);
            switch (role) {
                case CLIENT -> clientController.process(username);
                case FREELANCER -> freelancerController.process(username);
                case ADMIN -> adminController.process();
            }
        } catch (InvalidCredentialsException e) {
            IO.println(e.getMessage());
        }
    }

    public void registerClient() {
        try {
            IO.println("Enter full name:");
            String fullName = sc.nextLine();
            IO.println("Enter username:");
            String username = sc.nextLine();
            IO.println("Enter password:");
            String password = sc.nextLine();
            IO.println("Enter email:");
            String email = sc.nextLine();
            IO.println("Enter phone:");
            String phone = sc.nextLine();
            IO.println("Enter company name:");
            String companyName = sc.nextLine();

            User user = new User(username, password, Role.CLIENT, true);
            Client client = new Client();
            client.setFullName(fullName);
            client.setEmail(email);
            client.setPhone(phone);
            client.setCompanyName(companyName);
            client.setUser(user);

            authDao.registerClient(client);
            IO.println("Client registration successful, please login.");
        } catch (InvalidInputException e) {
            IO.println("Registration failed: " + e.getMessage());
        }
    }

    public void registerFreelancer() {
        try {
            IO.println("Enter full name:");
            String fullName = sc.nextLine();
            IO.println("Enter username:");
            String username = sc.nextLine();
            IO.println("Enter password:");
            String password = sc.nextLine();
            IO.println("Enter email:");
            String email = sc.nextLine();
            IO.println("Enter phone:");
            String phone = sc.nextLine();
            IO.println("Enter short bio:");
            String bio = sc.nextLine();
            IO.println("Enter hourly rate:");
            double hourlyRate = Double.parseDouble(sc.nextLine().trim());
            IO.println("Enter years of experience:");
            int experienceYears = Integer.parseInt(sc.nextLine().trim());
            IO.println("Enter skills (comma separated, e.g. Java, SQL, Spring):");
            String skillsInput = sc.nextLine();

            List<String> skills = Arrays.stream(skillsInput.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .toList();

            User user = new User(username, password, Role.FREELANCER, true);
            Freelancer freelancer = new Freelancer();
            freelancer.setFullName(fullName);
            freelancer.setEmail(email);
            freelancer.setPhone(phone);
            freelancer.setBio(bio);
            freelancer.setHourlyRate(hourlyRate);
            freelancer.setExperienceYears(experienceYears);
            freelancer.setUser(user);

            authDao.registerFreelancer(freelancer, skills);
            IO.println("Freelancer registration successful, please login.");
        } catch (NumberFormatException e) {
            IO.println("Invalid numeric value for hourly rate or experience years.");
        } catch (InvalidInputException e) {
            IO.println("Registration failed: " + e.getMessage());
        }
    }
}
