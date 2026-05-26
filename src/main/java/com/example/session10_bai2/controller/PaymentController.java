package com.example.session10_bai2.controller;

import com.example.session10_bai2.dto.PaymentRequest;
import com.example.session10_bai2.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/pay")
    public String pay(
            @Valid @RequestBody PaymentRequest request
    ) {

        return paymentService.pay(request);
    }
}