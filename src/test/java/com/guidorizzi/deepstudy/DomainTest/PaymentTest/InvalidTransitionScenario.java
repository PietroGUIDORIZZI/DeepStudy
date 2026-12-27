package com.guidorizzi.deepstudy.DomainTest.PaymentTest;

import com.guidorizzi.deepstudy.Domain.Payment;
import com.guidorizzi.deepstudy.Domain.PaymentStatus;

import java.util.function.Consumer;

public class InvalidTransitionScenario {
        private Payment initialPayment;
        private Consumer<Payment> operationToExecute;
        private PaymentStatus expectedStatus;

        public InvalidTransitionScenario(Payment initialPayment, Consumer<Payment> operationToExecute, PaymentStatus expectedStatus){
                this.initialPayment = initialPayment;
                this.operationToExecute = operationToExecute;
                this.expectedStatus = expectedStatus;
        }

        public Payment getInitialPayment() {
                return initialPayment;
        }

        public Consumer<Payment> getOperationToExecute() {
                return operationToExecute;
        }

        public PaymentStatus getExpectedStatus() {
                return expectedStatus;
        }
}
