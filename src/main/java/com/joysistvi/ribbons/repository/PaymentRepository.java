package com.joysistvi.ribbons.repository;

import com.joysistvi.ribbons.model.Payment;
import com.joysistvi.ribbons.model.enums.PaymentType;

import java.math.BigDecimal;
import java.util.List;

public interface PaymentRepository {

    List<Payment> findAll();

    List<Payment> findByRentalId(int rentalId);

    BigDecimal getTotalByType(int rentalId, PaymentType paymentType);

    boolean save(Payment payment);
}