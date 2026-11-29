package com.joysistvi.ribbons.view;

import com.joysistvi.ribbons.model.Payment;
import com.joysistvi.ribbons.model.Rental;
import com.joysistvi.ribbons.model.User;
import com.joysistvi.ribbons.model.enums.PaymentMethod;
import com.joysistvi.ribbons.model.enums.PaymentType;
import com.joysistvi.ribbons.model.enums.RentalStatus;
import com.joysistvi.ribbons.service.PaymentService;
import com.joysistvi.ribbons.service.RentalService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PaymentView {

    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final PaymentService paymentService;
    private final RentalService rentalService;

    public PaymentView(PaymentService paymentService, RentalService rentalService) {
        this.paymentService = paymentService;
        this.rentalService = rentalService;
    }

    public void handleMenu(User currentUser) {
        while (true) {
            ConsoleInput.clearScreen();
            System.out.println("\n=== MANAGE PAYMENTS ===");
            System.out.println("1. View All Payments");
            System.out.println("2. View Payments by Rental");
            System.out.println("3. Record Payment");
            System.out.println("0. Back");

            int choice = ConsoleInput.readInt("Choose an option: ");
            switch (choice) {
                case 1 -> displayAllPayments();
                case 2 -> promptPaymentsByRental();
                case 3 -> promptRecordPayment(currentUser);
                case 0 -> {
                    return;
                }
                default -> System.out.println("Invalid option. Please try again.");
            }

            ConsoleInput.pause();
        }
    }

    public void displayAllPayments() {
        List<Payment> payments = paymentService.getAllPayments();

        System.out.println("\n----- Payments -----");
        printPayments(payments);
    }

    public void promptPaymentsByRental() {
        Rental rental = promptRental("\n----- View Payments by Rental -----");

        if (rental == null) {
            return;
        }

        printSummary(rental);

        System.out.println("\n----- Payments -----");
        printPayments(paymentService.getPaymentsByRental(rental.getId()));
    }

    public void promptRecordPayment(User currentUser) {
        if (currentUser == null) {
            System.out.println("Please log in to record a payment.");
            return;
        }

        Rental rental = promptRental("\n----- Record Payment -----");

        if (rental == null) {
            return;
        }

        if (rental.getStatus() == RentalStatus.CANCELLED) {
            System.out.println("Rental is CANCELLED. Payments cannot be recorded.");
            return;
        }

        printSummary(rental);

        PaymentType paymentType = promptPaymentType();
        BigDecimal remaining = paymentService.getRemainingAmount(rental.getId(), paymentType);

        System.out.println("Remaining " + paymentType + ": " + remaining);
        System.out.println("Note: Press Enter without typing anything to pay the full remaining amount.");
        String amountInput = ConsoleInput.readString("Enter amount: ");

        BigDecimal amount = remaining;

        if (!amountInput.trim().isEmpty()) {
            amount = parseAmount(amountInput);

            if (amount == null) {
                return;
            }
        }

        PaymentMethod paymentMethod = promptPaymentMethod();
        String referenceNo = null;

        if (paymentMethod == PaymentMethod.GCASH) {
            referenceNo = ConsoleInput.readString("Enter GCash reference no: ");
        }

        boolean recorded = paymentService.recordPayment(rental.getId(), currentUser.getId(), amount, paymentType,
                paymentMethod, referenceNo);

        if (recorded) {
            System.out.println("\nPayment of " + amount + " (" + paymentType + ", " + paymentMethod + ") recorded for "
                    + rental.getRentalNo() + "!");
        } else {
            System.out.println("Failed to record payment.");
        }
    }

    private Rental promptRental(String title) {
        System.out.println(title);

        List<Rental> rentals = new ArrayList<>();

        for (Rental rental : rentalService.getAllRentals()) {
            if (rental.getStatus() != RentalStatus.CANCELLED) {
                rentals.add(rental);
            }
        }

        if (rentals.isEmpty()) {
            System.out.println("No rentals found.");
            return null;
        }

        printRentals(rentals);
        int id = ConsoleInput.readInt("Enter rental ID: ");

        Rental rental = rentalService.getRentalById(id);

        if (rental == null) {
            System.out.println("Rental not found.");
        }

        return rental;
    }

    private void printSummary(Rental rental) {
        System.out.println("\nRental No : " + rental.getRentalNo() + " (" + rental.getStatus() + ")");
        System.out.println("Customer  : " + rental.getCustomerName());

        String border = ConsoleInput.border(15, 10, 10, 10);

        System.out.println(border);
        System.out.printf("| %-15s | %10s | %10s | %10s |%n", "Type", "Due", "Paid", "Remaining");
        System.out.println(border);

        for (PaymentType paymentType : PaymentType.values()) {
            BigDecimal paid = paymentService.getTotalPaid(rental.getId(), paymentType);
            BigDecimal remaining = paymentService.getRemainingAmount(rental.getId(), paymentType);
            BigDecimal due = paid.add(remaining);

            System.out.printf("| %-15s | %10s | %10s | %10s |%n", paymentType, due, paid, remaining);
        }

        System.out.println(border);
    }

    private PaymentType promptPaymentType() {
        PaymentType[] types = PaymentType.values();

        while (true) {
            System.out.println("Payment type:");

            for (int i = 0; i < types.length; i++) {
                System.out.println((i + 1) + ". " + types[i]);
            }

            int choice = ConsoleInput.readInt("Choose payment type: ");

            if (choice >= 1 && choice <= types.length) {
                return types[choice - 1];
            }

            System.out.println("Invalid payment type. Please try again.");
        }
    }

    private PaymentMethod promptPaymentMethod() {
        while (true) {
            System.out.println("Payment method:");
            System.out.println("1. CASH");
            System.out.println("2. GCASH");
            int choice = ConsoleInput.readInt("Choose payment method: ");

            switch (choice) {
                case 1 -> {
                    return PaymentMethod.CASH;
                }
                case 2 -> {
                    return PaymentMethod.GCASH;
                }
                default -> System.out.println("Invalid payment method. Please try again.");
            }
        }
    }

    private BigDecimal parseAmount(String input) {
        try {
            return new BigDecimal(input.trim()).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            System.out.println("\nValidation Error: Amount must be a valid number (e.g. 1500 or 1500.50).");
            return null;
        }
    }

    private void printRentals(List<Rental> rentals) {
        String border = ConsoleInput.border(5, 16, 22, 10, 10, 13);

        System.out.println(border);
        System.out.printf("| %-5s | %-16s | %-22s | %10s | %10s | %-13s |%n",
                "ID", "Rental No", "Customer", "Subtotal", "Deposit", "Status");
        System.out.println(border);

        for (Rental rental : rentals) {
            System.out.printf("| %-5d | %-16s | %-22s | %10s | %10s | %-13s |%n",
                    rental.getId(),
                    rental.getRentalNo(),
                    ConsoleInput.truncate(rental.getCustomerName(), 22),
                    rental.getSubtotal(),
                    rental.getDepositAmount(),
                    rental.getStatus());
        }

        System.out.println(border);
    }

    private void printPayments(List<Payment> payments) {
        if (payments == null || payments.isEmpty()) {
            System.out.println("No payments found.");
            return;
        }

        String border = ConsoleInput.border(5, 9, 16, 10, 15, 6, 15, 12);

        System.out.println(border);
        System.out.printf("| %-5s | %-9s | %-16s | %10s | %-15s | %-6s | %-15s | %-12s |%n",
                "ID", "Rental ID", "Paid At", "Amount", "Type", "Method", "Reference No", "Received By");
        System.out.println(border);

        for (Payment payment : payments) {
            System.out.printf("| %-5d | %-9d | %-16s | %10s | %-15s | %-6s | %-15s | %-12s |%n",
                    payment.getId(),
                    payment.getRentalId(),
                    payment.getPaidAt().format(DATE_TIME_FORMAT),
                    payment.getAmount(),
                    payment.getPaymentType(),
                    payment.getPaymentMethod(),
                    payment.getReferenceNo() == null ? "-" : ConsoleInput.truncate(payment.getReferenceNo(), 15),
                    ConsoleInput.truncate(payment.getReceivedByUsername(), 12));
        }

        System.out.println(border);
    }
}