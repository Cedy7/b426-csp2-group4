package com.joysistvi.ribbons.repository;

import com.joysistvi.ribbons.model.EventCategory;
import com.joysistvi.ribbons.model.enums.Gender;

import java.util.List;

public interface EventCategoryRepository {

    List<EventCategory> findAll();

    List<EventCategory> findByEventId(int eventId);

    boolean exists(int eventId, int categoryId, Gender gender);

    boolean save(EventCategory eventCategory);

    boolean delete(int eventId, int categoryId, Gender gender);
}