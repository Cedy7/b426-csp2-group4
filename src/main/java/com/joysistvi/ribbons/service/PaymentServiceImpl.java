package com.joysistvi.ribbons.service;

import com.joysistvi.ribbons.model.Payment;
import com.joysistvi.ribbons.model.Rental;
import com.joysistvi.ribbons.model.User;
import com.joysistvi.ribbons.model.enums.PaymentMethod;
import com.joysistvi.ribbons.model.enums.PaymentType;
import com.joysistvi.ribbons.model.enums.RentalStatus;
import com.joysistvi.ribbons.repository.PaymentRepository;
import com.joysistvi.ribbons.repository.RentalRepository;
import com.joysistvi.ribbons.repository.UserRepository;

import java.math.BigDecimal;
import java.util.List;

public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final RentalRepository rentalRepository;
    private final UserRepository userRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository, RentalRepository rentalRepository,
                              UserRepository userRepository) {
        this.paymentRepository = paymentRepository;
        this.rentalRepository = rentalRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    @Override
    public List<Payment> getPaymentsByRental(int rentalId) {
        return paymentRepository.findByRentalId(rentalId);
    }

    @Override
    public BigDecimal getTotalPaid(int rentalId, PaymentType paymentType) {
        return paymentRepository.getTotalByType(rentalId, paymentType);
    }

    @Override
    public BigDecimal getRemainingAmount(int rentalId, PaymentType paymentType) {
        Rental rental = rentalRepository.findById(rentalId);

        if (rental == null || paymentType == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal remaining = getAmountDue(rental, paymentType).subtract(getTotalPaid(rentalId, paymentType));
        return remaining.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : remaining;
    }

    @Override
    public boolean recordPayment(int rentalId, int receivedBy, BigDecimal amount, PaymentType paymentType,
                                 PaymentMethod paymentMethod, String referenceNo) {
        Rental rental = rentalRepository.findById(rentalId);

        if (rental == null) {
            System.out.println("\nValidation Error: Rental not found.");
            return false;
        }

        if (rental.getStatus() == RentalStatus.CANCELLED) {
            System.out.println("\nValidation Error: Rental is CANCELLED.");
            return false;
        }

        User user = userRepository.findById(receivedBy);

        if (user == null || user.isArchived()) {
            System.out.println("\nValidation Error: Staff user not found.");
            return false;
        }

        if (paymentType == null) {
            System.out.println("\nValidation Error: Payment type is required.");
            return false;
        }

        if (paymentMethod == null) {
            System.out.println("\nValidation Error: Payment method is required.");
            return false;
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("\nValidation Error: Amount must be greater than 0.");
            return false;
        }

        if (!isAllowedForStatus(rental.getStatus(), paymentType)) {
            return false;
        }

        BigDecimal remaining = getRemainingAmount(rentalId, paymentType);

        if (remaining.compareTo(BigDecimal.ZERO) == 0) {
            System.out.println("\nValidation Error: Nothing left to pay for " + paymentType + ".");
            return false;
        }

        if (amount.compareTo(remaining) > 0) {
            System.out.println("\nValidation Error: Amount is more than the remaining " + paymentType + " of " + remaining + ".");
            return false;
        }

        String cleanReference = referenceNo == null || referenceNo.trim().isEmpty() ? null : referenceNo.trim();

        if (paymentMethod == PaymentMethod.GCASH && cleanReference == null) {
            System.out.println("\nValidation Error: Reference number is required for GCASH.");
            return false;
        }

        if (paymentMethod == PaymentMethod.CASH) {
            cleanReference = null;
        }

        if (cleanReference != null && cleanReference.length() > 50) {
            System.out.println("\nValidation Error: Reference number must be 50 characters or less.");
            return false;
        }

        Payment payment = new Payment(rentalId, receivedBy, amount, paymentType, paymentMethod, cleanReference);
        return paymentRepository.save(payment);
    }

    private BigDecimal getAmountDue(Rental rental, PaymentType paymentType) {
        return switch (paymentType) {
            case DEPOSIT -> rental.getDepositAmount();
            case RENTAL_FEE -> rental.getSubtotal();
            case LATE_FEE -> rental.getLateFee();
            case DAMAGE_FEE -> rental.getDamageTotal();
            case DEPOSIT_REFUND -> getTotalPaid(rental.getId(), PaymentType.DEPOSIT);
        };
    }

    private boolean isAllowedForStatus(RentalStatus status, PaymentType paymentType) {
        boolean returned = status == RentalStatus.RETURNED || status == RentalStatus.RETURNED_LATE
                || status == RentalStatus.LOST;

        if ((paymentType == PaymentType.DEPOSIT || paymentType == PaymentType.RENTAL_FEE) && returned) {
            System.out.println("\nValidation Error: " + paymentType + " can only be paid before the rental is returned.");
            return false;
        }

        if ((paymentType == PaymentType.LATE_FEE || paymentType == PaymentType.DAMAGE_FEE
                || paymentType == PaymentType.DEPOSIT_REFUND) && !returned) {
            System.out.println("\nValidation Error: " + paymentType + " can only be recorded after the rental is returned.");
            return false;
        }

        return true;
    }
}