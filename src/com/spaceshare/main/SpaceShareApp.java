package com.spaceshare.main;

import com.spaceshare.dao.BookingDAO;
import com.spaceshare.dao.ResourceDAO;
import com.spaceshare.dao.UserDAO;
import com.spaceshare.exception.InvalidBookingException;
import com.spaceshare.exception.ResourceUnavailableException;
import com.spaceshare.exception.UserNotFoundException;
import com.spaceshare.model.Booking;
import com.spaceshare.model.Resource;
import com.spaceshare.model.User;
import com.spaceshare.service.BookingExpiryThread;
import com.spaceshare.service.BookingService;
import com.spaceshare.service.ReportService;
import com.spaceshare.service.ReceiptFileService;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class SpaceShareApp {
    private final Scanner scanner;
    private final UserDAO userDAO;
    private final ResourceDAO resourceDAO;
    private final BookingDAO bookingDAO;
    private final BookingService bookingService;
    private final ReceiptFileService receiptFileService;
    private final ReportService reportService;

    // Creates the menu and its application services.
    public SpaceShareApp(Scanner scanner) {
        this.scanner = scanner;
        userDAO = new UserDAO();
        resourceDAO = new ResourceDAO();
        bookingDAO = new BookingDAO();
        bookingService = new BookingService(userDAO, resourceDAO, bookingDAO);
        receiptFileService = new ReceiptFileService();
        reportService = new ReportService(bookingDAO);
    }

    // Starts the menu and always stops the expiry thread and closes the scanner.
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        BookingExpiryThread expiryThread = new BookingExpiryThread();
        expiryThread.start();
        try {
            new SpaceShareApp(scanner).runMenu();
        } catch (NoSuchElementException exception) {
            System.out.println("Console input ended. Exiting SpaceShare.");
        } finally {
            expiryThread.stopRunning();
            scanner.close();
            System.out.println("SpaceShare has closed.");
        }
    }

    // Repeats the menu until the user chooses to exit.
    private void runMenu() {
        boolean keepRunning = true;
        while (keepRunning) {
            printMenu();
            int choice = readInt("Choose an option: ");
            switch (choice) {
                case 1:
                    registerUser();
                    break;
                case 2:
                    listUsers();
                    break;
                case 3:
                    listResources();
                    break;
                case 4:
                    createBooking();
                    break;
                case 5:
                    showBookings();
                    break;
                case 6:
                    cancelBooking();
                    break;
                case 7:
                    reportService.generateReport();
                    break;
                case 8:
                    keepRunning = false;
                    break;
                default:
                    System.out.println("Please choose a number from 1 to 8.");
                    break;
            }
        }
    }

    // Prints the available menu choices.
    private void printMenu() {
        System.out.println("\n=== SpaceShare ===");
        System.out.println("1. Register a user");
        System.out.println("2. List users");
        System.out.println("3. List available resources");
        System.out.println("4. Book a resource");
        System.out.println("5. View a user's bookings");
        System.out.println("6. Cancel a booking");
        System.out.println("7. Write all bookings to report.txt");
        System.out.println("8. Exit");
    }

    // Reads a whole number and asks again when the input is not numeric.
    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = readLine();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    // Reads one line of user input and trims extra spaces.
    private String readLine() {
        if (!scanner.hasNextLine()) {
            throw new NoSuchElementException("No more console input.");
        }
        return scanner.nextLine().trim();
    }

    // Registers a user and prints the database-generated ID.
    private void registerUser() {
        String name = readRequiredText("Name: ");
        String email = readRequiredText("Email: ");
        String membership = readMembership();
        User user = new User(0, name, email, membership);
        try {
            int userId = userDAO.create(user);
            System.out.println("User registered with ID " + userId + ".");
        } catch (SQLException exception) {
            System.out.println("Could not register the user: " + exception.getMessage());
        }
    }

    // Repeats the prompt until the user enters non-empty text.
    private String readRequiredText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = readLine();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("This value cannot be empty.");
        }
    }

    // Lets the user select one of the membership values in the schema.
    private String readMembership() {
        while (true) {
            System.out.print("Membership (BASIC or PREMIUM): ");
            String membership = readLine().toUpperCase(Locale.ROOT);
            if ("BASIC".equals(membership) || "PREMIUM".equals(membership)) {
                return membership;
            }
            System.out.println("Enter BASIC or PREMIUM.");
        }
    }

    // Loads users from MySQL and prints them.
    private void listUsers() {
        try {
            ArrayList<User> users = userDAO.findAll();
            if (users.isEmpty()) {
                System.out.println("No users are registered.");
                return;
            }
            for (User user : users) {
                System.out.println(user);
            }
        } catch (SQLException exception) {
            System.out.println("Could not load users: " + exception.getMessage());
        }
    }

    // Loads available resources and prints their details and hourly rates.
    private void listResources() {
        try {
            HashMap<Integer, Resource> resourcesById = resourceDAO.findAvailableById();
            ArrayList<Resource> resources = new ArrayList<>(resourcesById.values());
            resources.sort(Comparator.comparingInt(Resource::getResourceId));
            if (resources.isEmpty()) {
                System.out.println("No available resources were found.");
                return;
            }
            for (Resource resource : resources) {
                System.out.println(resource);
            }
        } catch (SQLException exception) {
            System.out.println("Could not load resources: " + exception.getMessage());
        }
    }

    // Reads booking details, handles checked errors, and saves a receipt.
    private void createBooking() {
        int userId = readInt("User ID: ");
        int resourceId = readInt("Resource ID: ");
        LocalDate date = readDate();
        int startHour = readInt("Start hour (0-23): ");
        int duration = readInt("Duration in hours: ");
        try {
            Booking booking = bookingService.bookResource(
                    userId, resourceId, date, startHour, duration);
            Path receipt = receiptFileService.saveReceipt(booking);
            System.out.println("Booking confirmed. Total cost: $" + booking.getTotalCost());
            System.out.println("Receipt saved to " + receipt + ".");
        } catch (InvalidBookingException | ResourceUnavailableException
                | UserNotFoundException exception) {
            System.out.println("Booking could not be completed: " + exception.getMessage());
        } catch (SQLException exception) {
            System.out.println("Database error while booking: " + exception.getMessage());
        } catch (IOException exception) {
            System.out.println("Booking saved, but its receipt could not be written: "
                    + exception.getMessage());
        } finally {
            System.out.println("Booking attempt finished.");
        }
    }

    // Cancels the booking selected by its database ID.
    private void cancelBooking() {
        int bookingId = readInt("Booking ID: ");
        try {
            if (bookingService.cancelBooking(bookingId)) {
                System.out.println("Booking cancelled.");
            } else {
                System.out.println("No booking was found with that ID.");
            }
        } catch (SQLException exception) {
            System.out.println("Could not cancel booking: " + exception.getMessage());
        }
    }

    // Reads a date in YYYY-MM-DD format and repeats for invalid dates.
    private LocalDate readDate() {
        while (true) {
            System.out.print("Booking date (YYYY-MM-DD): ");
            String input = readLine();
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException exception) {
                System.out.println("Enter a valid date such as 2026-12-31.");
            }
        }
    }

    // Loads and prints bookings for the requested user ID.
    private void showBookings() {
        int userId = readInt("User ID: ");
        try {
            ArrayList<Booking> bookings = bookingDAO.findByUserId(userId);
            if (bookings.isEmpty()) {
                System.out.println("No bookings were found for that user.");
                return;
            }
            for (Booking booking : bookings) {
                System.out.println("Booking " + booking.getBookingId()
                        + " | Resource " + booking.getResourceId()
                        + " | " + booking.getBookingDate()
                        + " at " + booking.getStartHour() + ":00"
                        + " | " + booking.getDuration() + " hour(s)"
                        + " | $" + booking.getTotalCost()
                        + " | " + booking.getStatus());
            }
        } catch (SQLException exception) {
            System.out.println("Could not load bookings: " + exception.getMessage());
        }
    }
}
