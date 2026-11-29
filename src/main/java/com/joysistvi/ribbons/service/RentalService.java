package com.joysistvi.ribbons.service;

import com.joysistvi.ribbons.model.Item;
import com.joysistvi.ribbons.model.Rental;
import com.joysistvi.ribbons.model.RentalItem;
import com.joysistvi.ribbons.model.enums.RentalStatus;

import java.time.LocalDate;
import java.util.List;
import java.math.BigDecimal;

public interface RentalService {

    List<Rental> getAllRentals();

    List<Rental> getRentalsByStatus(RentalStatus status);

    Rental getRentalById(int id);

    List<RentalItem> getRentalItems(int rentalId);

    List<Item> getAvailableItems();

    Rental createRental(int customerId, int eventId, int processedBy, LocalDate eventDate,
                        LocalDate pickupDate, LocalDate dueDate, List<String> skus);

    boolean processPickup(int id);

    boolean cancelRental(int id);

    List<Rental> searchRentals(String keyword);

    long getDaysLate(Rental rental);

    BigDecimal calculateLateFee(Rental rental);

    boolean processReturn(int id, List<RentalItem> returnedItems);
}