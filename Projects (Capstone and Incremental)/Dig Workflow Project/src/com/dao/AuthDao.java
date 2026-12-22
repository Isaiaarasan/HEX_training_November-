package com.dao;

import com.enums.Role;
import com.exception.InvalidCredentialsException;
import com.model.Client;
import com.model.Freelancer;

import java.util.List;

public interface AuthDao {
    Role login(String username, String password) throws InvalidCredentialsException;

    void registerClient(Client client);

    void registerFreelancer(Freelancer freelancer, List<String> skills);
}
