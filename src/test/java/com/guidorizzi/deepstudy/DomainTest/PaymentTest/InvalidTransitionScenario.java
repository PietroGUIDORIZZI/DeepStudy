package com.guidorizzi.deepstudy.DomainTest.PaymentTest;

import com.guidorizzi.deepstudy.Domain.Payment;
import com.guidorizzi.deepstudy.Domain.PaymentStatus;

import java.util.function.Consumer;

public record InvalidTransitionScenario(Payment initialPayment, Consumer<Payment> operationToExecute,
                                        PaymentStatus expectedStatus,
                                        Class<? extends RuntimeException> expectedException) {

}
