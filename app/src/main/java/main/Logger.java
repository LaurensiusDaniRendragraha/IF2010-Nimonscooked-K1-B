package main;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Logger {
    private static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("HH:mm:ss");

    public static void log(String message) {
        String time = LocalTime.now().format(dtf);
        String threadName = Thread.currentThread().getName();
        System.out.printf("[%s] [%s]: %s%n", time, threadName, message);
    }
}