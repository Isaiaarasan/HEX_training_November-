package com.controller;

import com.dao.FreelancerDao;
import com.dao.impl.FreelancerDaoImpl;
import com.dto.ContractDto;
import com.dto.JobDto;
import com.dto.ReviewDto;
import com.exception.InvalidInputException;

import java.util.List;
import java.util.Scanner;

public class FreelancerController {
    Scanner sc = new Scanner(System.in);
    FreelancerDao freelancerDao = new FreelancerDaoImpl();

    public void process(String username) {
        while (true) {
            IO.println("--------------Freelancer Dashboard-----------");
            IO.println("1. Add Skill to Profile");
            IO.println("2. View Open Jobs");
            IO.println("3. Submit Proposal");
            IO.println("4. View My Contracts");
            IO.println("5. Record Review for Completed Contract");
            IO.println("6. View My Reviews");
            IO.println("0. Exit");
            IO.println("---------------------------------------------");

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
                case 1 -> addSkill(username);
                case 2 -> viewOpenJobs();
                case 3 -> submitProposal(username);
                case 4 -> viewMyContracts(username);
                case 5 -> recordReview(username);
                case 6 -> viewMyReviews(username);
                default -> IO.println("Invalid input, try again.");
            }
        }
    }

    private void addSkill(String username) {
        try {
            IO.println("Enter skill name:");
            String skillName = sc.nextLine();
            freelancerDao.addSkill(username, skillName);
            IO.println("Skill added successfully!");
        } catch (InvalidInputException e) {
            IO.println("Failed to add skill: " + e.getMessage());
        }
    }

    private void viewOpenJobs() {
        try {
            List<JobDto> jobs = freelancerDao.getOpenJobs();
            if (jobs.isEmpty()) {
                IO.println("No open jobs available.");
                return;
            }
            jobs.forEach(System.out::println);
        } catch (InvalidInputException e) {
            IO.println("Error: " + e.getMessage());
        }
    }

    private void submitProposal(String username) {
        try {
            IO.println("Enter Job ID:");
            int jobId = Integer.parseInt(sc.nextLine().trim());
            IO.println("Enter proposed amount:");
            double amount = Double.parseDouble(sc.nextLine().trim());
            IO.println("Enter cover letter:");
            String coverLetter = sc.nextLine();

            freelancerDao.submitProposal(username, jobId, amount, coverLetter);
            IO.println("Proposal submitted successfully!");
        } catch (NumberFormatException e) {
            IO.println("Invalid numeric input for Job ID or amount.");
        } catch (InvalidInputException e) {
            IO.println("Failed to submit proposal: " + e.getMessage());
        }
    }

    private void viewMyContracts(String username) {
        try {
            List<ContractDto> contracts = freelancerDao.getMyContracts(username);
            if (contracts.isEmpty()) {
                IO.println("No contracts found.");
                return;
            }
            contracts.forEach(System.out::println);
        } catch (InvalidInputException e) {
            IO.println("Error: " + e.getMessage());
        }
    }

    private void recordReview(String username) {
        try {
            IO.println("Enter Completed Contract ID:");
            int contractId = Integer.parseInt(sc.nextLine().trim());
            IO.println("Enter rating (1 to 5):");
            int rating = Integer.parseInt(sc.nextLine().trim());
            IO.println("Enter review comment:");
            String comment = sc.nextLine();
            freelancerDao.recordReview(username, contractId, rating, comment);
            IO.println("Review recorded successfully!");
        } catch (NumberFormatException e) {
            IO.println("Invalid numeric input.");
        } catch (InvalidInputException e) {
            IO.println("Failed to record review: " + e.getMessage());
        }
    }

    private void viewMyReviews(String username) {
        try {
            List<ReviewDto> reviews = freelancerDao.getMyReviews(username);
            if (reviews.isEmpty()) {
                IO.println("No reviews found.");
                return;
            }
            reviews.forEach(System.out::println);
        } catch (InvalidInputException e) {
            IO.println("Error: " + e.getMessage());
        }
    }
}
