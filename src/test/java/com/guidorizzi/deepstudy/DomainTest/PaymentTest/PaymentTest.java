package com.guidorizzi.deepstudy.DomainTest.PaymentTest;

import com.guidorizzi.deepstudy.Domain.Payment;
import com.guidorizzi.deepstudy.Domain.PaymentStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.function.Consumer;
import java.util.stream.Stream;

import static com.guidorizzi.deepstudy.Domain.PaymentStatus.*;
import static com.guidorizzi.deepstudy.DomainTest.PaymentTest.PaymentTestDataFactory.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentTest {

        //CREATION

        //Positive
        @Test
        void shouldCreatePaymentWithCreatedStatus(){
                Payment payment = Payment.create();

                assertEquals(
                        PaymentStatus.CREATED,
                        payment.getPaymentStatus()
                );
        }



       //PROCESSING
       //Positive
       @Test
       void shouldStartPaymentProcessingFromCreatedStatus(){
                Payment payment = Payment.create();
                payment.startProcess();

                assertEquals(
                        PaymentStatus.PROCESSING,
                        payment.getPaymentStatus()
                );
        }
        //Negative
        @ParameterizedTest
        @MethodSource("invalidStartProcessingScenarios")
        void shouldNotStartProcessingFromInvalidState(
                Payment payment, PaymentStatus expectedStatus
        ){
                assertThrows(IllegalStateException.class,
                        payment::startProcess);

                assertEquals(expectedStatus, payment.getPaymentStatus());
        }
        static Stream<Arguments> invalidStartProcessingScenarios(){

                Payment pProcessing = processingPayment();

                Payment pCancelled = cancelledPayment();

                Payment pFailed = failedPayment();

                Payment pFailedReconcile = failReconciliationPayment();

                Payment pConfirmed = confirmedPayment();

                Payment pConfirmedReconcile = confirmReconciliationPayment();

                Payment pReconcile = reconcilePayment();

                return Stream.of(
                        Arguments.of(pProcessing, PaymentStatus.PROCESSING),
                        Arguments.of(pCancelled, PaymentStatus.CANCELLED),
                        Arguments.of(pConfirmed, PaymentStatus.CONFIRMED),
                        Arguments.of(pConfirmedReconcile, PaymentStatus.CONFIRMED),
                        Arguments.of(pFailed, PaymentStatus.FAILED),
                        Arguments.of(pFailedReconcile, PaymentStatus.FAILED),
                        Arguments.of(pReconcile, PaymentStatus.PENDING_RECONCILIATION)
                );

        }


       //CONFIRM
       //POSITIVE
       static Stream<Arguments> validPaymentConfirmationScenarios(){

               Payment pConfirm = processingPayment();

               return Stream.of(
                       Arguments.of(pConfirm, PaymentStatus.CONFIRMED)
               );
       }

        @ParameterizedTest
        @MethodSource("validPaymentConfirmationScenarios")
        void shouldConfirmFromValidStates(
                Payment payment, PaymentStatus expectedStatus
        ){
                payment.confirm();
                assertEquals(expectedStatus, payment.getPaymentStatus());
        }

        //Negative
        static Stream<Arguments> paymentConfirmationInvalidScenarios() {
                Payment pCreated = Payment.create();

                Payment pConfirmedRegularFlow = confirmedPayment();

                Payment pConfirmedPendingFlow = confirmReconciliationPayment();

                Payment pFailedRegularFlow = failedPayment();

                Payment pFailedPendingFlow = failReconciliationPayment();

                Payment pReconciliation = reconcilePayment();

                Payment  pCancelled = cancelledPayment();

                return Stream.of(
                        Arguments.of(pCreated, PaymentStatus.CREATED),
                        Arguments.of(pConfirmedRegularFlow, PaymentStatus.CONFIRMED),
                        Arguments.of(pConfirmedPendingFlow, PaymentStatus.CONFIRMED),
                        Arguments.of(pReconciliation, PaymentStatus.PENDING_RECONCILIATION),
                        Arguments.of(pFailedRegularFlow, PaymentStatus.FAILED),
                        Arguments.of(pFailedPendingFlow, PaymentStatus.FAILED),
                        Arguments.of(pCancelled, PaymentStatus.CANCELLED)
                );
        }
        @ParameterizedTest
        @MethodSource("paymentConfirmationInvalidScenarios")
        void shouldNotConfirmFromInvalidStates(
                Payment payment,
                PaymentStatus expectedStatus
        ){
                assertThrows(IllegalStateException.class,
                        payment::confirm);
                assertEquals(expectedStatus,
                        payment.getPaymentStatus());
        }

        @Test
        void shouldFailPaymentFromProcessingStatus(){
                Payment payment = Payment.create();
                payment.startProcess();
                payment.fail();

                assertEquals(
                        PaymentStatus.FAILED,
                        payment.getPaymentStatus()
                );
        }
        static Stream<Arguments> invalidFailScenarios(){
                Payment pCreated = Payment.create();
                Payment pFailed = failedPayment();
                Payment pFailedByReconciliation = failReconciliationPayment();
                Payment pConfirmed = confirmedPayment();
                Payment pConfirmedByReconciliation = confirmReconciliationPayment();
                Payment pReconcile = reconcilePayment();
                Payment pCancelled = cancelledPayment();
                return Stream.of(
                        Arguments.of(pCreated, CREATED),
                        Arguments.of(pFailed, FAILED),
                        Arguments.of(pFailedByReconciliation, FAILED),
                        Arguments.of(pConfirmed, CONFIRMED),
                        Arguments.of(pConfirmedByReconciliation, CONFIRMED),
                        Arguments.of(pReconcile, PENDING_RECONCILIATION),
                        Arguments.of(pCancelled, CANCELLED)
                );
        }
        @ParameterizedTest
        @MethodSource("invalidFailScenarios")
        void shouldNotFailFromInvalidTransitions(Payment payment, PaymentStatus expectedStatus){
                assertThrows(IllegalStateException.class, payment::fail);
                assertEquals(expectedStatus, payment.getPaymentStatus());
        }

        //RECONCILIATION

        @Test
        void shouldMarkForReconciliationFromProcessingState(){
                Payment payment = processingPayment();
                payment.reconcile();
                assertEquals(PENDING_RECONCILIATION, payment.getPaymentStatus());
        }

        static Stream<Arguments> invalidReconcileScenarios(){
                Payment pCreated = Payment.create();

                Payment pCancelled = cancelledPayment();

                Payment pReconcile = reconcilePayment();

                Payment pConfirmed = confirmedPayment();

                Payment pConfirmedByReconciliation = confirmReconciliationPayment();

                Payment pFailed = failedPayment();

                Payment pFailedByReconciliation = failReconciliationPayment();

                return Stream.of(
                        Arguments.of(pCreated, PaymentStatus.CREATED),
                        Arguments.of(pCancelled, PaymentStatus.CANCELLED),
                        Arguments.of(pReconcile, PENDING_RECONCILIATION),
                        Arguments.of(pConfirmed, CONFIRMED),
                        Arguments.of(pConfirmedByReconciliation, CONFIRMED),
                        Arguments.of(pFailed, FAILED),
                        Arguments.of(pFailedByReconciliation, FAILED)
                );
        }
        @ParameterizedTest
        @MethodSource("invalidReconcileScenarios")
        void shouldNotReconcileFromInvalidStates(Payment payment, PaymentStatus expectedStatus){
                assertThrows(IllegalStateException.class, payment::reconcile);
                assertEquals(expectedStatus, payment.getPaymentStatus());
        }



        static Stream<Arguments> invalidConfirmReconciliationScenarios(){
                Payment pCreated = Payment.create();
                Payment pProcessing = processingPayment();
                Payment pFailed = failedPayment();
                Payment pFailedByReconciliation = failReconciliationPayment();
                Payment pConfirmed = confirmedPayment();
                Payment pConfirmedByReconciliation = confirmReconciliationPayment();
                Payment pCancelled = cancelledPayment();
                return Stream.of(
                        Arguments.of(pCreated, CREATED),
                        Arguments.of(pProcessing, PROCESSING),
                        Arguments.of(pFailed, FAILED),
                        Arguments.of(pFailedByReconciliation, FAILED),
                        Arguments.of(pConfirmed, CONFIRMED),
                        Arguments.of(pConfirmedByReconciliation, CONFIRMED),
                        Arguments.of(pCancelled, CANCELLED)
                );
        }
        @ParameterizedTest
        @MethodSource("invalidConfirmReconciliationScenarios")
        void shouldNotConfirmReconciliationFromInvalidStates(Payment payment, PaymentStatus expectedStatus){
                assertThrows(IllegalStateException.class,
                        payment::confirmReconciliation);
                assertEquals(expectedStatus,  payment.getPaymentStatus());
        }
        @Test
        void shouldConfirmPaymentAfterReconciliation(){
                Payment payment = Payment.create();
                payment.startProcess();
                payment.reconcile();
                payment.confirmReconciliation();
                assertEquals(
                        PaymentStatus.CONFIRMED,
                        payment.getPaymentStatus()
                );
        }

        @ParameterizedTest
        @MethodSource("invalidFailReconciliationScenarios")
        void shouldNotFailReconciliationFromInvalidStates(Payment payment, PaymentStatus expectedStatus){
                assertThrows(IllegalStateException.class, payment::failReconciliation);
                assertEquals(expectedStatus, payment.getPaymentStatus());
        }

        static Stream<Arguments> invalidFailReconciliationScenarios(){
                Payment pCreated = Payment.create();

                Payment pProcessing = processingPayment();

                Payment pConfirmedRegularFlow = confirmedPayment();

                Payment pConfirmedPendingFlow = confirmReconciliationPayment();

                Payment pFailedRegularFlow = failedPayment();

                Payment pFailedPendingFlow = failReconciliationPayment();

                Payment pCancelled = cancelledPayment();

                return Stream.of(
                        Arguments.of(pCreated, CREATED),
                        Arguments.of(pProcessing, PaymentStatus.PROCESSING),
                        Arguments.of(pConfirmedRegularFlow, PaymentStatus.CONFIRMED),
                        Arguments.of(pConfirmedPendingFlow, PaymentStatus.CONFIRMED),
                        Arguments.of(pFailedRegularFlow, PaymentStatus.FAILED),
                        Arguments.of(pFailedPendingFlow, PaymentStatus.FAILED),
                        Arguments.of(pCancelled, PaymentStatus.CANCELLED)
                );
        }


        //Positive
        @Test
        void shouldFailReconciliationFromPendingReconciliationState(){
             Payment p = reconcilePayment();
             p.failReconciliation();
             assertEquals(FAILED, p.getPaymentStatus() );
        }

        //CANCEL
        @Test
        void shouldCancelPaymentFromCreatedState(){
                Payment payment = Payment.create();
                payment.cancel();
                assertEquals(CANCELLED, payment.getPaymentStatus());
        }

        static Stream<Arguments> paymentCancellationScenarios() {
               Payment pProcessing = processingPayment();

               Payment pConfirmedRegularFlow = confirmedPayment();

               Payment pConfirmedPendingFlow = confirmReconciliationPayment();

               Payment pFailedRegularFlow = failedPayment();

               Payment pFailedPendingFlow = failReconciliationPayment();

               Payment pReconciliation = reconcilePayment();

               Payment pCancelled = cancelledPayment();

               return Stream.of(
                       Arguments.of(pProcessing, PaymentStatus.PROCESSING),
                       Arguments.of(pConfirmedRegularFlow, PaymentStatus.CONFIRMED),
                       Arguments.of(pConfirmedPendingFlow, PaymentStatus.CONFIRMED),
                       Arguments.of(pFailedRegularFlow, PaymentStatus.FAILED),
                       Arguments.of(pFailedPendingFlow, PaymentStatus.FAILED),
                       Arguments.of(pReconciliation, PaymentStatus.PENDING_RECONCILIATION),
                       Arguments.of(pCancelled, PaymentStatus.CANCELLED)
               );
        }
        @ParameterizedTest
        @MethodSource("paymentCancellationScenarios")
        void shouldNotCancelPaymentFromInvalidStates(
                Payment payment,
                PaymentStatus expectedStatus
        ){
                assertThrows(IllegalStateException.class,
                        payment::cancel);
                assertEquals(expectedStatus,
                        payment.getPaymentStatus());
        }


        static Stream<Arguments> validTransitionScenarios(){
                return Stream.of(
                        Arguments.of(new ValidTransitionScenario(
                                reconcilePayment(),
                                Payment::failReconciliation,
                                FAILED
                        ))
                );
        }

        @ParameterizedTest
        @MethodSource("validTransitionScenarios")
        void shouldExecuteValidTransitions(ValidTransitionScenario scenario){
                Payment payment  = scenario.initialPayment();
                Consumer<Payment> operationToExecute = scenario.operationToExecute();
                operationToExecute.accept(payment);
                assertEquals(scenario.expectedStatus(), payment.getPaymentStatus());
        }


        //creating
        static Stream<Arguments> invalidCreatedTransitionScenarios(){
                return Stream.of(
                        Arguments.of(
                                new InvalidTransitionScenario(
                                        Payment.create(),
                                        Payment::fail,
                                        CREATED,
                                        IllegalStateException.class
                                )),
                                Arguments.of(
                                new InvalidTransitionScenario(
                                        Payment.create(),
                                        Payment::confirm,
                                        CREATED,
                                        IllegalStateException.class
                                )),
                                Arguments.of(
                                new InvalidTransitionScenario(
                                        Payment.create(),
                                        Payment::reconcile,
                                        CREATED,
                                        IllegalStateException.class
                                )),
                                Arguments.of(
                                new InvalidTransitionScenario(
                                        Payment.create(),
                                        Payment::confirmReconciliation,
                                        CREATED,
                                        IllegalStateException.class
                                )),
                                Arguments.of(
                                new InvalidTransitionScenario(
                                        Payment.create(),
                                        Payment::failReconciliation,
                                        CREATED,
                                        IllegalStateException.class
                                )
                        )
                );
        }

        //process
        static Stream<Arguments> invalidProcessingTransitionScenarios(){
                return Stream.of(
                        Arguments.of(
                                new InvalidTransitionScenario(
                                        processingPayment(),
                                        Payment::startProcess,
                                        PROCESSING,
                                        IllegalStateException.class
                                )),
                                Arguments.of(
                                        new InvalidTransitionScenario(
                                        processingPayment(),
                                        Payment::cancel,
                                        PROCESSING,
                                        IllegalStateException.class
                                )),
                                Arguments.of(
                                        new InvalidTransitionScenario(
                                        processingPayment(),
                                        Payment::failReconciliation,
                                        PROCESSING,
                                        IllegalStateException.class
                                )),
                                Arguments.of(
                                new InvalidTransitionScenario(
                                        processingPayment(),
                                        Payment::confirmReconciliation,
                                        PROCESSING,
                                        IllegalStateException.class
                                )
                        )
                );
        }

        //cancel

        static Stream<Arguments> invalidCancelledTransitionScenarios(){
                return Stream.of(
                        Arguments.of(
                                new InvalidTransitionScenario(
                                        cancelledPayment(),
                                        Payment::cancel,
                                        CANCELLED,
                                        IllegalStateException.class
                                )),
                        Arguments.of(
                                        new InvalidTransitionScenario(
                                        cancelledPayment(),
                                        Payment::startProcess,
                                        CANCELLED,
                                        IllegalStateException.class
                                )),
                        Arguments.of(
                                        new InvalidTransitionScenario(
                                                cancelledPayment(),
                                                Payment::fail,
                                                CANCELLED,
                                                IllegalStateException.class
                                )),
                        Arguments.of(
                                new InvalidTransitionScenario(
                                        cancelledPayment(),
                                        Payment::confirm,
                                        CANCELLED,
                                        IllegalStateException.class
                                )),
                        Arguments.of(
                                new InvalidTransitionScenario(
                                        cancelledPayment(),
                                        Payment::reconcile,
                                        CANCELLED,
                                        IllegalStateException.class
                                )),
                        Arguments.of(
                                new InvalidTransitionScenario(
                                        cancelledPayment(),
                                        Payment::failReconciliation,
                                        CANCELLED,
                                        IllegalStateException.class
                                )),
                        Arguments.of(
                                new InvalidTransitionScenario(
                                        cancelledPayment(),
                                        Payment::confirmReconciliation,
                                        CANCELLED,
                                        IllegalStateException.class
                                )
                        )
                );
        }

        //Fail
        static Stream<Arguments> invalidFailTransitionScenarios(){
                return Stream.of(
                        Arguments.of(
                                new InvalidTransitionScenario(
                                        failedPayment(),
                                        Payment::fail,
                                        FAILED,
                                        IllegalStateException.class)
                        ),
                        Arguments.of(
                                new InvalidTransitionScenario(
                                        failedPayment(),
                                        Payment::startProcess,
                                        FAILED,
                                        IllegalStateException.class)
                        ),
                        Arguments.of(
                                new InvalidTransitionScenario(
                                        failedPayment(),
                                        Payment::confirmReconciliation,
                                        FAILED,
                                        IllegalStateException.class)
                        ),
                        Arguments.of(
                                new InvalidTransitionScenario(
                                        failedPayment(),
                                        Payment::failReconciliation,
                                        FAILED,
                                        IllegalStateException.class)
                        ),
                        Arguments.of(
                                new InvalidTransitionScenario(
                                        failedPayment(),
                                        Payment::confirm,
                                        FAILED,
                                        IllegalStateException.class)
                        ),
                        Arguments.of(
                                new InvalidTransitionScenario(
                                        failedPayment(),
                                        Payment::reconcile,
                                        FAILED,
                                        IllegalStateException.class)
                        ),
                        Arguments.of(
                                new InvalidTransitionScenario(
                                        failedPayment(),
                                        Payment::cancel,
                                        FAILED,
                                        IllegalStateException.class)
                        )
                        );
        }

        //Confirm
        static Stream<Arguments> invalidConfirmTransitionScenarios(){
                return Stream.of(
                        Arguments.of(
                                new InvalidTransitionScenario(
                                        confirmedPayment(),
                                        Payment::cancel,
                                        CONFIRMED,
                                        IllegalStateException.class

                                )
                        ),
                        Arguments.of(
                                new InvalidTransitionScenario(
                                        confirmedPayment(),
                                        Payment::startProcess,
                                        CONFIRMED,
                                        IllegalStateException.class
                                )
                        ),
                        Arguments.of(
                                new InvalidTransitionScenario(
                                        confirmedPayment(),
                                        Payment::confirm,
                                        CONFIRMED,
                                        IllegalStateException.class
                                )
                        ),
                        Arguments.of(
                                new InvalidTransitionScenario(
                                        confirmedPayment(),
                                        Payment::fail,
                                        CONFIRMED,
                                        IllegalStateException.class
                                )
                        ),
                        Arguments.of(
                                new InvalidTransitionScenario(
                                        confirmedPayment(),
                                        Payment::reconcile,
                                        CONFIRMED,
                                        IllegalStateException.class
                                )
                        ),
                        Arguments.of(
                                new InvalidTransitionScenario(
                                        confirmedPayment(),
                                        Payment::confirmReconciliation,
                                        CONFIRMED,
                                        IllegalStateException.class
                                )
                        ),
                        Arguments.of(
                                new InvalidTransitionScenario(
                                        confirmedPayment(),
                                        Payment::failReconciliation,
                                        CONFIRMED,
                                        IllegalStateException.class
                                )
                        )

                );
        }

        //Reconcile
        static Stream<Arguments> invalidReconcileTransitionScenarios(){
                return Stream.of(
                        Arguments.of(
                                new InvalidTransitionScenario(
                                        reconcilePayment(),
                                        Payment::cancel,
                                        PENDING_RECONCILIATION,
                                        IllegalStateException.class
                                )
                        ),Arguments.of(
                                new InvalidTransitionScenario(
                                        reconcilePayment(),
                                        Payment::startProcess,
                                        PENDING_RECONCILIATION,
                                        IllegalStateException.class
                                )
                        ),Arguments.of(
                                new InvalidTransitionScenario(
                                        reconcilePayment(),
                                        Payment::fail,
                                        PENDING_RECONCILIATION,
                                        IllegalStateException.class
                                )
                        ),Arguments.of(
                                new InvalidTransitionScenario(
                                        reconcilePayment(),
                                        Payment::confirm,
                                        PENDING_RECONCILIATION,
                                        IllegalStateException.class
                                )
                        ),Arguments.of(
                                new InvalidTransitionScenario(
                                        reconcilePayment(),
                                        Payment::reconcile,
                                        PENDING_RECONCILIATION,
                                        IllegalStateException.class
                                )
                        ));



        }

        //ConfirmedReconciliation
        static Stream<Arguments> invalidConfirmedReconciliationScenarios(){.....}





}
