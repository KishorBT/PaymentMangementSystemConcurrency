package com.fintech.paymentsystem.model;

import com.fintech.paymentsystem.model.enums.PaymentCategory;
import com.fintech.paymentsystem.model.enums.PaymentStatus;
import com.fintech.paymentsystem.model.enums.PaymentType;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Represents a single payment transaction in the system.
 */
public class Payment {
    private final long id;
    private final double amount;
    private final PaymentType type;
    private final PaymentCategory category;
    private PaymentStatus status;
    private final String description;
    private final LocalDateTime paymentDate;
    private final long userIdAdded;

    public Payment(long id, double amount, PaymentType type, PaymentCategory category, String description, long userIdAdded) {
        this.id = id;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.status = PaymentStatus.PENDING; // Default status
        this.description = description;
        this.paymentDate = LocalDateTime.now();
        this.userIdAdded = userIdAdded;
    }

    // Getters
    public long getId() {
        return id;
    }

    public double getAmount() {
        return amount;
    }

    public PaymentType getType() {
        return type;
    }

    public PaymentCategory getCategory() {
        return category;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public long getUserIdAdded() {
        return userIdAdded;
    }

    // Setter for status
    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return String.format("Payment[ID=%d, Amount=%.2f, Type=%s, Category=%s, Status=%s, Date=%s, Desc='%s']",
                id, amount, type, category, status, paymentDate.format(formatter), description);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Payment payment = (Payment) o;
        return id == payment.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

