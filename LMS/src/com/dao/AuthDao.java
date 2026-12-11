package com.dao;

import com.enums.Role;
import com.exception.InvalidCredentialsException;
import com.model.Learner;

public interface AuthDao {
    Role login(String username, String password) throws InvalidCredentialsException;
    void signUp(Learner learner);
}
// if the method does not give you what u desire, just throw the exception

/*
 * Checked Exception
 * -- force try-catch instantly
 * -- make handling optional *************** RuntimeException
 * */