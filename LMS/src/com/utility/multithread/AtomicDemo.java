package com.utility.multithread;

import java.util.concurrent.atomic.AtomicInteger;

public class AtomicDemo { // this is an alternative to Synchronized...
    AtomicInteger count = new AtomicInteger(0);

    void main() throws InterruptedException {
        // Runnable interface allows u to define the task for ur threads
        Runnable task = () -> {
            for(int i=0;i<100000;i++){
                count.incrementAndGet();
            }
        };
        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);

        t1.start();
        t2.start();

        t1.join(); // stop main until t1 is done
        t2.join(); // stop main until t2 is done

        IO.println("Count = " + count); // main thread will display this
        IO.println("Excepted Count = 200000");
    }
}