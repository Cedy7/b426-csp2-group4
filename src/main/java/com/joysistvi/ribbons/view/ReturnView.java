package com.joysistvi.ribbons.view;

import com.joysistvi.ribbons.model.Item;
import com.joysistvi.ribbons.model.Rental;
import com.joysistvi.ribbons.model.RentalItem;
import com.joysistvi.ribbons.model.enums.RentalStatus;
import com.joysistvi.ribbons.model.enums.ReturnCondition;
import com.joysistvi.ribbons.service.ItemService;
import com.joysistvi.ribbons.service.RentalService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class ReturnView {

    private final RentalService rentalService;
    private final ItemService itemService;

    public ReturnView(RentalService rentalService, ItemService itemService) {
        this.rentalService = rentalService;
        this.itemService = itemService;
    }

    public void handleMenu() {
        while (true) {
            ConsoleInput.clearScreen();
            System.out.println("\n=== MANAGE RETURNS ===");
            System.out.println("1. Process Return");
            System.out.println("2. View Overdue Rentals");
            System.out.println("3. View Returned Rentals");
            System.out.println("0. Back");

            int choice = ConsoleInput.readInt("Choose an option: ");
            switch (choice) {
                case 1 -> promptProcessReturn();
                case 2 -> displayOverdueRentals();
                case 3 -> displayReturnedRentals();
                case 0 -> {
                    return;
                }
                default -> System.out.println("Invalid option. Please try again.");
            }

            ConsoleInput.pause();
        }
    }

    public void promptProcessReturn() {
        List<Rental> activeRentals = rentalService.getRentalsByStatus(RentalStatus.ACTIVE);

        System.out.println("\n----- Active Rentals -----");
        printRentals(activeRentals);

        if (activeRentals.isEmpty()) {
            return;
        }

        System.out.println("\n----- Process Return -----");
        int id = ConsoleInput.readInt("Enter rental ID: ");

        Rental rental = rentalService.getRentalById(id);

        if (rental == null || rental.getStatus() != RentalStatus.ACTIVE) {
            System.out.println("Active rental not found.");
            return;
        }

        long daysLate = rentalService.getDaysLate(rental);
        BigDecimal lateFee = rentalService.calculateLateFee(rental);

        System.out.println("\nRental No : " + rental.getRentalNo());
        System.out.println("Customer  : " + rental.getCustomerName());
        System.out.println("Due Date  : " + rental.getDueDate());
        System.out.println("Days Late : " + daysLate + (daysLate > 0 ? " (Late Fee: " + lateFee + ")" : ""));

        List<RentalItem> rentedItems = rentalService.getRentalItems(rental.getId());
        List<RentalItem> returnedItems = new ArrayList<>();

        for (RentalItem rentedItem : rentedItems) {
            Item item = itemService.getItemById(rentedItem.getItemId());

            System.out.println("\nItem: " + rentedItem.getSku() + " - " + rentedItem.getItemName()
                    + " (Replacement Cost: " + item.getReplacementCost() + ")");

            ReturnCondition condition = promptCondition();
            BigDecimal damageFee = BigDecimal.ZERO;

            if (condition == ReturnCondition.DAMAGED) {
                damageFee = readAmount("Enter damage fee: ");

                if (damageFee == null) {
                    return;
                }
            }

            if (condition == ReturnCondition.LOST) {
                damageFee = item.getReplacementCost();
                System.out.println("Lost item will be charged its replacement cost of " + damageFee + ".");
            }

            String notes = "";

            if (condition != ReturnCondition.GOOD) {
                notes = ConsoleInput.readString("Enter notes (optional): ");
            }

            returnedItems.add(new RentalItem(rental.getId(), rentedItem.getItemId(), rentedItem.getUnitPrice(),
                    condition, damageFee, notes));
        }

        BigDecimal damageTotal = BigDecimal.ZERO;

        for (RentalItem returnedItem : returnedItems) {
            damageTotal = damageTotal.add(returnedItem.getDamageFee());
        }

        System.out.println("\n----- Return Summary -----");
        System.out.println("Late Fee     : " + lateFee);
        System.out.println("Damage Total : " + damageTotal);
        System.out.println("Amount Due   : " + lateFee.add(damageTotal));

        String confirm = ConsoleInput.readString("Confirm return? (Y/N): ");

        if (!confirm.trim().equalsIgnoreCase("Y")) {
            System.out.println("Return cancelled.");
            return;
        }

        boolean returned = rentalService.processReturn(rental.getId(), returnedItems);

        if (!returned) {
            System.out.println("Failed to process return.");
            return;
        }

        Rental updated = rentalService.getRentalById(rental.getId());

        System.out.println("\nRental " + updated.getRentalNo() + " is now " + updated.getStatus() + ".");

        if (updated.getLateFee().add(updated.getDamageTotal()).compareTo(BigDecimal.ZERO) > 0) {
            System.out.println("Record the LATE_FEE / DAMAGE_FEE in Manage Payments.");
        }

        System.out.println("Record the DEPOSIT_REFUND in Manage Payments.");
    }

    public void displayOverdueRentals() {
        List<Rental> overdue = new ArrayList<>();

        for (Rental rental : rentalService.getRentalsByStatus(RentalStatus.ACTIVE)) {
            if (rentalService.getDaysLate(rental) > 0) {
                overdue.add(rental);
            }
        }

        System.out.println("\n----- Overdue Rentals -----");
        printRentals(overdue);
    }

    public void displayReturnedRentals() {
        List<Rental> returned = new ArrayList<>();
        returned.addAll(rentalService.getRentalsByStatus(RentalStatus.RETURNED));
        returned.addAll(rentalService.getRentalsByStatus(RentalStatus.RETURNED_LATE));
        returned.addAll(rentalService.getRentalsByStatus(RentalStatus.LOST));

        System.out.println("\n----- Returned Rentals -----");

        if (returned.isEmpty()) {
            System.out.println("No rentals found.");
            return;
        }

        String border = ConsoleInput.border(5, 16, 22, 10, 10, 10, 10, 13);

        System.out.println(border);
        System.out.printf("| %-5s | %-16s | %-22s | %-10s | %-10s | %10s | %10s | %-13s |%n",
                "ID", "Rental No", "Customer", "Due", "Returned", "Late Fee", "Damage", "Status");
        System.out.println(border);

        for (Rental rental : returned) {
            System.out.printf("| %-5d | %-16s | %-22s | %-10s | %-10s | %10s | %10s | %-13s |%n",
                    rental.getId(),
                    rental.getRentalNo(),
                    ConsoleInput.truncate(rental.getCustomerName(), 22),
                    rental.getDueDate(),
                    rental.getReturnDate(),
                    rental.getLateFee(),
                    rental.getDamageTotal(),
                    rental.getStatus());
        }

        System.out.println(border);
    }

    private ReturnCondition promptCondition() {
        while (true) {
            System.out.println("Condition:");
            System.out.println("1. GOOD");
            System.out.println("2. DAMAGED");
            System.out.println("3. LOST");
            int choice = ConsoleInput.readInt("Choose condition: ");

            switch (choice) {
                case 1 -> {
                    return ReturnCondition.GOOD;
                }
                case 2 -> {
                    return ReturnCondition.DAMAGED;
                }
                case 3 -> {
                    return ReturnCondition.LOST;
                }
                default -> System.out.println("Invalid condition. Please try again.");
            }
        }
    }

    private BigDecimal readAmount(String prompt) {
        String input = ConsoleInput.readString(prompt);

        try {
            return new BigDecimal(input.trim()).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            System.out.println("\nValidation Error: Amount must be a valid number (e.g. 500 or 500.50).");
            return null;
        }
    }

    private void printRentals(List<Rental> rentals) {
        if (rentals == null || rentals.isEmpty()) {
            System.out.println("No rentals found.");
            return;
        }

        String border = ConsoleInput.border(5, 16, 22, 10, 10, 9);

        System.out.println(border);
        System.out.printf("| %-5s | %-16s | %-22s | %-10s | %-10s | %9s |%n",
                "ID", "Rental No", "Customer", "Pick-up", "Due", "Days Late");
        System.out.println(border);

        for (Rental rental : rentals) {
            System.out.printf("| %-5d | %-16s | %-22s | %-10s | %-10s | %9d |%n",
                    rental.getId(),
                    rental.getRentalNo(),
                    ConsoleInput.truncate(rental.getCustomerName(), 22),
                    rental.getPickupDate(),
                    rental.getDueDate(),
                    rentalService.getDaysLate(rental));
        }

        System.out.println(border);
    }
}