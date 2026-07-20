package com.globalticketing.payment.mapper;

import com.globalticketing.payment.domain.PaymentEntity;
import com.globalticketing.payment.dto.PaymentResponse;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

    public PaymentResponse toResponse(PaymentEntity payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getBookingId(),
                payment.getEventId(),
                payment.getUserId(),
                payment.getStatus(),
                payment.getMoney(),
                payment.getProviderReference(),
                payment.getFailureReason(),
                payment.getRequestedAt(),
                payment.getCompletedAt()
        );
    }
}
