package com.guidorizzi.deepstudy.Domain;

import jakarta.persistence.*;
import lombok.Getter;

@Entity
public class Payment {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Integer id;

        @Getter
        @Enumerated(EnumType.STRING)
        private PaymentStatus paymentStatus;

        @Version
        private Integer version;


        protected Payment(){}

        public static Payment create(){
                Payment p = new Payment();
                p.paymentStatus = PaymentStatus.CREATED;
                return p;
        }

        public void startProcess(){
                if(paymentStatus != PaymentStatus.CREATED){
                        throw new IllegalStateException("Illegal State Transition");
                }
                this.paymentStatus = PaymentStatus.PROCESSING;
        }

        public void confirm(){
                if(paymentStatus != PaymentStatus.PROCESSING){
                        throw new IllegalStateException("Illegal State Transition");
                }
                this.paymentStatus = PaymentStatus.CONFIRMED;
        }

        public void fail() {
                if (paymentStatus != PaymentStatus.PROCESSING) {
                        throw new IllegalStateException("Illegal State Transition");
                }
                this.paymentStatus = PaymentStatus.FAILED;
        }

        public void cancel(){
                if (paymentStatus == PaymentStatus.CREATED) {
                        this.paymentStatus = PaymentStatus.CANCELLED;
                        return;
                }
                throw new IllegalStateException("Illegal State Transition");

        }

        public void reconcile(){
                if (paymentStatus != PaymentStatus.PROCESSING) {
                        throw new IllegalStateException("Illegal State Transition");
                }
                this.paymentStatus = PaymentStatus.PENDING_RECONCILIATION;
        }
        public void confirmReconciliation(){
                if (paymentStatus != PaymentStatus.PENDING_RECONCILIATION) {
                        throw new IllegalStateException("Illegal State Transition");
                }
                this.paymentStatus = PaymentStatus.CONFIRMED;
        }

        public void failReconciliation(){
                if (paymentStatus != PaymentStatus.PENDING_RECONCILIATION){
                        throw new IllegalStateException("Illegal State Transition");
                }
                this.paymentStatus = PaymentStatus.FAILED;
        }

}

