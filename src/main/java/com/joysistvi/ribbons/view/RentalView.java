package com.joysistvi.ribbons.view;

import com.joysistvi.ribbons.model.Customer;
import com.joysistvi.ribbons.model.Event;
import com.joysistvi.ribbons.model.Item;
import com.joysistvi.ribbons.model.Rental;
import com.joysistvi.ribbons.model.RentalItem;
import com.joysistvi.ribbons.model.User;
import com.joysistvi.ribbons.model.enums.RentalStatus;
import com.joysistvi.ribbons.service.CustomerService;
import com.joysistvi.ribbons.service.EventService;
import com.joysistvi.ribbons.service.RentalService;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class RentalView {

    private final RentalService rentalService;
    private final CustomerService customerService;
    private final EventService eventService;

    public RentalView(RentalService rentalService, CustomerService customerService, EventService eventService) {
        this.rentalService = rentalService;
        this.customerService = customerService;
        this.eventService = eventService;
    }

    public void handleMenu(User currentUser) {
        while (true) {
            ConsoleInput.clearScreen();
            System.out.println("\n=== MANAGE RENTALS ===");
            System.out.println("1. View All Rentals");
            System.out.println("2. Create Rental");
            System.out.println("3. View Rental Details");
            System.out.println("4. Check Available Items");
            System.out.println("5. Process Pick-up");
            System.out.println("6. Cancel Rental");
            System.out.println("7. Search Rentals");
            System.out.println("8. View Rentals by Status");
            System.out.println("0. Back");

            int choice = ConsoleInput.readInt("Choose an option: ");
            switch (choice) {
                case 1 -> displayAllRentals();
                case 2 -> promptCreateRental(currentUser);
                case 3 -> promptRentalDetails();
                case 4 -> displayAvailableItems();
                case 5 -> promptProcessPickup();
                case 6 -> promptCancelRental();
                case 7 -> promptSearchRentals();
                case 8 -> promptRentalsByStatus();
                case 0 -> {
                    return;
                }
                default -> System.out.println("Invalid option. Please try again.");
            }

            ConsoleInput.pause();
        }
    }

    public void displayAllRentals() {
        List<Rental> rentals = rentalService.getAllRentals();

        System.out.println("\n----- Rentals -----");
        printRentals(rentals);
    }

    public void promptCreateRental(User currentUser) {
        System.out.println("\n----- Create Rental -----");

        List<Customer> customers = customerService.getAllActiveCustomers();

        if (customers.isEmpty()) {
            System.out.println("No customers found. Please add a customer first.");
            return;
        }

        List<Event> events = eventService.getAllActiveEvents();

        if (events.isEmpty()) {
            System.out.println("No events found. Please add an event first.");
            return;
        }

        List<Item> availableItems = rentalService.getAvailableItems();

        if (availableItems.isEmpty()) {
            System.out.println("No available items to rent.");
            return;
        }

        int processedBy;

        if (currentUser != null) {
            processedBy = currentUser.getId();
        } else {
            processedBy = ConsoleInput.readInt("Enter staff user ID: ");
        }

        printCustomers(customers);
        int customerId = ConsoleInput.readInt("Enter customer ID: ");

        printEvents(events);
        int eventId = ConsoleInput.readInt("Enter event ID: ");

        System.out.println("Note: Use the format YYYY-MM-DD (e.g. 2026-12-15).");
        LocalDate pickupDate = readDate("Enter pick-up date: ");

        if (pickupDate == null) {
            return;
        }

        LocalDate eventDate = readDate("Enter event date: ");

        if (eventDate == null) {
            return;
        }

        LocalDate dueDate = readDate("Enter due date: ");

        if (dueDate == null) {
            return;
        }

        System.out.println("\n----- Available Items -----");
        printItems(availableItems);

        List<String> skus = new ArrayList<>();
        System.out.println("Note: Enter one SKU at a time. Press Enter without typing anything when done.");

        while (true) {
            String sku = ConsoleInput.readString("Enter item SKU: ");

            if (sku.trim().isEmpty()) {
                break;
            }

            skus.add(sku.trim().toUpperCase());
        }

        Rental rental = rentalService.createRental(customerId, eventId, processedBy, eventDate, pickupDate, dueDate, skus);

        if (rental == null) {
            System.out.println("Failed to create rental.");
            return;
        }

        System.out.println("\nRental created successfully!");
        System.out.println("Rental No: " + rental.getRentalNo());
        System.out.println("Items: " + String.join(", ", skus));
        System.out.println("Subtotal: " + rental.getSubtotal());
        System.out.println("Deposit: " + rental.getDepositAmount());
    }

    public void promptRentalDetails() {
        displayAllRentals();
        System.out.println("\n----- Rental Details -----");
        int id = ConsoleInput.readInt("Enter rental ID: ");

        Rental rental = rentalService.getRentalById(id);

        if (rental == null) {
            System.out.println("Rental not found.");
            return;
        }

        System.out.println("\nRental No    : " + rental.getRentalNo());
        System.out.println("Customer     : " + rental.getCustomerName());
        System.out.println("Event        : " + rental.getEventName());
        System.out.println("Processed By : " + rental.getProcessedByUsername());
        System.out.println("Pick-up Date : " + rental.getPickupDate());
        System.out.println("Event Date   : " + rental.getEventDate());
        System.out.println("Due Date     : " + rental.getDueDate());
        System.out.println("Return Date  : " + (rental.getReturnDate() == null ? "none" : rental.getReturnDate()));
        System.out.println("Status       : " + rental.getStatus());
        System.out.println("Subtotal     : " + rental.getSubtotal());
        System.out.println("Deposit      : " + rental.getDepositAmount());
        System.out.println("Late Fee     : " + rental.getLateFee());
        System.out.println("Damage Total : " + rental.getDamageTotal());
        System.out.println("Total Amount : " + rental.getTotalAmount());

        List<RentalItem> rentalItems = rentalService.getRentalItems(rental.getId());

        System.out.println("\n----- Rented Items -----");
        printRentalItems(rentalItems);
    }

    public void displayAvailableItems() {
        List<Item> items = rentalService.getAvailableItems();

        System.out.println("\n----- Available Items -----");
        printItems(items);
    }

    public void promptProcessPickup() {
        List<Rental> reserved = rentalService.getRentalsByStatus(RentalStatus.RESERVED);

        System.out.println("\n----- Reserved Rentals -----");
        printRentals(reserved);

        if (reserved.isEmpty()) {
            return;
        }

        System.out.println("\n----- Process Pick-up -----");
        int id = ConsoleInput.readInt("Enter rental ID: ");

        boolean pickedUp = rentalService.processPickup(id);

        if (pickedUp) {
            System.out.println("\nRental ID " + id + " is now ACTIVE. Items are marked as RENTED.");
        } else {
            System.out.println("Failed to process pick-up.");
        }
    }

    public void promptCancelRental() {
        List<Rental> reserved = rentalService.getRentalsByStatus(RentalStatus.RESERVED);

        System.out.println("\n----- Reserved Rentals -----");
        printRentals(reserved);

        if (reserved.isEmpty()) {
            return;
        }

        System.out.println("\n----- Cancel Rental -----");
        int id = ConsoleInput.readInt("Enter rental ID to cancel: ");
        String confirm = ConsoleInput.readString("Are you sure? (Y/N): ");

        if (!confirm.trim().equalsIgnoreCase("Y")) {
            System.out.println("Cancel aborted.");
            return;
        }

        boolean cancelled = rentalService.cancelRental(id);

        if (cancelled) {
            System.out.println("\nRental ID " + id + " cancelled. Items are AVAILABLE again.");
        } else {
            System.out.println("Failed to cancel rental.");
        }
    }

    public void promptSearchRentals() {
        System.out.println("\n----- Search Rentals -----");
        String keyword = ConsoleInput.readString("Enter rental no, customer name, or phone: ");

        if (keyword == null || keyword.trim().isEmpty()) {
            rentalService.searchRentals(keyword);
            return;
        }

        List<Rental> rentals = rentalService.searchRentals(keyword);

        System.out.println("\n----- Search Rentals (Keyword: '" + keyword.trim() + "') -----");
        printRentals(rentals);
    }

    public void promptRentalsByStatus() {
        System.out.println("\n----- View Rentals by Status -----");
        RentalStatus[] statuses = RentalStatus.values();

        for (int i = 0; i < statuses.length; i++) {
            System.out.println((i + 1) + ". " + statuses[i]);
        }

        int choice = ConsoleInput.readInt("Choose status: ");

        if (choice < 1 || choice > statuses.length) {
            System.out.println("Invalid status.");
            return;
        }

        RentalStatus status = statuses[choice - 1];
        List<Rental> rentals = rentalService.getRentalsByStatus(status);

        System.out.println("\n----- Rentals (" + status + ") -----");
        printRentals(rentals);
    }

    private LocalDate readDate(String prompt) {
        String input = ConsoleInput.readString(prompt);

        try {
            return LocalDate.parse(input.trim());
        } catch (DateTimeParseException e) {
            System.out.println("\nValidation Error: Date must be in the format YYYY-MM-DD.");
            return null;
        }
    }

    private void printCustomers(List<Customer> customers) {
        String border = ConsoleInput.border(5, 25, 11);

        System.out.println(border);
        System.out.printf("| %-5s | %-25s | %-11s |%n", "ID", "Name", "Phone");
        System.out.println(border);

        for (Customer customer : customers) {
            System.out.printf("| %-5d | %-25s | %-11s |%n",
                    customer.getId(),
                    ConsoleInput.truncate(customer.getFullName(), 25),
                    customer.getPhoneNumber());
        }

        System.out.println(border);
    }

    private void printEvents(List<Event> events) {
        String border = ConsoleInput.border(5, 30);

        System.out.println(border);
        System.out.printf("| %-5s | %-30s |%n", "ID", "Event");
        System.out.println(border);

        for (Event event : events) {
            System.out.printf("| %-5d | %-30s |%n", event.getId(), ConsoleInput.truncate(event.getName(), 30));
        }

        System.out.println(border);
    }

    private void printItems(List<Item> items) {
        if (items == null || items.isEmpty()) {
            System.out.println("No items found.");
            return;
        }

        String border = ConsoleInput.border(10, 25, 18, 5, 12, 10);

        System.out.println(border);
        System.out.printf("| %-10s | %-25s | %-18s | %-5s | %-12s | %10s |%n",
                "SKU", "Name", "Category", "Size", "Color", "Price");
        System.out.println(border);

        for (Item item : items) {
            System.out.printf("| %-10s | %-25s | %-18s | %-5s | %-12s | %10s |%n",
                    item.getSku(),
                    ConsoleInput.truncate(item.getName(), 25),
                    ConsoleInput.truncate(item.getCategoryName(), 18),
                    item.getSizeCode(),
                    ConsoleInput.truncate(item.getColor(), 12),
                    item.getRentalPrice());
        }

        System.out.println(border);
    }

    private void printRentals(List<Rental> rentals) {
        if (rentals == null || rentals.isEmpty()) {
            System.out.println("No rentals found.");
            return;
        }

        String border = ConsoleInput.border(5, 16, 22, 18, 10, 10, 10, 13);

        System.out.println(border);
        System.out.printf("| %-5s | %-16s | %-22s | %-18s | %-10s | %-10s | %10s | %-13s |%n",
                "ID", "Rental No", "Customer", "Event", "Pick-up", "Due", "Subtotal", "Status");
        System.out.println(border);

        for (Rental rental : rentals) {
            System.out.printf("| %-5d | %-16s | %-22s | %-18s | %-10s | %-10s | %10s | %-13s |%n",
                    rental.getId(),
                    rental.getRentalNo(),
                    ConsoleInput.truncate(rental.getCustomerName(), 22),
                    ConsoleInput.truncate(rental.getEventName(), 18),
                    rental.getPickupDate(),
                    rental.getDueDate(),
                    rental.getSubtotal(),
                    rental.getStatus());
        }

        System.out.println(border);
    }

    private void printRentalItems(List<RentalItem> rentalItems) {
        if (rentalItems == null || rentalItems.isEmpty()) {
            System.out.println("No items found.");
            return;
        }

        String border = ConsoleInput.border(10, 25, 10, 10, 10);

        System.out.println(border);
        System.out.printf("| %-10s | %-25s | %10s | %-10s | %10s |%n",
                "SKU", "Name", "Price", "Condition", "Damage Fee");
        System.out.println(border);

        for (RentalItem rentalItem : rentalItems) {
            System.out.printf("| %-10s | %-25s | %10s | %-10s | %10s |%n",
                    rentalItem.getSku(),
                    ConsoleInput.truncate(rentalItem.getItemName(), 25),
                    rentalItem.getUnitPrice(),
                    rentalItem.getReturnCondition() == null ? "-" : rentalItem.getReturnCondition(),
                    rentalItem.getDamageFee());
        }

        System.out.println(border);
    }
}