package org.pg33.util;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

import java.util.ArrayList;

public class ThreadShutdown extends Application {

    public ArrayList<Thread> getSoundThread() {
        return threads;
    }

    public static void addThread(Thread thread) {
        threads.add(thread);
    }

    private static ArrayList<Thread> threads;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Three Threads Example");

        primaryStage.setOnCloseRequest(event -> {
            // Stop all threads
            for (Thread t : threads) {
            t.interrupt(); // Graceful shutdown
                }

            // Optional: wait for threads to finish
                for (Thread t : threads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                // Handle interruption
                }
            }

            Platform.exit(); // Close JavaFX application
            System.exit(0);  // Ensure JVM exits
        });

        primaryStage.show();
    }

    private void runTask(String name) {
        while (!Thread.currentThread().isInterrupted()) {
            System.out.println(name + " is running...");
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // Preserve interrupt status
            }
        }
        System.out.println(name + " stopped.");
    }

    private void stopThread(Thread t) {
        if (t != null && t.isAlive()) {
            t.interrupt();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}