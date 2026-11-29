package com.joysistvi.ribbons.service;

import com.joysistvi.ribbons.model.Customer;
import com.joysistvi.ribbons.model.Event;
import com.joysistvi.ribbons.model.Item;
import com.joysistvi.ribbons.model.Rental;
import com.joysistvi.ribbons.model.RentalItem;
import com.joysistvi.ribbons.model.User;
import com.joysistvi.ribbons.model.enums.ItemStatus;
import com.joysistvi.ribbons.model.enums.PaymentType;
import com.joysistvi.ribbons.model.enums.RentalStatus;
import com.joysistvi.ribbons.repository.CustomerRepository;
import com.joysistvi.ribbons.repository.EventRepository;
import com.joysistvi.ribbons.repository.ItemRepository;
import com.joysistvi.ribbons.repository.PaymentRepository;
import com.joysistvi.ribbons.repository.RentalRepository;
import com.joysistvi.ribbons.repository.UserRepository;
import com.joysistvi.ribbons.model.enums.ReturnCondition;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

public class RentalServiceImpl implements RentalService {

    private static final BigDecimal DEPOSIT_RATE = new BigDecimal("0.50");
    private static final BigDecimal LATE_FEE_PER_DAY = new BigDecimal("200.00");

    private final RentalRepository rentalRepository;
    private final CustomerRepository customerRepository;
    private final EventRepository eventRepository;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;

    public RentalServiceImpl(RentalRepository rentalRepository, CustomerRepository customerRepository,
                             EventRepository eventRepository, ItemRepository itemRepository,
                             UserRepository userRepository, PaymentRepository paymentRepository) {
        this.rentalRepository = rentalRepository;
        this.customerRepository = customerRepository;
        this.eventRepository = eventRepository;
        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
        this.paymentRepository = paymentRepository;
    }

    @Override
    public List<Rental> getAllRentals() {
        return rentalRepository.findAll();
    }

    @Override
    public List<Rental> getRentalsByStatus(RentalStatus status) {
        if (status == null) {
            System.out.println("\nValidation Error: Status is required.");
            return new ArrayList<>();
        }

        return rentalRepository.findByStatus(status);
    }

    @Override
    public Rental getRentalById(int id) {
        if (id <= 0) {
            System.out.println("\nValidation Error: ID must be greater than 0.");
            return null;
        }

        return rentalRepository.findById(id);
    }

    @Override
    public List<RentalItem> getRentalItems(int rentalId) {
        return rentalRepository.findItemsByRentalId(rentalId);
    }

    @Override
    public List<Item> getAvailableItems() {
        return itemRepository.findByStatus(ItemStatus.AVAILABLE);
    }

    @Override
    public Rental createRental(int customerId, int eventId, int processedBy, LocalDate eventDate,
                               LocalDate pickupDate, LocalDate dueDate, List<String> skus) {
        Customer customer = customerRepository.findById(customerId);

        if (customer == null || customer.isArchived()) {
            System.out.println("\nValidation Error: Customer not found.");
            return null;
        }

        Event event = eventRepository.findById(eventId);

        if (event == null || event.isArchived()) {
            System.out.println("\nValidation Error: Event not found.");
            return null;
        }

        User user = userRepository.findById(processedBy);

        if (user == null || user.isArchived()) {
            System.out.println("\nValidation Error: Staff user not found.");
            return null;
        }

        if (!isValidDates(eventDate, pickupDate, dueDate)) {
            return null;
        }

        if (skus == null || skus.isEmpty()) {
            System.out.println("\nValidation Error: Add at least one item.");
            return null;
        }

        List<RentalItem> rentalItems = new ArrayList<>();
        Set<Integer> addedIds = new HashSet<>();
        BigDecimal subtotal = BigDecimal.ZERO;

        for (String sku : skus) {
            Item item = itemRepository.findBySku(sku.trim().toUpperCase());

            if (item == null || item.isArchived()) {
                System.out.println("\nValidation Error: Item " + sku + " not found.");
                return null;
            }

            if (item.getStatus() != ItemStatus.AVAILABLE) {
                System.out.println("\nValidation Error: Item " + item.getSku() + " is " + item.getStatus() + ".");
                return null;
            }

            if (!addedIds.add(item.getId())) {
                System.out.println("\nValidation Error: Item " + item.getSku() + " was added more than once.");
                return null;
            }

            rentalItems.add(new RentalItem(0, item.getId(), item.getRentalPrice()));
            subtotal = subtotal.add(item.getRentalPrice());
        }

        BigDecimal depositAmount = subtotal.multiply(DEPOSIT_RATE).setScale(2, RoundingMode.HALF_UP);

        Rental rental = new Rental(customerId, eventId, processedBy, eventDate, pickupDate, dueDate);
        rental.setRentalNo(generateRentalNo());
        rental.setSubtotal(subtotal);
        rental.setDepositAmount(depositAmount);
        rental.setTotalAmount(subtotal);

        if (!rentalRepository.save(rental, rentalItems)) {
            return null;
        }

        return rental;
    }

    @Override
    public boolean processPickup(int id) {
        Rental rental = findReservedRental(id);

        if (rental == null) {
            return false;
        }

        if (LocalDate.now().isBefore(rental.getPickupDate())) {
            System.out.println("\nValidation Error: Pick-up is only allowed on or after " + rental.getPickupDate() + ".");
            return false;
        }

        BigDecimal depositPaid = paymentRepository.getTotalByType(id, PaymentType.DEPOSIT);

        if (depositPaid.compareTo(rental.getDepositAmount()) < 0) {
            System.out.println("\nValidation Error: Deposit is not fully paid. Paid " + depositPaid + " of "
                    + rental.getDepositAmount() + ".");
            return false;
        }

        BigDecimal rentalFeePaid = paymentRepository.getTotalByType(id, PaymentType.RENTAL_FEE);

        if (rentalFeePaid.compareTo(rental.getSubtotal()) < 0) {
            System.out.println("\nValidation Error: Rental fee is not fully paid. Paid " + rentalFeePaid + " of "
                    + rental.getSubtotal() + ".");
            return false;
        }

        return rentalRepository.markAsPickedUp(id);
    }

    @Override
    public boolean cancelRental(int id) {
        Rental rental = findReservedRental(id);

        if (rental == null) {
            return false;
        }

        return rentalRepository.cancelById(id);
    }

    @Override
    public List<Rental> searchRentals(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("\nValidation Error: Search keyword is required.");
            return new ArrayList<>();
        }

        return rentalRepository.searchByKeyword(keyword.trim());
    }

    private boolean isValidDates(LocalDate eventDate, LocalDate pickupDate, LocalDate dueDate) {
        if (eventDate == null || pickupDate == null || dueDate == null) {
            System.out.println("\nValidation Error: Event date, pick-up date, and due date are required.");
            return false;
        }

        if (pickupDate.isBefore(LocalDate.now())) {
            System.out.println("\nValidation Error: Pick-up date cannot be in the past.");
            return false;
        }

        if (dueDate.isBefore(pickupDate)) {
            System.out.println("\nValidation Error: Due date cannot be before the pick-up date.");
            return false;
        }

        if (eventDate.isBefore(pickupDate) || eventDate.isAfter(dueDate)) {
            System.out.println("\nValidation Error: Event date must be between the pick-up date and the due date.");
            return false;
        }

        return true;
    }

    private Rental findReservedRental(int id) {
        if (id <= 0) {
            System.out.println("\nValidation Error: ID must be greater than 0.");
            return null;
        }

        Rental rental = rentalRepository.findById(id);

        if (rental == null) {
            System.out.println("\nValidation Error: Rental not found.");
            return null;
        }

        if (rental.getStatus() != RentalStatus.RESERVED) {
            System.out.println("\nValidation Error: Rental is already " + rental.getStatus() + ".");
            return null;
        }

        return rental;
    }

    private String generateRentalNo() {
        String prefix = "RNT-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-";
        String lastRentalNo = rentalRepository.findLastRentalNoByPrefix(prefix);
        int nextNumber = 1;

        if (lastRentalNo != null) {
            try {
                nextNumber = Integer.parseInt(lastRentalNo.substring(prefix.length())) + 1;
            } catch (NumberFormatException e) {
                nextNumber = 1;
            }
        }

        return prefix + String.format("%03d", nextNumber);
    }

    @Override
    public long getDaysLate(Rental rental) {
        long daysLate = ChronoUnit.DAYS.between(rental.getDueDate(), LocalDate.now());
        return Math.max(daysLate, 0);
    }

    @Override
    public BigDecimal calculateLateFee(Rental rental) {
        return LATE_FEE_PER_DAY.multiply(BigDecimal.valueOf(getDaysLate(rental))).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public boolean processReturn(int id, List<RentalItem> returnedItems) {
        if (id <= 0) {
            System.out.println("\nValidation Error: ID must be greater than 0.");
            return false;
        }

        Rental rental = rentalRepository.findById(id);

        if (rental == null) {
            System.out.println("\nValidation Error: Rental not found.");
            return false;
        }

        if (rental.getStatus() != RentalStatus.ACTIVE) {
            System.out.println("\nValidation Error: Only ACTIVE rentals can be returned. This rental is " + rental.getStatus() + ".");
            return false;
        }

        List<RentalItem> rentedItems = rentalRepository.findItemsByRentalId(id);

        if (returnedItems == null || returnedItems.size() != rentedItems.size()) {
            System.out.println("\nValidation Error: Every item in the rental must be checked.");
            return false;
        }

        Set<Integer> rentedIds = new HashSet<>();

        for (RentalItem rentedItem : rentedItems) {
            rentedIds.add(rentedItem.getItemId());
        }

        Map<Integer, ItemStatus> itemStatuses = new HashMap<>();
        BigDecimal damageTotal = BigDecimal.ZERO;
        int lostCount = 0;

        for (RentalItem returnedItem : returnedItems) {
            if (!rentedIds.contains(returnedItem.getItemId()) || itemStatuses.containsKey(returnedItem.getItemId())) {
                System.out.println("\nValidation Error: Item ID " + returnedItem.getItemId() + " is not part of this rental.");
                return false;
            }

            Item item = itemRepository.findById(returnedItem.getItemId());
            ReturnCondition condition = returnedItem.getReturnCondition();

            if (condition == null) {
                System.out.println("\nValidation Error: Return condition is required for " + item.getSku() + ".");
                return false;
            }

            String notes = returnedItem.getReturnNotes();

            if (notes != null && notes.trim().length() > 255) {
                System.out.println("\nValidation Error: Notes for " + item.getSku() + " must be 255 characters or less.");
                return false;
            }

            returnedItem.setReturnNotes(notes == null || notes.trim().isEmpty() ? null : notes.trim());

            switch (condition) {
                case GOOD -> {
                    returnedItem.setDamageFee(BigDecimal.ZERO);
                    itemStatuses.put(item.getId(), ItemStatus.FOR_LAUNDRY);
                }
                case DAMAGED -> {
                    BigDecimal fee = returnedItem.getDamageFee();

                    if (fee == null || fee.compareTo(BigDecimal.ZERO) <= 0) {
                        System.out.println("\nValidation Error: Damage fee for " + item.getSku() + " must be greater than 0.");
                        return false;
                    }

                    if (fee.compareTo(item.getReplacementCost()) > 0) {
                        System.out.println("\nValidation Error: Damage fee for " + item.getSku()
                                + " cannot be more than its replacement cost of " + item.getReplacementCost() + ".");
                        return false;
                    }

                    itemStatuses.put(item.getId(), ItemStatus.FOR_REPAIR);
                }
                case LOST -> {
                    returnedItem.setDamageFee(item.getReplacementCost());
                    itemStatuses.put(item.getId(), ItemStatus.LOST);
                    lostCount++;
                }
            }

            damageTotal = damageTotal.add(returnedItem.getDamageFee());
        }

        BigDecimal lateFee = calculateLateFee(rental);
        RentalStatus status;

        if (lostCount == rentedItems.size()) {
            status = RentalStatus.LOST;
        } else if (getDaysLate(rental) > 0) {
            status = RentalStatus.RETURNED_LATE;
        } else {
            status = RentalStatus.RETURNED;
        }

        rental.setReturnDate(LocalDate.now());
        rental.setLateFee(lateFee);
        rental.setDamageTotal(damageTotal);
        rental.setTotalAmount(rental.getSubtotal().add(lateFee).add(damageTotal));
        rental.setStatus(status);

        return rentalRepository.processReturn(rental, returnedItems, itemStatuses);
    }
}