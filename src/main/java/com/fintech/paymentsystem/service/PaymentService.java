package com.fintech.paymentsystem.service;

import com.fintech.paymentsystem.model.Payment;
import com.fintech.paymentsystem.model.User;
import com.fintech.paymentsystem.model.enums.PaymentCategory;
import com.fintech.paymentsystem.model.enums.PaymentStatus;
import com.fintech.paymentsystem.model.enums.PaymentType;
import com.fintech.paymentsystem.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Service class for handling business logic related to payments.
 * Implements concurrency controls for safe multi-user operations.
 */
public class PaymentService {
    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);
    private final PaymentRepository paymentRepository = new PaymentRepository();
    private final AuditService auditService = new AuditService();
    private final ExecutorService executorService = Executors.newCachedThreadPool();

    // A lock for operations that need to be strictly atomic on a specific payment.
    private final ReentrantLock updateLock = new ReentrantLock();

    public Payment addPayment(double amount, PaymentType type, PaymentCategory category, String description, User user) {
        Payment payment = new Payment(0, amount, type, category, description, user.getId());
        Payment savedPayment = paymentRepository.save(payment);

        executorService.submit(() -> {
            String logDetails = String.format("Payment created: ID %d, Amount %.2f", savedPayment.getId(), savedPayment.getAmount());
            auditService.log("PAYMENT_CREATE", logDetails, user);
            logger.info("Audit log created for new payment ID {}", savedPayment.getId());
        });

        return savedPayment;
    }

    public void updatePaymentStatus(long paymentId, PaymentStatus newStatus, User user) {
        updateLock.lock(); // Acquire lock to ensure atomicity
        try {
            Optional<Payment> paymentOpt = paymentRepository.findById(paymentId);
            if (paymentOpt.isPresent()) {
                Payment payment = paymentOpt.get();
                PaymentStatus oldStatus = payment.getStatus();
                payment.setStatus(newStatus);

                // Simulate some processing time
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                String logDetails = String.format("Status of payment ID %d changed from %s to %s.", paymentId, oldStatus, newStatus);
                auditService.log("STATUS_UPDATE", logDetails, user);
                logger.info("User '{}' updated payment ID {} status from {} to {}", user.getUsername(), paymentId, oldStatus, newStatus);
            } else {
                logger.warn("Attempt to update non-existent payment with ID {}", paymentId);
                throw new IllegalArgumentException("Payment not found with ID: " + paymentId);
            }
        } finally {
            updateLock.unlock(); // Release the lock
        }
    }

    public Optional<Payment> getPaymentById(long id) {
        return paymentRepository.findById(id);
    }

    public Collection<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public void shutdown() {
        executorService.shutdown();
    }
}

