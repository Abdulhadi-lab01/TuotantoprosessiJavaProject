package app;

import database.DatabaseInitializer;

public class Main {
    public static void main(String[] args) {
        DatabaseInitializer.initialize();
        System.out.println("Application started.");
    }
}
