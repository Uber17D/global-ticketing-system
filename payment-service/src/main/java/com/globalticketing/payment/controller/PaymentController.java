package com.globalticketing.payment.controller;

import java.util.UUID;

import com.globalticketing.payment.application.PaymentApplicationService;
import com.globalticketing.payment.dto.PaymentRequest;
import com.globalticketing.payment.dto.PaymentResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Payments", description = "Payment simulation and payment ledger APIs")
public class PaymentController {

    private final PaymentApplicationService paymentApplicationService;

    public PaymentController(PaymentApplicationService paymentApplicationService) {
        this.paymentApplicationService = paymentApplicationService;
    }

    @PostMapping("/payments")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Simulate payment", description = "Simulates a payment, persists the result, and publishes a payment event.")
    public PaymentResponse simulate(@Valid @RequestBody PaymentRequest request) {
        return paymentApplicationService.simulate(request);
    }

    @GetMapping("/payments/{id}")
    @Operation(summary = "Get payment", description = "Returns payment ledger state by id.")
    public PaymentResponse getPayment(@PathVariable UUID id) {
        return paymentApplicationService.getPayment(id);
    }
}
