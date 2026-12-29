package com.dao;

import com.dto.CustomerPolicyDto;

import java.util.List;

public interface CustomerPolicyDao {
    List<CustomerPolicyDto> getAllCustomersSortedByPremium();
}
