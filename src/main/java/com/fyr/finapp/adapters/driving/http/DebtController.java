package com.fyr.finapp.adapters.driving.http;

import com.fyr.finapp.adapters.driving.http.dto.*;
import com.fyr.finapp.application.usecase.debt.DebtService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@Tag(name = "Debts", description = "Debt and loan management endpoints")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.base-path}/debts")
@PreAuthorize("isAuthenticated()")
public class DebtController {
    private final DebtService debtService;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<DebtResponse>> list() {
        return ResponseEntity.ok(debtService.list().stream().map(DebtResponse::from).toList());
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<DebtResponse> create(@Valid @RequestBody DebtRequest request) {
        var debt = debtService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(debt.getId())
                .toUri();
        return ResponseEntity.created(location).body(DebtResponse.from(debt));
    }

    @PostMapping(value = "/{id}/payments", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<DebtPaymentResponse> recordPayment(
            @PathVariable String id,
            @Valid @RequestBody DebtPaymentRequest request) {
        return ResponseEntity.ok(DebtPaymentResponse.from(debtService.recordPayment(id, request)));
    }

    @GetMapping(value = "/{id}/payments", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<DebtPaymentResponse>> listPayments(@PathVariable String id) {
        return ResponseEntity.ok(debtService.listPayments(id).stream().map(DebtPaymentResponse::from).toList());
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable String id) {
        debtService.cancel(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        debtService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
