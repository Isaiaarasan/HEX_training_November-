package com.dao;

import com.dao.impl.AdminDaoImpl;
import com.dto.PaymentDto;
import com.dto.UserDto;
import com.exception.InvalidInputException;
import com.repository.AdminRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AdminDaoTest {

    @InjectMocks
    AdminDao adminDao = new AdminDaoImpl();

    @Mock
    AdminRepository adminRepository = new AdminRepository();

    @Test
    public void getAllPaymentsSuccess() {
        List<PaymentDto> expected = List.of(
                new PaymentDto(1, 1, "Java API", 1000.0, 100.0, "PAID")
        );
        when(adminRepository.getAllPayments()).thenReturn(expected);
        Assertions.assertEquals(expected, adminDao.getAllPayments());
        verify(adminRepository, times(1)).getAllPayments();
    }

    @Test
    public void getAllUsersSuccess() {
        List<UserDto> expected = List.of(
                new UserDto(1, "admin", "ADMIN", true),
                new UserDto(2, "alice_client", "CLIENT", true)
        );
        when(adminRepository.getAllUsers()).thenReturn(expected);
        Assertions.assertEquals(expected, adminDao.getAllUsers());
        verify(adminRepository, times(1)).getAllUsers();
    }

    @Test
    public void setUserActiveStatusSuccessAndValidation() {
        adminDao.setUserActiveStatus(2, false);
        verify(adminRepository, times(1)).setUserActiveStatus(2, false);

        adminDao.setUserActiveStatus(2, true);
        verify(adminRepository, times(1)).setUserActiveStatus(2, true);

        Assertions.assertThrows(InvalidInputException.class,
                () -> adminDao.setUserActiveStatus(0, false));
        verifyNoMoreInteractions(adminRepository);
    }
}
