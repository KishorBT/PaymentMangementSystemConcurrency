1 Project Overview

    This document provides a comprehensive explanation of the Payments Management System,
    a menu-driven Java application designed to manage nancial transactions. The system tracks
    incoming and outgoing payments, supports user roles, maintains a detailed audit trail, and
    generates nancial reports.
    A key feature of this project is its robust implementation of concurrency controls using Java’s
    multithreading utilities to ensure data integrity and application responsiveness in a simulated
    multi-user environment.
  1.1 Core Features
  
    • Role-Based Access Control: Three user roles (Admin, Finance Manager, Viewer) with dif-
    ferent permissions.
    • Transaction Management: Add, view, and update the status of payments.
    • Financial Reporting: Generate monthly and quarterly summary reports.
    • Audit Trail: Asynchronously logs all signicant actions for full traceability.
    • Concurrency Simulation: Includes a built-in feature to demonstrate and test the thread-
    safe update mechanism.
    
  2 Code Logic in Detail
  
    The project follows a standard layered architecture (Model-Repository-Service) to separate concerns and improve maintainability.
  2.1 Project Structure
  
    The code is organized into a standard Maven directory structure:
    /src/main/java/com/fintech/paymentsystem/
    |-- model/
    | |-- enums/
    |-- repository/
    |-- service/
    |-- PaymentSystemApp.java
    
  2.2 Model Classes
  
    Located in com.fintech.paymentsystem.model, these are the data structures (POJOs) of the ap-
    plication.
    • Payment.java: Represents a single nancial transaction. It holds data like amount, type,
    category, status, and the user who added it.
    • User.java: Represents a user account with a username, password, and an assigned UserRole.
    • AuditEntry.java: Represents a single log entry in the audit trail.
    • Enums: The enums sub-package contains enumerations like PaymentStatus, PaymentType,
    PaymentCategory, and UserRole to ensure type safety and restrict values to a predened
    set.
  2.3 Repository Classes
  
    Located in com.fintech.paymentsystem.repository, these classes simulate a database layer
    and handle data storage and retrieval. They use thread-safe collections to support concurrent
    access.
    • PaymentRepository.java: Uses a ConcurrentHashMap to store Payment objects. This allows
    multiple threads to read and write data safely and eciently. An AtomicLong is used to
    generate unique IDs for new payments.
    • UserRepository.java: Manages user data, also using a ConcurrentHashMap. It is pre-populated
    with default users.
    • AuditRepository.java: Stores audit logs in a CopyOnWriteArrayList, which is optimized
    for situations where reads are far more frequent than writes.
    2.4 Service Classes (Business Logic)
    Located in com.fintech.paymentsystem.service, these classes contain the core business logic.
    • UserService.java: Handles user authentication logic.
    • AuditService.java: Responsible for creating and saving audit log entries.
    • ReportService.java: Contains logic for ltering payments by date and aggregating them
    into monthly or quarterly reports.
    • PaymentService.java (Concurrency Hub): This is the most critical service.
    – Asynchronous Auditing: It uses an ExecutorService (a cached thread pool) to of-
    oad the task of audit logging to a background thread. When a payment is added,
    the user gets an immediate response, and the logging happens in parallel.
    – Thread-Safe Updates: It uses a java.util.concurrent.locks.ReentrantLock to pro-
    tect the updatePaymentStatus method. This lock ensures that only one thread can
    modify a payment’s status at a time, preventing race conditions. The lock is always
    released in a finally block to avoid deadlocks.
    
Code Snippet: The Locking Mechanism in PaymentService.java

     public void updatePaymentStatus(Long paymentId, PaymentStatus newStatus, User user) {
      updateLock.lock(); // Acquire lock to ensure atomicity
      try {
          // ... find payment and update its status ...
  
          // Simulate processing time to make contention observable in VisualVM
          Thread.sleep(3000);
  
          // ... log the action ...
      } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
      } finally {
          updateLock.unlock(); // Always release the lock in a finally block
      }
    }

2.5 Main Application Class

    PaymentSystemApp.java is the entry point of the application. It contains the main method and
    is responsible for:
    • Displaying the command-line menu.
    • Handling user input via a Scanner.
    • Calling the appropriate service methods based on user choices.
    • Managing the current user’s session (login/logout).
    • Initiating the concurrency simulation.
    
3 How to Compile and Run

3.1 Prerequisites

    • Java Development Kit (JDK): Version 11 or higher.
    • Apache Maven: To manage dependencies and build the project.
3.2 Compilation Steps

    1. Open a terminal or command prompt.
    2. Navigate to the root directory of the project (where the pom.xml le is located).
    3. Run the Maven build command:
    
    mvn clean package

    This command will compile the code, run tests, and package everything into a single, ex-
    ecutable JAR le in the target/ directory. The le will be named something like payments-
    management-system-1.0.0-jar-with-dependencies.jar.
3.3 Execution

    Run the application using the following command from the project’s root directory:
    java -jar target/payments-management-system-1.0.0-jar-with-dependencies.jar
    
4 User Guide

4.1 Logging In

    When the application starts, you must log in. Use one of the predened credentials:
    • Username: admin, Password: admin123 (Full Access)
    • Username: finance, Password: finance123 (Can manage payments)
    • Username: viewer, Password: viewer123 (View-only access)


4.2 Menu Options

    After logging in, you will see a menu tailored to your role. Follow the on-screen prompts to
    perform actions like adding payments, updating statuses, or generating reports.
    
5 Concurrency Analysis with VisualVM

This is a key part of the project evaluation, allowing you to see the multithreading in action.

    1. Start the Application: Run the JAR le as instructed above.
    2. Launch VisualVM: Start the VisualVM application.
    3. Connect to Process: On the left panel, nd and double-click the com.fintech.paymentsystem.PaymentS
    process.
    4. Open Threads Tab: Navigate to the ”Threads” tab.
    5. Run Simulation: In your terminal, log in and select menu option 6: Simulate Concurrent
    Payment Updates.
    6. Observe in VisualVM: Immediately switch back to VisualVM. You will see one of the worker
    threads (pool-1-thread-X) in a green (Runnable) state, while the other worker threads are
    in an orange (Monitor) state. This orange state means they are blocked, waiting for the
    lock. This is the visual proof that your synchronization is working correctly.
