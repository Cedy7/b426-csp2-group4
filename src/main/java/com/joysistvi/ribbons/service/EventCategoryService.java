package com.joysistvi.ribbons.service;

import com.joysistvi.ribbons.model.EventCategory;
import com.joysistvi.ribbons.model.enums.Gender;

import java.util.List;

public interface EventCategoryService {

    List<EventCategory> getAllEventCategories();

    List<EventCategory> getCategoriesByEvent(int eventId);

    boolean addEventCategory(int eventId, int categoryId, Gender gender);

    boolean removeEventCategory(int eventId, int categoryId, Gender gender);
}