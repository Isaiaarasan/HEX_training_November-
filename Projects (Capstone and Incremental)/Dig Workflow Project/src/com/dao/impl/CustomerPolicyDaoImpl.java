package com.dao.impl;

import com.dao.CustomerPolicyDao;
import com.dto.CustomerPolicyDto;
import com.repository.CustomerPolicyRepository;

import java.util.Comparator;
import java.util.List;

public class CustomerPolicyDaoImpl implements CustomerPolicyDao {
    CustomerPolicyRepository repository=new CustomerPolicyRepository();

    @Override
    public List<CustomerPolicyDto> getAllCustomersSortedByPremium(){
        List<CustomerPolicyDto> customer= repository.getAllCustomersWithPolicy();
        if(customer==null || customer.isEmpty()){
            return List.of();
        }
        return customer.stream()
                .sorted(Comparator.comparingDouble(CustomerPolicyDto::premium))
                .toList();
    }




}
