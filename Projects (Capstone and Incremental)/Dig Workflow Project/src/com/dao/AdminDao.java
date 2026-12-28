package com.dao;

import com.dto.*;

import java.util.List;

public interface AdminDao {
    List<ClientDto> getAllClients();

    List<FreelancerDto> getAllFreelancers();

    List<JobDto> getAllJobs();

    List<PaymentDto> getAllPayments();

    List<ReviewDto> getAllReviews();

    List<UserDto> getAllUsers();

    void setUserActiveStatus(int userId, boolean isActive);
}
