package com.utility.mutithread;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ThreadsWithExecutor {
    String[] emails = {"harry@gmail.com", "ron@gmail.com", "hermione@gmail.com",
            "neville@gmail.com", "ginni@gmail.com"};

    void main() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        for(String email : emails){
            executor.submit(()-> {
                try {
                    sendEmail(email);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            });
        }
        executor.shutdown();
    }

    static void sendEmail(String email) throws InterruptedException {
//        if(email.equals("ron@gmail.com"))
//            Thread.sleep(500000);
        Thread.sleep(2000);
        IO.println(Thread.currentThread().getName() + " thread sent email to " + email);

    }
}
