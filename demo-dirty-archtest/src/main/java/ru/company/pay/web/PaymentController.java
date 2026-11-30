package ru.company.pay.web;

import ru.company.pay.core.Payment;
import ru.company.pay.core.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping
    public Payment save(@RequestBody PaymentRequest request) {
        return paymentService.save(request.amount());
    }

    @GetMapping("/recent")
    public List<Payment> findRecent() {
        return paymentService.findRecent();
    }

    record PaymentRequest(long amount) {
    }
}
