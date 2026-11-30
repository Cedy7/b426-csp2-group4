package com.joysistvi.ribbons.service;

import com.joysistvi.ribbons.model.Item;
import com.joysistvi.ribbons.model.enums.Gender;

import java.util.List;

public interface RecommendationService {

    List<Item> getRecommendedItems(int eventId, Gender gender);
}