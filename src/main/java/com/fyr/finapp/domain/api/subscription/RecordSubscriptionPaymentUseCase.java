package com.fyr.finapp.domain.api.subscription;

public interface RecordSubscriptionPaymentUseCase {
    Result record(String id, Command command);

    record Command(String paidDate, String note) {}

    record Result(String paymentId, String transactionId) {}
}
