package com.joysistvi.ribbons.view;

import com.joysistvi.ribbons.model.Payment;
import com.joysistvi.ribbons.model.Rental;
import com.joysistvi.ribbons.model.RentalItem;
import com.joysistvi.ribbons.model.enums.PaymentType;
import com.joysistvi.ribbons.service.PaymentService;
import com.joysistvi.ribbons.service.RentalService;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReceiptView {

    private static final String LINE = "=".repeat(56);
    private static final String DASH = "-".repeat(56);
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final RentalService rentalService;
    private final PaymentService paymentService;

    public ReceiptView(RentalService rentalService, PaymentService paymentService) {
        this.rentalService = rentalService;
        this.paymentService = paymentService;
    }

    public void handleMenu() {
        ConsoleInput.clearScreen();
        System.out.println("\n=== PRINT RECEIPT ===");

        List<Rental> rentals = rentalService.getAllRentals();

        if (rentals.isEmpty()) {
            System.out.println("No rentals found.");
            ConsoleInput.pause();
            return;
        }

        String border = ConsoleInput.border(5, 16, 22, 13);

        System.out.println(border);
        System.out.printf("| %-5s | %-16s | %-22s | %-13s |%n", "ID", "Rental No", "Customer", "Status");
        System.out.println(border);

        for (Rental rental : rentals) {
            System.out.printf("| %-5d | %-16s | %-22s | %-13s |%n",
                    rental.getId(),
                    rental.getRentalNo(),
                    ConsoleInput.truncate(rental.getCustomerName(), 22),
                    rental.getStatus());
        }

        System.out.println(border);

        int id = ConsoleInput.readInt("Enter rental ID: ");
        Rental rental = rentalService.getRentalById(id);

        if (rental == null) {
            System.out.println("Rental not found.");
        } else {
            printReceipt(rental);
        }

        ConsoleInput.pause();
    }

    public void printReceipt(Rental rental) {
        System.out.println("\n" + LINE);
        System.out.println(center("LOLITA RENTAL BRIDAL BOUTIQUE"));
        System.out.println(center("Rental Receipt"));
        System.out.println(LINE);
        System.out.println("Rental No    : " + rental.getRentalNo());
        System.out.println("Customer     : " + rental.getCustomerName());
        System.out.println("Event        : " + rental.getEventName());
        System.out.println("Processed By : " + rental.getProcessedByUsername());
        System.out.println("Pick-up Date : " + rental.getPickupDate());
        System.out.println("Event Date   : " + rental.getEventDate());
        System.out.println("Due Date     : " + rental.getDueDate());
        System.out.println("Return Date  : " + (rental.getReturnDate() == null ? "-" : rental.getReturnDate()));
        System.out.println("Status       : " + rental.getStatus());
        System.out.println(DASH);

        for (RentalItem rentalItem : rentalService.getRentalItems(rental.getId())) {
            String label = rentalItem.getSku() + " " + rentalItem.getItemName();
            System.out.printf("%-44s %11s%n", ConsoleInput.truncate(label, 44), rentalItem.getUnitPrice());

            if (rentalItem.getReturnCondition() != null) {
                System.out.printf("   Returned: %-31s %11s%n", rentalItem.getReturnCondition(),
                        rentalItem.getDamageFee().compareTo(BigDecimal.ZERO) > 0 ? rentalItem.getDamageFee() : "");
            }
        }

        System.out.println(DASH);
        printAmount("Subtotal", rental.getSubtotal());
        printAmount("Late Fee", rental.getLateFee());
        printAmount("Damage Fees", rental.getDamageTotal());
        printAmount("TOTAL CHARGES", rental.getTotalAmount());
        printAmount("Security Deposit", rental.getDepositAmount());
        System.out.println(DASH);

        List<Payment> payments = paymentService.getPaymentsByRental(rental.getId());

        if (payments.isEmpty()) {
            System.out.println("No payments recorded.");
        } else {
            System.out.println("Payments:");

            for (Payment payment : payments) {
                String reference = payment.getReferenceNo() == null ? "" : " #" + payment.getReferenceNo();
                String label = payment.getPaidAt().format(DATE_TIME_FORMAT) + " " + payment.getPaymentType()
                        + " " + payment.getPaymentMethod() + reference;
                System.out.printf("  %-42s %11s%n", ConsoleInput.truncate(label, 42), payment.getAmount());
            }
        }

        System.out.println(DASH);
        BigDecimal balance = BigDecimal.ZERO;

        for (PaymentType paymentType : PaymentType.values()) {
            if (paymentType != PaymentType.DEPOSIT_REFUND) {
                balance = balance.add(paymentService.getRemainingAmount(rental.getId(), paymentType));
            }
        }

        printAmount("BALANCE DUE", balance);
        printAmount("Deposit Refunded", paymentService.getTotalPaid(rental.getId(), PaymentType.DEPOSIT_REFUND));
        System.out.println(LINE);
        System.out.println(center("Thank you for renting with us!"));
        System.out.println(LINE);
    }

    private void printAmount(String label, BigDecimal amount) {
        System.out.printf("%-44s %11s%n", label, amount);
    }

    private String center(String text) {
        int padding = Math.max((LINE.length() - text.length()) / 2, 0);
        return " ".repeat(padding) + text;
    }
}