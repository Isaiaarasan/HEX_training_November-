package com.controller;

import com.dao.FreelancerDao;
import com.dao.impl.FreelancerDaoImpl;
import com.exception.InvalidInputException;
import com.utility.InputUtil;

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

            int input = InputUtil.readInt(sc, "Choose option:");
            if (input == 0) {
                break;
            }
            switch (input) {
                case 1:
                    addSkill(username);
                    break;
                case 2:
                    printList(freelancerDao.getOpenJobs(), "No open jobs available.");
                    break;
                case 3:
                    submitProposal(username);
                    break;
                case 4:
                    printList(freelancerDao.getMyContracts(username), "No contracts found.");
                    break;
                case 5:
                    recordReview(username);
                    break;
                case 6:
                    printList(freelancerDao.getMyReviews(username), "No reviews found.");
                    break;
                default:
                    IO.println("Invalid input, try again.");
                    break;
            }
        }
    }

    private void addSkill(String username) {
        try {
            String skillName = InputUtil.readLine(sc, "Enter skill name:");
            freelancerDao.addSkill(username, skillName);
            IO.println("Skill added successfully!");
        } catch (InvalidInputException e) {
            IO.println("Failed to add skill: " + e.getMessage());
        }
    }

    private void submitProposal(String username) {
        try {
            int jobId = InputUtil.readInt(sc, "Enter Job ID:");
            double amount = InputUtil.readDouble(sc, "Enter proposed amount:");
            String coverLetter = InputUtil.readLine(sc, "Enter cover letter:");
            freelancerDao.submitProposal(username, jobId, amount, coverLetter);
            IO.println("Proposal submitted successfully!");
        } catch (InvalidInputException e) {
            IO.println("Failed to submit proposal: " + e.getMessage());
        }
    }

    private void recordReview(String username) {
        try {
            int contractId = InputUtil.readInt(sc, "Enter Completed Contract ID:");
            int rating = InputUtil.readInt(sc, "Enter rating (1 to 5):");
            String comment = InputUtil.readLine(sc, "Enter review comment:");
            freelancerDao.recordReview(username, contractId, rating, comment);
            IO.println("Review recorded successfully!");
        } catch (InvalidInputException e) {
            IO.println("Failed to record review: " + e.getMessage());
        }
    }

    private void printList(List<?> items, String emptyMessage) {
        if (items.isEmpty()) {
            IO.println(emptyMessage);
            return;
        }
        items.forEach(System.out::println);
    }
}
