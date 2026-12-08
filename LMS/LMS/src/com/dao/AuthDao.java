package com.dao;

import com.enums.Role;
import com.exception.InvalidCredentialsException;

public interface AuthDao {

    Role login(String username, String password) throws InvalidCredentialsException;
}

// if the method does not give you what u desire, just throw the exception

/*
 * Checked Exception
 * -- force try-catch instantly
 * -- make handling optional *************** RuntimeException
 */