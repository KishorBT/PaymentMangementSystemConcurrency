package com.fintech.paymentsystem.repository;

import com.fintech.paymentsystem.model.Payment;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory repository for Payment entities.
 * Uses ConcurrentHashMap for thread-safe operations.
 */
public class PaymentRepository {
    private final Map<Long, Payment> payments = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong();

    public Payment save(Payment payment) {
        long newId = idCounter.incrementAndGet();
        Payment newPayment = new Payment(newId, payment.getAmount(), payment.getType(), payment.getCategory(), payment.getDescription(), payment.getUserIdAdded());
        payments.put(newId, newPayment);
        return newPayment;
    }

    public Optional<Payment> findById(long id) {
        return Optional.ofNullable(payments.get(id));
    }

    public Collection<Payment> findAll() {
        return payments.values();
    }
}

