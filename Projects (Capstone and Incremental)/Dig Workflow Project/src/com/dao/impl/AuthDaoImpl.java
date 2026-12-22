package com.dao.impl;

import com.dao.AuthDao;
import com.enums.Role;
import com.exception.InvalidCredentialsException;
import com.exception.InvalidInputException;
import com.model.Client;
import com.model.Freelancer;
import com.model.User;
import com.repository.AuthRepository;

import java.util.List;

public class AuthDaoImpl implements AuthDao {
    AuthRepository authRepository = new AuthRepository();

    @Override
    public Role login(String username, String password) throws InvalidCredentialsException {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new InvalidCredentialsException("Username and password cannot be blank");
        }
        return authRepository.login(username.trim(), password);
    }

    @Override
    public void registerClient(Client client) {
        if (client == null || client.getFullName() == null || client.getFullName().isBlank()) {
            throw new InvalidInputException("Client full name cannot be blank");
        }
        if (client.getEmail() == null || client.getEmail().isBlank()) {
            throw new InvalidInputException("Client email cannot be blank");
        }
        validateUser(client.getUser());
        authRepository.registerClient(client);
    }

    @Override
    public void registerFreelancer(Freelancer freelancer, List<String> skills) {
        if (freelancer == null || freelancer.getFullName() == null || freelancer.getFullName().isBlank()) {
            throw new InvalidInputException("Freelancer full name cannot be blank");
        }
        if (freelancer.getEmail() == null || freelancer.getEmail().isBlank()) {
            throw new InvalidInputException("Freelancer email cannot be blank");
        }
        if (freelancer.getHourlyRate() < 0) {
            throw new InvalidInputException("Hourly rate cannot be negative");
        }
        if (freelancer.getExperienceYears() < 0) {
            throw new InvalidInputException("Experience years cannot be negative");
        }
        validateUser(freelancer.getUser());
        authRepository.registerFreelancer(freelancer, skills);
    }

    private void validateUser(User user) {
        if (user == null || user.getUsername() == null || user.getUsername().isBlank()
                || user.getPassword() == null || user.getPassword().isBlank()) {
            throw new InvalidInputException("Username and password cannot be blank");
        }
    }
}
