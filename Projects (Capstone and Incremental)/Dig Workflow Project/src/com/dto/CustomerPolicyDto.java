package com.dto;

import com.enums.PolicyType;

public record CustomerPolicyDto(
        int customerId,
        String customerName,
        String city,
        PolicyType policyType,
        double premium){

}
