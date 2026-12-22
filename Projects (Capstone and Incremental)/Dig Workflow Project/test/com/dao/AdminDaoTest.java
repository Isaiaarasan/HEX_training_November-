package com.dao;

import com.dao.impl.AdminDaoImpl;
import com.dto.PaymentDto;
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
}
