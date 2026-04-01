/**
 * UseCase1HotelBookingApp
 *
 * This class represents the entry point of the Hotel Booking Management System.
 * It demonstrates how a Java application starts execution and displays
 * a welcome message to the user.
 *
 * @author Vibhas
 * @version 1.0
 */
public class UseCase1 {

    /**
     * Main method - Entry point of the application.
     * JVM starts execution from here.
     *
     * @param args Command line arguments
     */
    public static void main(String[] args) {

        // Application Name and Version
        String appName = "Book My Stay App";
        String version = "v1.0";

        // Welcome Message
        System.out.println("=================================");
        System.out.println("   Welcome to " + appName);
        System.out.println("   Version: " + version);
        System.out.println("=================================");
        System.out.println("Your trusted hotel booking system!");

        // End message
        System.out.println("\nApplication started successfully and terminated.");
    }
}