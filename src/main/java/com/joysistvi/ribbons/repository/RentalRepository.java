package com.joysistvi.ribbons.repository;

import com.joysistvi.ribbons.model.Rental;
import com.joysistvi.ribbons.model.RentalItem;
import com.joysistvi.ribbons.model.enums.RentalStatus;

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
}