package com.dao;

import com.dao.impl.AuthDaoImpl;
import com.enums.Role;
import com.exception.InvalidCredentialsException;
import com.exception.InvalidInputException;
import com.model.Client;
import com.model.Freelancer;
import com.model.User;
import com.repository.AuthRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthDaoTest {

    @InjectMocks
    AuthDao authDao = new AuthDaoImpl();

    @Mock
    AuthRepository authRepository = new AuthRepository();

    @Test
    public void loginSuccess() {
        when(authRepository.login("client1", "pass123")).thenReturn(Role.CLIENT);
        Assertions.assertEquals(Role.CLIENT, authDao.login(" client1 ", "pass123"));
        verify(authRepository, times(1)).login("client1", "pass123");
    }

    @Test
    public void loginBlankCredentials() {
        Assertions.assertThrows(InvalidCredentialsException.class, () -> authDao.login(" ", "pass"));
        Assertions.assertThrows(InvalidCredentialsException.class, () -> authDao.login("user", ""));
        verifyNoInteractions(authRepository);
    }

    @Test
    public void registerClientSuccess() {
        Client client = new Client();
        client.setFullName("Alice Corp");
        client.setEmail("alice@corp.com");
        client.setUser(new User("alice", "secret", Role.CLIENT, true));

        authDao.registerClient(client);
        verify(authRepository, times(1)).registerClient(client);
    }

    @Test
    public void registerFreelancerInvalidRate() {
        Freelancer freelancer = new Freelancer();
        freelancer.setFullName("Bob Dev");
        freelancer.setEmail("bob@dev.com");
        freelancer.setHourlyRate(-10);
        freelancer.setUser(new User("bob", "secret", Role.FREELANCER, true));

        Assertions.assertThrows(InvalidInputException.class,
                () -> authDao.registerFreelancer(freelancer, List.of("Java")));
        verifyNoInteractions(authRepository);
    }
}
