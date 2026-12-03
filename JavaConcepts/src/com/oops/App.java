package com.oops;

import com.oops.entity.Customer;

import static com.oops.entity.Customer.getDiscount;
import static com.oops.entity.Customer.setDiscount;

public class App {
    static void main(){
        Customer customer1 = new Customer();
        Customer customer2 = new Customer();
        IO.println(customer1.getId()); //0
        IO.println(customer2.getId()); //0

        // set the ids
         customer1.setId(1);
         customer2.setId(2);
        IO.println(customer1.getId()); //1
        IO.println(customer2.getId()); //2

        Customer customer3 = customer1;
        IO.println(customer3.getId()); //1
        customer3.setId(3);

        IO.println(customer1.getId()); //3

        Customer customer4 = null;
        // IO.println(customer4.getId()); -- NPE

        IO.println(getDiscount()); // 0.0
        setDiscount(2);
        IO.println(getDiscount()); //2.0

    }
}
