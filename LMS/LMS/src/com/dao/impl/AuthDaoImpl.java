package com.dao.impl;

import com.dao.AuthDao;
import com.enums.Role;
import com.exception.InvalidCredentialsException;
import com.repository.AuthRepository;

public class AuthDaoImpl implements AuthDao {

    AuthRepository authRepository = new AuthRepository();

    @Override
    public Role login(String username, String password) throws InvalidCredentialsException {

        Role role = authRepository.login(username, password);

        return role;
    }
}