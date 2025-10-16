package com.fintech.paymentsystem;

import com.fintech.paymentsystem.model.User;
import com.fintech.paymentsystem.model.enums.PaymentCategory;
import com.fintech.paymentsystem.model.enums.PaymentStatus;
import com.fintech.paymentsystem.model.enums.PaymentType;
import com.fintech.paymentsystem.model.enums.UserRole;
import com.fintech.paymentsystem.service.PaymentService;
import com.fintech.paymentsystem.service.ReportService;
import com.fintech.paymentsystem.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Month;
import java.util.InputMismatchException;
import java.util.Scanner;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Main application class for the Payments Management System.
 * Provides a menu-driven command-line interface for users to interact with the system.
 */
public class PaymentSystemApp {

    private static final Logger logger = LoggerFactory.getLogger(PaymentSystemApp.class);

    private static final UserService userService = new UserService();
    private static final PaymentService paymentService = new PaymentService();
    private static final ReportService reportService = new ReportService(paymentService);
    private static User currentUser = null;

    public static void main(String[] args) {
        System.setProperty(org.slf4j.impl.SimpleLogger.DEFAULT_LOG_LEVEL_KEY, "INFO");
        logger.info("Application starting up...");
        Scanner scanner = new Scanner(System.in);

        while (true) {
            if (currentUser == null) {
                showLoginMenu(scanner);
            } else {
                showMainMenu(scanner);
            }
        }
    }

    private static void showLoginMenu(Scanner scanner) {
        System.out.println("\n--- Welcome to the Payments Management System ---");
        System.out.println("1. Login");
        System.out.println("2. Exit");
        System.out.print("Choose an option: ");

        try {
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            if (choice == 1) {
                handleLogin(scanner);
            } else if (choice == 2) {
                logger.info("Application shutting down.");
                paymentService.shutdown();
                System.exit(0);
            } else {
                System.out.println("Invalid option. Please try again.");
            }
        } catch (InputMismatchException e) {
            System.out.println("Invalid input. Please enter a number.");
            scanner.nextLine(); // Clear invalid input
        }
    }

    private static void handleLogin(Scanner scanner) {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        currentUser = userService.login(username, password);

        if (currentUser != null) {
            logger.info("User '{}' logged in successfully with role {}.", currentUser.getUsername(), currentUser.getRole());
            System.out.println("\nLogin successful! Welcome, " + currentUser.getUsername());
        } else {
            logger.warn("Failed login attempt for username '{}'.", username);
            System.out.println("\nInvalid credentials. Please try again.");
        }
    }

    private static void showMainMenu(Scanner scanner) {
        System.out.println("\n--- Main Menu ---");
        System.out.println("Logged in as: " + currentUser.getUsername() + " (" + currentUser.getRole() + ")");
        System.out.println("1. View All Payments");

        if (currentUser.getRole() == UserRole.ADMIN || currentUser.getRole() == UserRole.FINANCE_MANAGER) {
            System.out.println("2. Add New Payment");
            System.out.println("3. Update Payment Status");
            System.out.println("4. Generate Monthly Report");
            System.out.println("5. Generate Quarterly Report");
            System.out.println("6. Simulate Concurrent Payment Updates");
        }

        System.out.println("9. Logout");
        System.out.print("Choose an option: ");

        try {
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    viewAllPayments();
                    break;
                case 2:
                    if (hasPermission(UserRole.FINANCE_MANAGER)) addPayment(scanner);
                    break;
                case 3:
                    if (hasPermission(UserRole.FINANCE_MANAGER)) updatePaymentStatus(scanner);
                    break;
                case 4:
                    if (hasPermission(UserRole.FINANCE_MANAGER)) generateMonthlyReport(scanner);
                    break;
                case 5:
                    if (hasPermission(UserRole.FINANCE_MANAGER)) generateQuarterlyReport(scanner);
                    break;
                case 6:
                    if (hasPermission(UserRole.FINANCE_MANAGER)) simulateConcurrentUpdates();
                    break;
                case 9:
                    logout();
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        } catch (InputMismatchException e) {
            System.out.println("Invalid input. Please enter a number.");
            scanner.nextLine(); // Clear invalid input
        }
    }

    private static boolean hasPermission(UserRole requiredRole) {
        if (currentUser.getRole() == UserRole.ADMIN || currentUser.getRole() == requiredRole) {
            return true;
        }
        System.out.println("Access Denied. You do not have the required permissions.");
        return false;
    }

    private static void viewAllPayments() {
        System.out.println("\n--- All Payments ---");
        paymentService.getAllPayments().forEach(System.out::println);
    }

    private static void addPayment(Scanner scanner) {
        try {
            System.out.println("\n--- Add New Payment ---");
            System.out.print("Enter amount: ");
            double amount = scanner.nextDouble();
            scanner.nextLine();

            System.out.print("Enter type (INCOMING, OUTGOING): ");
            PaymentType type = PaymentType.valueOf(scanner.nextLine().toUpperCase());

            System.out.print("Enter category (SALARY, VENDOR_PAYMENT, CLIENT_INVOICE): ");
            PaymentCategory category = PaymentCategory.valueOf(scanner.nextLine().toUpperCase());

            System.out.print("Enter description: ");
            String description = scanner.nextLine();

            paymentService.addPayment(amount, type, category, description, currentUser);
            System.out.println("Payment added successfully.");

        } catch (IllegalArgumentException e) {
            System.out.println("Invalid input. Please check the values and try again.");
        } catch (InputMismatchException e) {
            System.out.println("Invalid amount. Please enter a numeric value.");
            scanner.nextLine();
        }
    }

    private static void updatePaymentStatus(Scanner scanner) {
        try {
            System.out.println("\n--- Update Payment Status ---");
            viewAllPayments();
            System.out.print("\nEnter Payment ID to update: ");
            long paymentId = scanner.nextLong();
            scanner.nextLine();

            System.out.print("Enter new status (PENDING, PROCESSING, COMPLETED): ");
            PaymentStatus newStatus = PaymentStatus.valueOf(scanner.nextLine().toUpperCase());

            paymentService.updatePaymentStatus(paymentId, newStatus, currentUser);
            System.out.println("Payment status updated successfully.");

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (InputMismatchException e) {
            System.out.println("Invalid ID. Please enter a numeric value.");
            scanner.nextLine();
        }
    }

    private static void generateMonthlyReport(Scanner scanner) {
        try {
            System.out.println("\n--- Generate Monthly Report ---");
            System.out.print("Enter year (e.g., 2025): ");
            int year = scanner.nextInt();
            System.out.print("Enter month (1-12): ");
            int month = scanner.nextInt();
            scanner.nextLine();

            String report = reportService.generateMonthlyReport(year, Month.of(month));
            System.out.println(report);

        } catch (Exception e) {
            System.out.println("Failed to generate report: " + e.getMessage());
        }
    }

    private static void generateQuarterlyReport(Scanner scanner) {
        try {
            System.out.println("\n--- Generate Quarterly Report ---");
            System.out.print("Enter year (e.g., 2025): ");
            int year = scanner.nextInt();
            System.out.print("Enter quarter (1-4): ");
            int quarter = scanner.nextInt();
            scanner.nextLine();

            String report = reportService.generateQuarterlyReport(year, quarter);
            System.out.println(report);

        } catch (Exception e) {
            System.out.println("Failed to generate report: " + e.getMessage());
        }
    }

    private static void simulateConcurrentUpdates() {
        // First, add a payment to be the target of concurrent updates
        long paymentId = paymentService.addPayment(1000.0, PaymentType.OUTGOING, PaymentCategory.VENDOR_PAYMENT, "Concurrent Test Payment", currentUser).getId();

        System.out.println("\n--- Simulating 5 Concurrent Updates on Payment ID: " + paymentId + " ---");
        System.out.println("Initial Status: " + paymentService.getPaymentById(paymentId).get().getStatus());

        int numberOfThreads = 5;
        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);
        CountDownLatch latch = new CountDownLatch(numberOfThreads);

        // Task 1: Update status to PROCESSING
        Runnable task1 = () -> {
            paymentService.updatePaymentStatus(paymentId, PaymentStatus.PROCESSING, userService.getUserByUsername("admin"));
            latch.countDown();
        };

        // Task 2: Another user tries to set it to COMPLETED
        Runnable task2 = () -> {
            paymentService.updatePaymentStatus(paymentId, PaymentStatus.COMPLETED, userService.getUserByUsername("finance"));
            latch.countDown();
        };

        // Task 3: A third user tries to set it back to PENDING
        Runnable task3 = () -> {
            paymentService.updatePaymentStatus(paymentId, PaymentStatus.PENDING, userService.getUserByUsername("admin"));
            latch.countDown();
        };

        executor.submit(task1);
        executor.submit(task2);
        executor.submit(task3);
        executor.submit(task1); // Submit again to show locking
        executor.submit(task2);

        try {
            latch.await(); // Wait for all tasks to complete
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Concurrency simulation was interrupted.", e);
        }

        executor.shutdown();
        System.out.println("Simulation finished.");
        System.out.println("Final Status: " + paymentService.getPaymentById(paymentId).get().getStatus());
    }


    private static void logout() {
        logger.info("User '{}' logged out.", currentUser.getUsername());
        currentUser = null;
        System.out.println("You have been logged out.");
    }
}

