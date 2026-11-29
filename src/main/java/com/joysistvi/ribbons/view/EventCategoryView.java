package com.joysistvi.ribbons.view;

import com.joysistvi.ribbons.model.Category;
import com.joysistvi.ribbons.model.Event;
import com.joysistvi.ribbons.model.EventCategory;
import com.joysistvi.ribbons.model.enums.Gender;
import com.joysistvi.ribbons.service.CategoryService;
import com.joysistvi.ribbons.service.EventCategoryService;
import com.joysistvi.ribbons.service.EventService;

import java.util.List;

public class EventCategoryView {

    private final EventCategoryService eventCategoryService;
    private final EventService eventService;
    private final CategoryService categoryService;

    public EventCategoryView(EventCategoryService eventCategoryService, EventService eventService,
                             CategoryService categoryService) {
        this.eventCategoryService = eventCategoryService;
        this.eventService = eventService;
        this.categoryService = categoryService;
    }

    public void handleMenu() {
        while (true) {
            ConsoleInput.clearScreen();
            System.out.println("\n=== MANAGE EVENT CATEGORIES ===");
            System.out.println("1. View All Event Categories");
            System.out.println("2. View Categories by Event");
            System.out.println("3. Add Category to Event");
            System.out.println("4. Remove Category from Event");
            System.out.println("0. Back");

            int choice = ConsoleInput.readInt("Choose an option: ");
            switch (choice) {
                case 1 -> displayAllEventCategories();
                case 2 -> promptCategoriesByEvent();
                case 3 -> promptAddEventCategory();
                case 4 -> promptRemoveEventCategory();
                case 0 -> {
                    return;
                }
                default -> System.out.println("Invalid option. Please try again.");
            }

            ConsoleInput.pause();
        }
    }

    public void displayAllEventCategories() {
        List<EventCategory> eventCategories = eventCategoryService.getAllEventCategories();

        System.out.println("\n----- Event Categories -----");
        printEventCategories(eventCategories, false);
    }

    public void promptCategoriesByEvent() {
        System.out.println("\n----- View Categories by Event -----");
        int eventId = promptEventId();

        if (eventId == -1) {
            return;
        }

        List<EventCategory> eventCategories = eventCategoryService.getCategoriesByEvent(eventId);

        System.out.println("\n----- Categories -----");
        printEventCategories(eventCategories, false);
    }

    public void promptAddEventCategory() {
        System.out.println("\n----- Add Category to Event -----");
        int eventId = promptEventId();

        if (eventId == -1) {
            return;
        }

        List<Category> categories = categoryService.getAllActiveCategories();

        if (categories.isEmpty()) {
            System.out.println("No categories found. Please add a category first.");
            return;
        }

        printCategories(categories);
        int categoryId = ConsoleInput.readInt("Enter category ID: ");
        Gender gender = promptGender();

        boolean added = eventCategoryService.addEventCategory(eventId, categoryId, gender);

        if (added) {
            System.out.println("\nCategory added to event successfully!");
        } else {
            System.out.println("Failed to add category to event.");
        }
    }

    public void promptRemoveEventCategory() {
        System.out.println("\n----- Remove Category from Event -----");
        int eventId = promptEventId();

        if (eventId == -1) {
            return;
        }

        List<EventCategory> eventCategories = eventCategoryService.getCategoriesByEvent(eventId);

        if (eventCategories.isEmpty()) {
            System.out.println("No categories linked to this event.");
            return;
        }

        printEventCategories(eventCategories, true);
        int row = ConsoleInput.readInt("Enter row number to remove: ");

        if (row < 1 || row > eventCategories.size()) {
            System.out.println("Invalid row number.");
            return;
        }

        EventCategory selected = eventCategories.get(row - 1);
        String confirm = ConsoleInput.readString("Remove " + selected.getCategoryName() + " (" + selected.getGender()
                + ") from " + selected.getEventName() + "? (Y/N): ");

        if (!confirm.trim().equalsIgnoreCase("Y")) {
            System.out.println("Remove cancelled.");
            return;
        }

        boolean removed = eventCategoryService.removeEventCategory(selected.getEventId(), selected.getCategoryId(),
                selected.getGender());

        if (removed) {
            System.out.println("\nCategory removed from event successfully!");
        } else {
            System.out.println("Failed to remove category from event.");
        }
    }

    private int promptEventId() {
        List<Event> events = eventService.getAllActiveEvents();

        if (events.isEmpty()) {
            System.out.println("No events found. Please add an event first.");
            return -1;
        }

        printEvents(events);
        return ConsoleInput.readInt("Enter event ID: ");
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

    private void printCategories(List<Category> categories) {
        String border = ConsoleInput.border(5, 5, 25);

        System.out.println(border);
        System.out.printf("| %-5s | %-5s | %-25s |%n", "ID", "Code", "Category");
        System.out.println(border);

        for (Category category : categories) {
            System.out.printf("| %-5d | %-5s | %-25s |%n",
                    category.getId(),
                    category.getCode(),
                    ConsoleInput.truncate(category.getName(), 25));
        }

        System.out.println(border);
    }

    private void printEventCategories(List<EventCategory> eventCategories, boolean showRowNumbers) {
        if (eventCategories == null || eventCategories.isEmpty()) {
            System.out.println("No event categories found.");
            return;
        }

        String border = ConsoleInput.border(5, 30, 25, 7);

        System.out.println(border);
        System.out.printf("| %-5s | %-30s | %-25s | %-7s |%n", showRowNumbers ? "Row" : "#", "Event", "Category", "Gender");
        System.out.println(border);

        for (int i = 0; i < eventCategories.size(); i++) {
            EventCategory eventCategory = eventCategories.get(i);
            System.out.printf("| %-5d | %-30s | %-25s | %-7s |%n",
                    i + 1,
                    ConsoleInput.truncate(eventCategory.getEventName(), 30),
                    ConsoleInput.truncate(eventCategory.getCategoryName(), 25),
                    eventCategory.getGender());
        }

        System.out.println(border);
    }
}