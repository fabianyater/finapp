package com.fyr.finapp.adapters.driving.http;

import com.fyr.finapp.adapters.driving.http.dto.SubscriptionPaymentResponse;
import com.fyr.finapp.adapters.driving.http.dto.SubscriptionRequest;
import com.fyr.finapp.adapters.driving.http.dto.SubscriptionResponse;
import com.fyr.finapp.domain.api.subscription.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@Tag(name = "Subscriptions", description = "Subscription management endpoints")
@RestController
@RequestMapping("${api.base-path}/subscriptions")
@PreAuthorize("isAuthenticated()")
public class SubscriptionController {
    private final CreateSubscriptionUseCase createUseCase;
    private final UpdateSubscriptionUseCase updateUseCase;
    private final DeleteSubscriptionUseCase deleteUseCase;
    private final ListSubscriptionsUseCase listUseCase;
    private final ChangeSubscriptionStatusUseCase changeStatusUseCase;
    private final RecordSubscriptionPaymentUseCase recordPaymentUseCase;
    private final ListSubscriptionPaymentsUseCase listPaymentsUseCase;

    public SubscriptionController(
            CreateSubscriptionUseCase createUseCase,
            UpdateSubscriptionUseCase updateUseCase,
            DeleteSubscriptionUseCase deleteUseCase,
            ListSubscriptionsUseCase listUseCase,
            ChangeSubscriptionStatusUseCase changeStatusUseCase,
            RecordSubscriptionPaymentUseCase recordPaymentUseCase,
            ListSubscriptionPaymentsUseCase listPaymentsUseCase) {
        this.createUseCase = createUseCase;
        this.updateUseCase = updateUseCase;
        this.deleteUseCase = deleteUseCase;
        this.listUseCase = listUseCase;
        this.changeStatusUseCase = changeStatusUseCase;
        this.recordPaymentUseCase = recordPaymentUseCase;
        this.listPaymentsUseCase = listPaymentsUseCase;
    }

    public record StatusRequest(@NotBlank String status) {}
    public record PaymentRequest(String paidDate, String note) {}

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SubscriptionResponse>> list() {
        return ResponseEntity.ok(listUseCase.list().stream().map(SubscriptionResponse::from).toList());
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> create(@Valid @RequestBody SubscriptionRequest request) {
        var result = createUseCase.create(createCommand(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(result.id())
                .toUri();
        return ResponseEntity.created(location).body(result.id());
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> update(@PathVariable String id, @Valid @RequestBody SubscriptionRequest request) {
        updateUseCase.update(new UpdateSubscriptionUseCase.Command(
                id,
                request.name(),
                request.accountId(),
                request.categoryId(),
                request.amount(),
                request.frequency(),
                request.nextDueDate(),
                request.reminderDaysBefore(),
                request.autoRenew()
        ));
        return ResponseEntity.noContent().build();
    }

    @PutMapping(value = "/{id}/status", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> changeStatus(@PathVariable String id, @Valid @RequestBody StatusRequest request) {
        changeStatusUseCase.change(id, request.status());
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/{id}/payments", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RecordSubscriptionPaymentUseCase.Result> recordPayment(
            @PathVariable String id,
            @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(recordPaymentUseCase.record(
                id,
                new RecordSubscriptionPaymentUseCase.Command(request.paidDate(), request.note())
        ));
    }

    @GetMapping(value = "/{id}/payments", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SubscriptionPaymentResponse>> listPayments(@PathVariable String id) {
        return ResponseEntity.ok(listPaymentsUseCase.list(id).stream()
                .map(SubscriptionPaymentResponse::from)
                .toList());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        deleteUseCase.delete(id);
        return ResponseEntity.noContent().build();
    }

    private CreateSubscriptionUseCase.Command createCommand(SubscriptionRequest request) {
        return new CreateSubscriptionUseCase.Command(
                request.name(),
                request.accountId(),
                request.categoryId(),
                request.amount(),
                request.frequency(),
                request.nextDueDate(),
                request.reminderDaysBefore(),
                request.autoRenew()
        );
    }
}
