package com.joysistvi.ribbons.service;

import com.joysistvi.ribbons.model.Event;
import com.joysistvi.ribbons.model.EventCategory;
import com.joysistvi.ribbons.model.Item;
import com.joysistvi.ribbons.model.enums.Gender;
import com.joysistvi.ribbons.model.enums.ItemStatus;
import com.joysistvi.ribbons.repository.EventCategoryRepository;
import com.joysistvi.ribbons.repository.EventRepository;
import com.joysistvi.ribbons.repository.ItemRepository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RecommendationServiceImpl implements RecommendationService {

    private final EventCategoryRepository eventCategoryRepository;
    private final EventRepository eventRepository;
    private final ItemRepository itemRepository;

    public RecommendationServiceImpl(EventCategoryRepository eventCategoryRepository, EventRepository eventRepository,
                                     ItemRepository itemRepository) {
        this.eventCategoryRepository = eventCategoryRepository;
        this.eventRepository = eventRepository;
        this.itemRepository = itemRepository;
    }

    @Override
    public List<Item> getRecommendedItems(int eventId, Gender gender) {
        List<Item> recommended = new ArrayList<>();
        Event event = eventRepository.findById(eventId);

        if (event == null || event.isArchived()) {
            System.out.println("\nValidation Error: Event not found.");
            return recommended;
        }

        if (gender != Gender.MALE && gender != Gender.FEMALE) {
            System.out.println("\nValidation Error: Gender must be MALE or FEMALE.");
            return recommended;
        }

        Set<Integer> categoryIds = new HashSet<>();

        for (EventCategory eventCategory : eventCategoryRepository.findByEventId(eventId)) {
            if (eventCategory.getGender() == gender) {
                categoryIds.add(eventCategory.getCategoryId());
            }
        }

        if (categoryIds.isEmpty()) {
            System.out.println("\nNo categories are linked to " + event.getName() + " for " + gender + ".");
            return recommended;
        }

        for (Item item : itemRepository.findByStatus(ItemStatus.AVAILABLE)) {
            boolean genderMatches = item.getGender() == gender || item.getGender() == Gender.UNISEX;

            if (categoryIds.contains(item.getCategoryId()) && genderMatches) {
                recommended.add(item);
            }
        }

        return recommended;
    }
}