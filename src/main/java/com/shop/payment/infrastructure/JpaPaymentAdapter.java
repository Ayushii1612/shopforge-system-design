package com.shop.payment.infrastructure;

import com.shop.payment.application.PaymentPort;
import com.shop.payment.domain.MockPaymentGateway;
import com.shop.payment.domain.Payment;
import com.shop.payment.domain.PaymentRequest;
import com.shop.payment.domain.PaymentResult;
import com.shop.payment.domain.PaymentStatus;
import com.shop.shared.domain.Money;
import com.shop.shared.domain.OrderId;
import com.shop.shared.domain.PaymentId;
import com.shop.shared.domain.UserId;
import java.util.Currency;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional
public class JpaPaymentAdapter implements PaymentPort {
    private final PaymentRepository repository;
    private final MockPaymentGateway gateway = new MockPaymentGateway();

    public JpaPaymentAdapter(PaymentRepository repository) {
        this.repository = repository;
    }

    @Override
    public Payment authorize(PaymentRequest request) {
        Optional<PaymentEntity> existing = repository.findByIdempotencyKey(request.idempotencyKey());
        if (existing.isPresent()) {
            return toDomain(existing.get());
        }

        Payment payment = new Payment(PaymentId.random(), request);
        PaymentResult result = gateway.pay(request);
        payment.recordResult(result);

        PaymentEntity entity = new PaymentEntity(
                payment.getId().value(),
                request.orderId().value(),
                request.userId().value(),
                request.idempotencyKey(),
                request.amount().amount(),
                request.amount().currency().getCurrencyCode(),
                payment.getStatus()
        );
        entity.setGatewayRef(payment.getGatewayRef());
        entity.setFailureReason(payment.getFailureReason());
        repository.save(entity);
        return payment;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Payment> findByIdempotencyKey(String idempotencyKey) {
        return repository.findByIdempotencyKey(idempotencyKey).map(this::toDomain);
    }

    private Payment toDomain(PaymentEntity entity) {
        PaymentRequest request = new PaymentRequest(
                new OrderId(entity.getOrderId()),
                new UserId(entity.getUserId()),
                Money.of(entity.getAmount(), Currency.getInstance(entity.getCurrency())),
                entity.getIdempotencyKey()
        );
        Payment payment = new Payment(new PaymentId(entity.getId()), request);
        if (entity.getStatus() == PaymentStatus.AUTHORIZED) {
            payment.recordResult(new PaymentResult(true, entity.getGatewayRef(), request.amount(), null));
        } else if (entity.getStatus() == PaymentStatus.FAILED) {
            payment.recordResult(new PaymentResult(false, null, request.amount(), entity.getFailureReason()));
        } else if (entity.getStatus() == PaymentStatus.CAPTURED) {
            payment.recordResult(new PaymentResult(true, entity.getGatewayRef(), request.amount(), null));
            payment.capture();
        }
        return payment;
    }
}
