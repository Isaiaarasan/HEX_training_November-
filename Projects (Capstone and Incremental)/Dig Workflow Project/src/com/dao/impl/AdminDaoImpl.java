package com.dao.impl;

import com.dao.AdminDao;
import com.dto.*;
import com.exception.InvalidInputException;
import com.repository.AdminRepository;

import java.util.List;

public class AdminDaoImpl implements AdminDao {
    AdminRepository adminRepository = new AdminRepository();

    @Override
    public List<ClientDto> getAllClients() {
        return adminRepository.getAllClients();
    }

    @Override
    public List<FreelancerDto> getAllFreelancers() {
        return adminRepository.getAllFreelancers();
    }

    @Override
    public List<JobDto> getAllJobs() {
        return adminRepository.getAllJobs();
    }

    @Override
    public List<PaymentDto> getAllPayments() {
        return adminRepository.getAllPayments();
    }

    @Override
    public List<ReviewDto> getAllReviews() {
        return adminRepository.getAllReviews();
    }

    @Override
    public List<UserDto> getAllUsers() {
        return adminRepository.getAllUsers();
    }

    @Override
    public void setUserActiveStatus(int userId, boolean isActive) {
        if (userId <= 0) {
            throw new InvalidInputException("User ID must be positive");
        }
        adminRepository.setUserActiveStatus(userId, isActive);
    }
}
