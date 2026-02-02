package main;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Task {
    static ScheduledExecutorService ses = Executors.newScheduledThreadPool(5);

    public static void delay(float delay,Runnable task) {
        ses.schedule(task,(long) (delay*1000), TimeUnit.MILLISECONDS);
    }
}
