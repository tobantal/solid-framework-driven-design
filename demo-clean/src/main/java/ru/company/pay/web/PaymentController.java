package ru.company.pay.web;

import ru.company.pay.core.Payment;
import ru.company.pay.core.PaymentQueryService;
import ru.company.pay.core.PaymentRegistrationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/** Ведущий адаптер: REST-точки журнала платежей; аннотации Spring здесь легальны. */
@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentRegistrationService registrationService;
    private final PaymentQueryService queryService;

    public PaymentController(PaymentRegistrationService registrationService,
                             PaymentQueryService queryService) {
        this.registrationService = registrationService;
        this.queryService = queryService;
    }

    @PostMapping
    public Payment save(@RequestBody PaymentRequest request) {
        return registrationService.save(request.amount());
    }

    @GetMapping("/recent")
    public List<Payment> findRecent() {
        return queryService.findRecent();
    }

    record PaymentRequest(long amount) {
    }
}
