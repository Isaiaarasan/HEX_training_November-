package com.utility.multithread;

public class ThreadsWithoutExecutor {
    String[] emails = {"harry@gmail.com", "ron@gmail.com", "hermione@gmail.com",
            "neville@gmail.com", "ginni@gmail.com"};

    void main() throws InterruptedException {
        for(String email : emails){
            Thread t = new Thread(()-> {
                try {
                    sendEmail(email);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            });
            t.start();
        }
    }

    static void sendEmail(String email) throws InterruptedException {
        if(email.equals("ron@gmail.com"))
            Thread.sleep(500000);
        IO.println(Thread.currentThread().getName() + " thread sent email to " + email);
    }
}