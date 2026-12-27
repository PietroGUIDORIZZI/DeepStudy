package com.guidorizzi.deepstudy.DomainTest.PaymentTest;

import com.guidorizzi.deepstudy.Domain.Payment;

public class PaymentTestDataFactory {
        protected static Payment createPayment(){
                Payment p = Payment.create();
                return p;
        }

        protected static Payment processingPayment(){
                Payment p = Payment.create();
                p.startProcess();
                return p;
        }

        protected static Payment cancelledPayment(){
                Payment p = Payment.create();
                p.cancel();
                return p;
        }

        protected static Payment failedPayment(){
                Payment p = processingPayment();
                p.fail();
                return p;
        }

        protected static Payment confirmedPayment(){
                Payment p = processingPayment();
                p.confirm();
                return p;
        }

        protected static Payment reconcilePayment(){
                Payment p = processingPayment();
                p.reconcile();
                return p;
        }

        protected static Payment failReconciliationPayment(){
                Payment p = reconcilePayment();
                p.failReconciliation();
                return p;
        }

        protected static Payment confirmReconciliationPayment(){
                Payment p = reconcilePayment();
                p.confirmReconciliation();
                return p;
        }
}
