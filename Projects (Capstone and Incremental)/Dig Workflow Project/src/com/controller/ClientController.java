package com.controller;

import com.dao.ClientDao;
import com.dao.impl.ClientDaoImpl;
import com.dto.ContractDto;
import com.dto.JobDto;
import com.dto.ProposalMatchDto;
import com.exception.InvalidInputException;

import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class ClientController {
    Scanner sc = new Scanner(System.in);
    ClientDao clientDao = new ClientDaoImpl();

    public void process(String username) {
        while (true) {
            IO.println("--------------Client Dashboard-----------");
            IO.println("1. Post a Job with Required Skills");
            IO.println("2. View My Jobs");
            IO.println("3. View Proposals Ranked by Skill Match");
            IO.println("4. Accept a Proposal (Create Contract)");
            IO.println("5. Complete Contract & Record Payment");
            IO.println("6. View My Contracts");
            IO.println("7. Record Review for Completed Contract");
            IO.println("0. Exit");
            IO.println("-----------------------------------------");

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
                case 1 -> postJob(username);
                case 2 -> viewMyJobs(username);
                case 3 -> viewProposalsRanked(username);
                case 4 -> acceptProposal(username);
                case 5 -> completeContractAndPay(username);
                case 6 -> viewMyContracts(username);
                case 7 -> recordReview(username);
                default -> IO.println("Invalid input, try again.");
            }
        }
    }

    private void postJob(String username) {
        try {
            IO.println("Enter job title:");
            String title = sc.nextLine();
            IO.println("Enter job description:");
            String description = sc.nextLine();
            IO.println("Enter budget:");
            double budget = Double.parseDouble(sc.nextLine().trim());
            IO.println("Enter required skills (comma separated):");
            String skillsInput = sc.nextLine();

            List<String> requiredSkills = Arrays.stream(skillsInput.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .toList();

            clientDao.postJob(username, title, description, budget, requiredSkills);
            IO.println("Job posted successfully!");
        } catch (NumberFormatException e) {
            IO.println("Invalid budget. Please enter a numeric value.");
        } catch (InvalidInputException e) {
            IO.println("Failed to post job: " + e.getMessage());
        }
    }

    private void viewMyJobs(String username) {
        try {
            List<JobDto> jobs = clientDao.getClientJobs(username);
            if (jobs.isEmpty()) {
                IO.println("No jobs posted yet.");
                return;
            }
            jobs.forEach(System.out::println);
        } catch (InvalidInputException e) {
            IO.println("Error: " + e.getMessage());
        }
    }

    private void viewProposalsRanked(String username) {
        try {
            IO.println("Enter Job ID:");
            int jobId = Integer.parseInt(sc.nextLine().trim());
            List<ProposalMatchDto> proposals = clientDao.getProposalsRankedBySkillMatch(username, jobId);
            if (proposals.isEmpty()) {
                IO.println("No proposals found for Job ID: " + jobId);
                return;
            }
            IO.println("--- Proposals Ranked by Skill Match ---");
            proposals.forEach(System.out::println);
        } catch (NumberFormatException e) {
            IO.println("Invalid Job ID.");
        } catch (InvalidInputException e) {
            IO.println("Error: " + e.getMessage());
        }
    }

    private void acceptProposal(String username) {
        try {
            IO.println("Enter Proposal ID to accept:");
            int proposalId = Integer.parseInt(sc.nextLine().trim());
            clientDao.acceptProposal(username, proposalId);
            IO.println("Proposal accepted and contract created!");
        } catch (NumberFormatException e) {
            IO.println("Invalid Proposal ID.");
        } catch (InvalidInputException e) {
            IO.println("Failed to accept proposal: " + e.getMessage());
        }
    }

    private void completeContractAndPay(String username) {
        try {
            IO.println("Enter Contract ID to complete and pay:");
            int contractId = Integer.parseInt(sc.nextLine().trim());
            clientDao.completeContractAndPay(username, contractId);
            IO.println("Contract completed and payment with commission recorded!");
        } catch (NumberFormatException e) {
            IO.println("Invalid Contract ID.");
        } catch (InvalidInputException | IllegalStateException e) {
            IO.println("Failed to complete contract: " + e.getMessage());
        }
    }

    private void viewMyContracts(String username) {
        try {
            List<ContractDto> contracts = clientDao.getClientContracts(username);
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
            clientDao.recordReview(username, contractId, rating, comment);
            IO.println("Review recorded successfully!");
        } catch (NumberFormatException e) {
            IO.println("Invalid numeric input.");
        } catch (InvalidInputException e) {
            IO.println("Failed to record review: " + e.getMessage());
        }
    }
}
