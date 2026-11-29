package com.joysistvi.ribbons.service;

import com.joysistvi.ribbons.model.Category;
import com.joysistvi.ribbons.model.Event;
import com.joysistvi.ribbons.model.EventCategory;
import com.joysistvi.ribbons.model.enums.Gender;
import com.joysistvi.ribbons.repository.CategoryRepository;
import com.joysistvi.ribbons.repository.EventCategoryRepository;
import com.joysistvi.ribbons.repository.EventRepository;

import java.util.ArrayList;
import java.util.List;

public class EventCategoryServiceImpl implements EventCategoryService {

    private final EventCategoryRepository eventCategoryRepository;
    private final EventRepository eventRepository;
    private final CategoryRepository categoryRepository;

    public EventCategoryServiceImpl(EventCategoryRepository eventCategoryRepository, EventRepository eventRepository,
                                    CategoryRepository categoryRepository) {
        this.eventCategoryRepository = eventCategoryRepository;
        this.eventRepository = eventRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public List<EventCategory> getAllEventCategories() {
        return eventCategoryRepository.findAll();
    }

    @Override
    public List<EventCategory> getCategoriesByEvent(int eventId) {
        Event event = eventRepository.findById(eventId);

        if (event == null) {
            System.out.println("\nValidation Error: Event not found.");
            return new ArrayList<>();
        }

        return eventCategoryRepository.findByEventId(eventId);
    }

    @Override
    public boolean addEventCategory(int eventId, int categoryId, Gender gender) {
        Event event = eventRepository.findById(eventId);

        if (event == null || event.isArchived()) {
            System.out.println("\nValidation Error: Event not found.");
            return false;
        }

        Category category = categoryRepository.findById(categoryId);

        if (category == null || category.isArchived()) {
            System.out.println("\nValidation Error: Category not found.");
            return false;
        }

        if (gender != Gender.MALE && gender != Gender.FEMALE) {
            System.out.println("\nValidation Error: Gender must be MALE or FEMALE.");
            return false;
        }

        if (eventCategoryRepository.exists(eventId, categoryId, gender)) {
            System.out.println("\nValidation Error: " + category.getName() + " (" + gender + ") is already linked to "
                    + event.getName() + ".");
            return false;
        }

        return eventCategoryRepository.save(new EventCategory(eventId, categoryId, gender));
    }

    @Override
    public boolean removeEventCategory(int eventId, int categoryId, Gender gender) {
        if (gender == null) {
            System.out.println("\nValidation Error: Gender is required.");
            return false;
        }

        if (!eventCategoryRepository.exists(eventId, categoryId, gender)) {
            System.out.println("\nValidation Error: Link not found.");
            return false;
        }

        return eventCategoryRepository.delete(eventId, categoryId, gender);
    }
}