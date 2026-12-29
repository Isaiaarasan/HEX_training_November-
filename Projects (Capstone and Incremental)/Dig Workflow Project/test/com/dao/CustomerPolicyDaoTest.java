package com.dao;

import com.dao.impl.CustomerPolicyDaoImpl;
import com.dto.CustomerPolicyDto;
import com.enums.PolicyType;
import com.repository.CustomerPolicyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CustomerPolicyDaoTest {
    @InjectMocks
    CustomerPolicyDao customerPolicyDao=new CustomerPolicyDaoImpl();

    @Mock
    CustomerPolicyRepository repository=new CustomerPolicyRepository();

    @Test
    public void getAllCustomersSortedByPremiumSucess(){
        CustomerPolicyDto high= new CustomerPolicyDto(1, "kumar","Chennai", PolicyType.Health,20000);
        CustomerPolicyDto low= new CustomerPolicyDto(1, "Surash","Banglore", PolicyType.Car,30000);
        when(repository.getAllCustomersWithPolicy()).thenReturn(List.of(high,low));
        List<CustomerPolicyDto> result=customerPolicyDao.getAllCustomersSortedByPremium();

    }

}
