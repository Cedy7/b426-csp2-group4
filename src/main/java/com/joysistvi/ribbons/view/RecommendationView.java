package com.joysistvi.ribbons.view;

import com.joysistvi.ribbons.model.Event;
import com.joysistvi.ribbons.model.Item;
import com.joysistvi.ribbons.model.enums.Gender;
import com.joysistvi.ribbons.service.EventService;
import com.joysistvi.ribbons.service.RecommendationService;

import java.util.List;

public class RecommendationView {

    private final RecommendationService recommendationService;
    private final EventService eventService;

    public RecommendationView(RecommendationService recommendationService, EventService eventService) {
        this.recommendationService = recommendationService;
        this.eventService = eventService;
    }

    public void handleMenu() {
        ConsoleInput.clearScreen();
        System.out.println("\n=== ITEM RECOMMENDATIONS ===");

        List<Event> events = eventService.getAllActiveEvents();

        if (events.isEmpty()) {
            System.out.println("No events found. Please add an event first.");
            ConsoleInput.pause();
            return;
        }

        String border = ConsoleInput.border(5, 30);

        System.out.println(border);
        System.out.printf("| %-5s | %-30s |%n", "ID", "Event");
        System.out.println(border);

        for (Event event : events) {
            System.out.printf("| %-5d | %-30s |%n", event.getId(), ConsoleInput.truncate(event.getName(), 30));
        }

        System.out.println(border);

        int eventId = ConsoleInput.readInt("Enter event ID: ");
        Gender gender = promptGender();

        List<Item> items = recommendationService.getRecommendedItems(eventId, gender);

        System.out.println("\n----- Recommended Available Items -----");
        printItems(items);
        ConsoleInput.pause();
    }

    private Gender promptGender() {
        while (true) {
            System.out.println("Gender:");
            System.out.println("1. MALE");
            System.out.println("2. FEMALE");
            int choice = ConsoleInput.readInt("Choose gender: ");

            switch (choice) {
                case 1 -> {
                    return Gender.MALE;
                }
                case 2 -> {
                    return Gender.FEMALE;
                }
                default -> System.out.println("Invalid gender. Please try again.");
            }
        }
    }

    private void printItems(List<Item> items) {
        if (items == null || items.isEmpty()) {
            System.out.println("No available items found.");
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
}