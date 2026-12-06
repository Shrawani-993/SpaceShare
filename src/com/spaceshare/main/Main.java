package com.spaceshare.main;

import com.spaceshare.dao.BookingDAO;
import com.spaceshare.dao.ResourceDAO;
import com.spaceshare.dao.UserDAO;
import com.spaceshare.exception.InvalidBookingException;
import com.spaceshare.exception.ResourceUnavailableException;
import com.spaceshare.exception.UserNotFoundException;
import com.spaceshare.model.Booking;
import com.spaceshare.model.ConferenceHall;
import com.spaceshare.model.Desk;
import com.spaceshare.model.MeetingRoom;
import com.spaceshare.model.Resource;
import com.spaceshare.model.User;
import com.spaceshare.service.BookingExpiryThread;
import com.spaceshare.service.BookingService;
import com.spaceshare.service.ReportService;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {
    private final Scanner scanner;
    private final UserDAO userDAO = new UserDAO();
    private final ResourceDAO resourceDAO = new ResourceDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final BookingService bookingService =
            new BookingService(userDAO, resourceDAO, bookingDAO);
    private final ReportService reportService = new ReportService(bookingDAO);

    // Keeps the supplied console scanner for reading menu input.
    public Main(Scanner scanner) {
        this.scanner = scanner;
    }

    // Starts the menu and stops the expiry thread when the app exits.
    public static void main(String[] args) {
        BookingExpiryThread expiryThread = new BookingExpiryThread();
        expiryThread.start();
        try (Scanner scanner = new Scanner(System.in)) {
            try {
                new Main(scanner).runMenu();
            } catch (NoSuchElementException exception) {
                System.out.println("\nNo more input. Exiting SpaceShare.");
            } finally {
                expiryThread.stopRunning();
            }
        }
    }

    // Repeats the menu and reports database or booking errors without exiting.
    private void runMenu() {
        boolean keepRunning = true;
        while (keepRunning) {
            printMenu();
            try {
                int choice = readInt("Choose an option: ");
                switch (choice) {
                    case 1:
                        addUser();
                        break;
                    case 2:
                        viewUsers();
                        break;
                    case 3:
                        addResource();
                        break;
                    case 4:
                        viewResources();
                        break;
                    case 5:
                        searchResources();
                        break;
                    case 6:
                        bookResource();
                        break;
                    case 7:
                        cancelBooking();
                        break;
                    case 8:
                        viewMyBookings();
                        break;
                    case 9:
                        viewAllBookings();
                        break;
                    case 10:
                        reportService.generateReport();
                        break;
                    case 0:
                        keepRunning = false;
                        break;
                    default:
                        System.out.println("Choose one of the listed menu numbers.");
                        break;
                }
            } catch (InvalidBookingException | ResourceUnavailableException
                    | UserNotFoundException exception) {
                System.out.println("Booking could not be completed: "
                        + exception.getMessage());
            } catch (SQLException exception) {
                System.out.println("Database error: " + exception.getMessage());
            } catch (InputMismatchException exception) {
                scanner.nextLine();
                System.out.println("Please enter a value in the requested format.");
            }
        }
        System.out.println("Goodbye.");
    }

    // Prints the numbered choices available in the command-line app.
    private void printMenu() {
        System.out.println("\n========== SpaceShare ==========");
        System.out.println("1. Add User");
        System.out.println("2. View Users");
        System.out.println("3. Add Resource");
        System.out.println("4. View Resources");
        System.out.println("5. Search Resource");
        System.out.println("6. Book Resource");
        System.out.println("7. Cancel Booking");
        System.out.println("8. View My Bookings");
        System.out.println("9. View All Bookings");
        System.out.println("10. Export Report to File");
        System.out.println("0. Exit");
    }

    // Reads a whole number and repeats the prompt for invalid input.
    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNext()) {
                throw new NoSuchElementException("Console input ended.");
            }
            try {
                int value = scanner.nextInt();
                scanner.nextLine();
                return value;
            } catch (InputMismatchException exception) {
                scanner.nextLine();
                System.out.println("Please enter a whole number.");
            }
        }
    }

    // Reads a decimal number and repeats the prompt for invalid input.
    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNext()) {
                throw new NoSuchElementException("Console input ended.");
            }
            try {
                double value = scanner.nextDouble();
                scanner.nextLine();
                return value;
            } catch (InputMismatchException exception) {
                scanner.nextLine();
                System.out.println("Please enter a number.");
            }
        }
    }

    // Reads a non-empty line of text from the console.
    private String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                throw new NoSuchElementException("Console input ended.");
            }
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("This value cannot be empty.");
        }
    }

    // Reads a user name, email, and membership, then saves the new user.
    private void addUser() throws SQLException {
        String name = readText("Name: ");
        String email = readText("Email: ");
        String membership = readMembership();
        int userId = userDAO.addUser(new User(0, name, email, membership));
        System.out.println("User added with ID " + userId + ".");
    }

    // Reads BASIC or PREMIUM and returns the selected membership.
    private String readMembership() {
        while (true) {
            String membership = readText("Membership (BASIC or PREMIUM): ")
                    .toUpperCase(Locale.ROOT);
            if ("BASIC".equals(membership) || "PREMIUM".equals(membership)) {
                return membership;
            }
            System.out.println("Enter BASIC or PREMIUM.");
        }
    }

    // Loads and displays every registered user.
    private void viewUsers() throws SQLException {
        ArrayList<User> users = userDAO.getAllUsers();
        if (users.isEmpty()) {
            System.out.println("There are no users to display.");
            return;
        }
        System.out.printf("%-6s %-24s %-32s %-12s%n",
                "ID", "NAME", "EMAIL", "MEMBERSHIP");
        System.out.println("-----------------------------------------------------------------------");
        for (User user : users) {
            System.out.printf("%-6d %-24s %-32s %-12s%n",
                    user.getUserId(), user.getName(), user.getEmail(), user.getMembership());
        }
    }

    // Reads resource details, creates the matching subclass, and saves it.
    private void addResource() throws SQLException {
        int typeChoice = readResourceType();
        String name = readText("Resource name: ");
        int capacity = readInt("Capacity: ");
        double hourlyRate = readDouble("Hourly rate: ");
        if (capacity < 1 || hourlyRate < 0) {
            System.out.println("Capacity must be positive and rate cannot be negative.");
            return;
        }

        Resource resource;
        switch (typeChoice) {
            case 1:
                resource = new Desk(0, name, capacity, hourlyRate, "AVAILABLE");
                break;
            case 2:
                resource = new MeetingRoom(0, name, capacity, hourlyRate, "AVAILABLE");
                break;
            default:
                resource = new ConferenceHall(0, name, capacity, hourlyRate, "AVAILABLE");
                break;
        }
        int resourceId = resourceDAO.addResource(resource);
        System.out.println("Resource added with ID " + resourceId + ".");
    }

    // Repeats the prompt until a supported resource type is selected.
    private int readResourceType() {
        while (true) {
            System.out.println("Resource type: 1. Desk  2. Meeting Room  3. Conference Hall");
            int choice = readInt("Type: ");
            if (choice >= 1 && choice <= 3) {
                return choice;
            }
            System.out.println("Choose 1, 2, or 3.");
        }
    }

    // Loads and displays all resources from the database.
    private void viewResources() throws SQLException {
        displayResources(resourceDAO.getAllResources());
    }

    // Searches resources by type or by minimum capacity.
    private void searchResources() throws SQLException {
        System.out.println("1. Search by type");
        System.out.println("2. Search by minimum capacity");
        int choice = readInt("Search option: ");
        ArrayList<Resource> resources;
        if (choice == 1) {
            String type = readText("Type (DESK, MEETING_ROOM, CONFERENCE_HALL): ")
                    .toUpperCase(Locale.ROOT);
            resources = resourceDAO.search(type);
        } else if (choice == 2) {
            resources = resourceDAO.search(readInt("Minimum capacity: "));
        } else {
            System.out.println("Choose 1 or 2.");
            return;
        }
        displayResources(resources);
    }

    // Prints resource details in aligned columns.
    private void displayResources(ArrayList<Resource> resources) {
        if (resources.isEmpty()) {
            System.out.println("No resources matched.");
            return;
        }
        System.out.printf("%-6s %-22s %-20s %-10s %-14s %-12s%n",
                "ID", "NAME", "TYPE", "CAPACITY", "HOURLY RATE", "STATUS");
        System.out.println("--------------------------------------------------------------------------------");
        for (Resource resource : resources) {
            System.out.printf("%-6d %-22s %-20s %-10d $%-13.2f %-12s%n",
                    resource.getResourceId(), resource.getName(), resource.getType(),
                    resource.getCapacity(), resource.getHourlyRate(), resource.getStatus());
        }
    }

    // Reads booking details and asks the service to save the booking.
    private void bookResource()
            throws SQLException, InvalidBookingException, ResourceUnavailableException,
            UserNotFoundException {
        int userId = readInt("User ID: ");
        int resourceId = readInt("Resource ID: ");
        LocalDate date = readDate();
        int startHour = readInt("Start hour (0-23): ");
        int duration = readInt("Duration in hours (1-8): ");
        Booking booking = bookingService.bookResource(
                userId, resourceId, date, startHour, duration);
        System.out.printf("Booking #%d confirmed. Total cost: $%.2f%n",
                booking.getBookingId(), booking.getTotalCost());
    }

    // Reads a date in YYYY-MM-DD format and repeats for invalid dates.
    private LocalDate readDate() {
        while (true) {
            String input = readText("Booking date (YYYY-MM-DD): ");
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException exception) {
                System.out.println("Enter a date such as 2026-12-31.");
            }
        }
    }

    // Cancels the booking selected by its ID.
    private void cancelBooking() throws SQLException {
        int bookingId = readInt("Booking ID: ");
        if (bookingService.cancelBooking(bookingId)) {
            System.out.println("Booking cancelled.");
        } else {
            System.out.println("No booking was found with that ID.");
        }
    }

    // Loads and displays bookings belonging to the entered user ID.
    private void viewMyBookings() throws SQLException {
        int userId = readInt("User ID: ");
        displayBookings(bookingDAO.getBookingsByUser(userId));
    }

    // Loads and displays every booking.
    private void viewAllBookings() throws SQLException {
        displayBookings(bookingDAO.getAllBookings());
    }

    // Prints booking details in aligned columns.
    private void displayBookings(ArrayList<Booking> bookings) {
        if (bookings.isEmpty()) {
            System.out.println("No bookings to display.");
            return;
        }
        System.out.printf("%-8s %-8s %-10s %-12s %-12s %-10s %-12s%n",
                "BOOKING", "USER", "RESOURCE", "DATE", "START", "HOURS", "COST");
        System.out.println("----------------------------------------------------------------------------");
        for (Booking booking : bookings) {
            System.out.printf("%-8d %-8d %-10d %-12s %02d:00       %-10d $%-11.2f %s%n",
                    booking.getBookingId(), booking.getUserId(), booking.getResourceId(),
                    booking.getBookingDate(), booking.getStartHour(), booking.getDuration(),
                    booking.getTotalCost(), booking.getStatus());
        }
    }
}
