package com.controller;

import com.dao.CustomerPolicyDao;
import com.dao.impl.CustomerPolicyDaoImpl;
import com.dto.CustomerPolicyDto;

import java.util.List;

public class CustomerPolicyController {
    CustomerPolicyDao customerPolicyDao= new CustomerPolicyDaoImpl();
    public void displayCustomerSortedByPremium(){
        List<CustomerPolicyDto> customers=customerPolicyDao.getAllCustomersSortedByPremium();
        if(customers.isEmpty()){
            IO.println("NO customer Policy");
            return;
        }
        IO.println("__All Customers Sorted By Premium __");
        customers.forEach(System.out::println);
    }
    public static void main(String[] args){
        new CustomerPolicyController().displayCustomerSortedByPremium();
    }




}
