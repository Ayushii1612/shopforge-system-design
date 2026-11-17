package com.shop.payment.domain;

import com.shop.shared.domain.Money;
import com.shop.shared.domain.PaymentId;
import java.util.Objects;

public class Payment {
    private final PaymentId id;
    private final PaymentRequest request;
    private PaymentStatus status;
    private String gatewayRef;
    private String failureReason;

    public Payment(PaymentId id, PaymentRequest request) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.request = Objects.requireNonNull(request, "request must not be null");
        this.status = PaymentStatus.PENDING;
    }

    public PaymentId getId() {
        return id;
    }

    public PaymentRequest getRequest() {
        return request;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getGatewayRef() {
        return gatewayRef;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void recordResult(PaymentResult result) {
        Objects.requireNonNull(result, "result must not be null");
        if (result.approved()) {
            this.status = PaymentStatus.AUTHORIZED;
            this.gatewayRef = result.gatewayRef();
            this.failureReason = null;
            return;
        }
        this.status = PaymentStatus.FAILED;
        this.gatewayRef = null;
        this.failureReason = result.failureReason();
    }

    public void capture() {
        if (this.status != PaymentStatus.AUTHORIZED) {
            throw new IllegalStateException("Payment must be authorized before capture");
        }
        this.status = PaymentStatus.CAPTURED;
    }

    public Money getAmount() {
        return request.amount();
    }
}
