package com.joysistvi.ribbons.service;

import com.joysistvi.ribbons.model.Payment;
import com.joysistvi.ribbons.model.enums.PaymentMethod;
import com.joysistvi.ribbons.model.enums.PaymentType;

import java.math.BigDecimal;
import java.util.List;

public interface PaymentService {

    List<Payment> getAllPayments();

    List<Payment> getPaymentsByRental(int rentalId);

    BigDecimal getTotalPaid(int rentalId, PaymentType paymentType);

    BigDecimal getRemainingAmount(int rentalId, PaymentType paymentType);

    boolean recordPayment(int rentalId, int receivedBy, BigDecimal amount, PaymentType paymentType,
                          PaymentMethod paymentMethod, String referenceNo);
}