package com.controller;

import com.dao.ClientDao;
import com.dao.impl.ClientDaoImpl;
import com.dto.ProposalMatchDto;
import com.exception.InvalidInputException;
import com.utility.InputUtil;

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

            int input = InputUtil.readInt(sc, "Choose option:");
            if (input == 0) {
                break;
            }
            switch (input) {
                case 1:
                    postJob(username);
                    break;
                case 2:
                    printList(clientDao.getClientJobs(username), "No jobs posted yet.");
                    break;
                case 3:
                    viewProposalsRanked(username);
                    break;
                case 4:
                    acceptProposal(username);
                    break;
                case 5:
                    completeContractAndPay(username);
                    break;
                case 6:
                    printList(clientDao.getClientContracts(username), "No contracts found.");
                    break;
                case 7:
                    recordReview(username);
                    break;
                default:
                    IO.println("Invalid input, try again.");
                    break;
            }
        }
    }

    private void postJob(String username) {
        try {
            String title = InputUtil.readLine(sc, "Enter job title:");
            String description = InputUtil.readLine(sc, "Enter job description:");
            double budget = InputUtil.readDouble(sc, "Enter budget:");
            List<String> skills = InputUtil.readCommaList(sc, "Enter required skills (comma separated):");
            clientDao.postJob(username, title, description, budget, skills);
            IO.println("Job posted successfully!");
        } catch (InvalidInputException e) {
            IO.println("Failed to post job: " + e.getMessage());
        }
    }

    private void viewProposalsRanked(String username) {
        try {
            int jobId = InputUtil.readInt(sc, "Enter Job ID:");
            List<ProposalMatchDto> proposals = clientDao.getProposalsRankedBySkillMatch(username, jobId);
            printList(proposals, "No proposals found for Job ID: " + jobId);
        } catch (InvalidInputException e) {
            IO.println("Error: " + e.getMessage());
        }
    }

    private void acceptProposal(String username) {
        try {
            int proposalId = InputUtil.readInt(sc, "Enter Proposal ID to accept:");
            clientDao.acceptProposal(username, proposalId);
            IO.println("Proposal accepted and contract created!");
        } catch (InvalidInputException e) {
            IO.println("Failed to accept proposal: " + e.getMessage());
        }
    }

    private void completeContractAndPay(String username) {
        try {
            int contractId = InputUtil.readInt(sc, "Enter Contract ID to complete and pay:");
            clientDao.completeContractAndPay(username, contractId);
            IO.println("Contract completed and payment with commission recorded!");
        } catch (InvalidInputException | IllegalStateException e) {
            IO.println("Failed to complete contract: " + e.getMessage());
        }
    }

    private void recordReview(String username) {
        try {
            int contractId = InputUtil.readInt(sc, "Enter Completed Contract ID:");
            int rating = InputUtil.readInt(sc, "Enter rating (1 to 5):");
            String comment = InputUtil.readLine(sc, "Enter review comment:");
            clientDao.recordReview(username, contractId, rating, comment);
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
