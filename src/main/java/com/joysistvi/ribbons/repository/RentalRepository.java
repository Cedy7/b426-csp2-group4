package com.joysistvi.ribbons.repository;

import com.joysistvi.ribbons.model.Rental;
import com.joysistvi.ribbons.model.RentalItem;
import com.joysistvi.ribbons.model.enums.RentalStatus;
import com.joysistvi.ribbons.model.enums.ItemStatus;
import java.util.Map;

import java.util.List;

public interface RentalRepository {

    List<Rental> findAll();

    List<Rental> findByStatus(RentalStatus status);

    Rental findById(int id);

    String findLastRentalNoByPrefix(String prefix);

    List<RentalItem> findItemsByRentalId(int rentalId);

    boolean save(Rental rental, List<RentalItem> rentalItems);

    boolean markAsPickedUp(int id);

    boolean cancelById(int id);

    List<Rental> searchByKeyword(String keyword);

    boolean processReturn(Rental rental, List<RentalItem> returnedItems, Map<Integer, ItemStatus> itemStatuses);
}