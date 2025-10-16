package com.fintech.paymentsystem.service;

import com.fintech.paymentsystem.model.Payment;
import com.fintech.paymentsystem.model.enums.PaymentType;

import java.time.Month;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for generating financial reports.
 */
public class ReportService {

    private final PaymentService paymentService;

    public ReportService(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    public String generateMonthlyReport(int year, Month month) {
        List<Payment> monthlyPayments = paymentService.getAllPayments().stream()
                .filter(p -> p.getPaymentDate().getYear() == year && p.getPaymentDate().getMonth() == month)
                .collect(Collectors.toList());

        return generateReportSummary("Monthly", month.toString() + " " + year, monthlyPayments);
    }

    public String generateQuarterlyReport(int year, int quarter) {
        if (quarter < 1 || quarter > 4) {
            throw new IllegalArgumentException("Quarter must be between 1 and 4.");
        }
        Month startMonth = Month.of((quarter - 1) * 3 + 1);
        Month endMonth = Month.of(quarter * 3);

        List<Payment> quarterlyPayments = paymentService.getAllPayments().stream()
                .filter(p -> p.getPaymentDate().getYear() == year)
                .filter(p -> {
                    int monthValue = p.getPaymentDate().getMonthValue();
                    return monthValue >= startMonth.getValue() && monthValue <= endMonth.getValue();
                })
                .collect(Collectors.toList());

        String period = String.format("Q%d %d (%s - %s)", quarter, year, startMonth, endMonth);
        return generateReportSummary("Quarterly", period, quarterlyPayments);
    }

    private String generateReportSummary(String reportType, String period, List<Payment> payments) {
        double totalIncoming = payments.stream()
                .filter(p -> p.getType() == PaymentType.INCOMING)
                .mapToDouble(Payment::getAmount)
                .sum();

        double totalOutgoing = payments.stream()
                .filter(p -> p.getType() == PaymentType.OUTGOING)
                .mapToDouble(Payment::getAmount)
                .sum();

        double netFlow = totalIncoming - totalOutgoing;

        StringBuilder report = new StringBuilder();
        report.append("\n============================================\n");
        report.append(String.format("          %s Financial Report\n", reportType));
        report.append(String.format("          Period: %s\n", period));
        report.append("============================================\n");
        report.append(String.format("Total Incoming: $%.2f\n", totalIncoming));
        report.append(String.format("Total Outgoing: $%.2f\n", totalOutgoing));
        report.append("--------------------------------------------\n");
        report.append(String.format("Net Financial Flow: $%.2f\n", netFlow));
        report.append("--------------------------------------------\n");
        report.append("Transaction Details:\n");
        if (payments.isEmpty()) {
            report.append("No transactions for this period.\n");
        } else {
            payments.forEach(p -> report.append("- ").append(p.toString()).append("\n"));
        }
        report.append("============================================\n");

        return report.toString();
    }
}

