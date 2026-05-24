package com.fyr.finapp.application.usecase.debt;

import com.fyr.finapp.adapters.driven.persistence.jpa.entity.*;
import com.fyr.finapp.adapters.driven.persistence.jpa.repository.DebtJpaRepository;
import com.fyr.finapp.adapters.driven.persistence.jpa.repository.DebtPaymentJpaRepository;
import com.fyr.finapp.adapters.driving.http.dto.DebtPaymentRequest;
import com.fyr.finapp.adapters.driving.http.dto.DebtRequest;
import com.fyr.finapp.application.usecase.account.AccountValidator;
import com.fyr.finapp.domain.exception.NotFoundException;
import com.fyr.finapp.domain.exception.ValidationException;
import com.fyr.finapp.domain.model.account.Account;
import com.fyr.finapp.domain.model.account.exception.AccountErrorCode;
import com.fyr.finapp.domain.model.account.vo.AccountId;
import com.fyr.finapp.domain.model.transaction.Transaction;
import com.fyr.finapp.domain.model.transaction.TransactionId;
import com.fyr.finapp.domain.model.transaction.exception.TransactionErrorCode;
import com.fyr.finapp.domain.shared.vo.Money;
import com.fyr.finapp.domain.shared.vo.TransactionType;
import com.fyr.finapp.domain.spi.account.IAccountRepository;
import com.fyr.finapp.domain.spi.auth.IAuthenticationRepository;
import com.fyr.finapp.domain.spi.transaction.ITransactionRepository;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DebtService {
    private static final String I_OWE = "I_OWE";
    private static final String OWED_TO_ME = "OWED_TO_ME";
    private static final String OPEN = "OPEN";
    private static final String PAID = "PAID";
    private static final String CANCELED = "CANCELED";

    private final DebtJpaRepository debtRepository;
    private final DebtPaymentJpaRepository paymentRepository;
    private final IAuthenticationRepository authenticationRepository;
    private final IAccountRepository accountRepository;
    private final ITransactionRepository transactionRepository;
    private final AccountValidator accountValidator;
    private final EntityManager entityManager;

    public List<DebtEntity> list() {
        var userId = authenticationRepository.getCurrentUserId();
        return debtRepository.findAllByUser_IdOrderByCreatedAtDesc(userId.value());
    }

    public List<DebtPaymentEntity> listPayments(String debtId) {
        var userId = authenticationRepository.getCurrentUserId();
        return paymentRepository.findAllByDebt_IdAndDebt_User_IdOrderByPaidOnDescCreatedAtDesc(
                UUID.fromString(debtId),
                userId.value()
        );
    }

    @Transactional
    public DebtEntity create(DebtRequest request) {
        var userId = authenticationRepository.getCurrentUserId();
        var direction = normalizeDirection(request.direction());
        var now = OffsetDateTime.now();
        Account account = null;
        Transaction transaction = null;

        if (request.accountId() != null && !request.accountId().isBlank()) {
            account = accountValidator.getAccountAndValidateAccess(AccountId.of(request.accountId()), userId);
            validateAccountActive(account);
        }

        var currency = account != null ? account.getCurrency().code() : normalizeCurrency(request.currency());
        var amount = Money.of(request.amount(), currency);

        if (account != null) {
            var type = direction.equals(I_OWE) ? TransactionType.INCOME : TransactionType.EXPENSE;
            validateFundsForDebit(account, type, amount);
            applyAccountMovement(account, type, amount);
            transaction = createTransaction(
                    type,
                    amount,
                    movementDescription(direction, request.counterparty()),
                    request.note(),
                    userId,
                    account.getId()
            );
            accountRepository.save(account);
            transactionRepository.save(transaction);
        }

        var entity = new DebtEntity();
        entity.setId(UUID.randomUUID());
        entity.setUser(entityManager.getReference(UserEntity.class, userId.value()));
        entity.setAccount(account != null ? entityManager.getReference(AccountEntity.class, account.getId().value()) : null);
        entity.setInitialTransaction(transaction != null
                ? entityManager.getReference(TransactionEntity.class, transaction.getId().value())
                : null);
        entity.setDirection(direction);
        entity.setCounterparty(requiredText(request.counterparty(), "Contraparte requerida"));
        entity.setDescription(requiredText(request.description(), "Descripcion requerida"));
        entity.setNote(blankToNull(request.note()));
        entity.setOriginalAmount(amount.amount());
        entity.setOutstandingAmount(amount.amount());
        entity.setCurrency(amount.currency().code());
        entity.setDueDate(parseDate(request.dueDate(), null));
        entity.setStatus(OPEN);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return debtRepository.save(entity);
    }

    @Transactional
    public DebtPaymentEntity recordPayment(String debtId, DebtPaymentRequest request) {
        var userId = authenticationRepository.getCurrentUserId();
        var debt = debtRepository.findByIdAndUser_Id(UUID.fromString(debtId), userId.value())
                .orElseThrow(() -> new NotFoundException("No encontramos la deuda.", null));
        if (!OPEN.equals(debt.getStatus())) {
            throw new ValidationException("Solo puedes registrar pagos en deudas abiertas.", null);
        }
        if (request.amount() > debt.getOutstandingAmount()) {
            throw new ValidationException("El pago no puede superar el saldo pendiente.", null);
        }

        Account account = null;
        Transaction transaction = null;
        var amount = Money.of(request.amount(), debt.getCurrency());

        if (request.accountId() != null && !request.accountId().isBlank()) {
            account = accountValidator.getAccountAndValidateAccess(AccountId.of(request.accountId()), userId);
            validateAccountActive(account);
            var type = I_OWE.equals(debt.getDirection()) ? TransactionType.EXPENSE : TransactionType.INCOME;
            validateFundsForDebit(account, type, amount);
            applyAccountMovement(account, type, amount);
            transaction = createTransaction(
                    type,
                    amount,
                    paymentDescription(debt),
                    request.note(),
                    userId,
                    account.getId()
            );
            accountRepository.save(account);
            transactionRepository.save(transaction);
        }

        debt.setOutstandingAmount(debt.getOutstandingAmount() - request.amount());
        debt.setStatus(debt.getOutstandingAmount() == 0 ? PAID : OPEN);
        debt.setUpdatedAt(OffsetDateTime.now());
        debtRepository.save(debt);

        var payment = new DebtPaymentEntity();
        payment.setId(UUID.randomUUID());
        payment.setDebt(debt);
        payment.setAccount(account != null ? entityManager.getReference(AccountEntity.class, account.getId().value()) : null);
        payment.setTransaction(transaction != null
                ? entityManager.getReference(TransactionEntity.class, transaction.getId().value())
                : null);
        payment.setAmount(amount.amount());
        payment.setCurrency(amount.currency().code());
        payment.setPaidOn(parseDate(request.paidOn(), LocalDate.now()));
        payment.setNote(blankToNull(request.note()));
        payment.setCreatedAt(OffsetDateTime.now());
        return paymentRepository.save(payment);
    }

    @Transactional
    public void cancel(String debtId) {
        var userId = authenticationRepository.getCurrentUserId();
        var debt = debtRepository.findByIdAndUser_Id(UUID.fromString(debtId), userId.value())
                .orElseThrow(() -> new NotFoundException("No encontramos la deuda.", null));
        debt.setStatus(CANCELED);
        debt.setUpdatedAt(OffsetDateTime.now());
        debtRepository.save(debt);
    }

    @Transactional
    public void delete(String debtId) {
        var userId = authenticationRepository.getCurrentUserId();
        var debt = debtRepository.findByIdAndUser_Id(UUID.fromString(debtId), userId.value())
                .orElseThrow(() -> new NotFoundException("No encontramos la deuda.", null));
        debt.setDeletedAt(OffsetDateTime.now());
        debt.setUpdatedAt(OffsetDateTime.now());
        debtRepository.save(debt);
    }

    private Transaction createTransaction(
            TransactionType type,
            Money amount,
            String description,
            String note,
            com.fyr.finapp.domain.model.user.vo.UserId userId,
            AccountId accountId
    ) {
        return Transaction.create(
                type,
                amount,
                description,
                note,
                Instant.now(),
                userId,
                null,
                accountId,
                null,
                List.of("deuda")
        );
    }

    private void applyAccountMovement(Account account, TransactionType type, Money amount) {
        if (type == TransactionType.INCOME) {
            account.credit(amount);
        } else {
            account.debit(amount);
        }
    }

    private void validateFundsForDebit(Account account, TransactionType type, Money amount) {
        if (type == TransactionType.EXPENSE && !account.hasSufficientFundsForExpense(amount)) {
            throw new ValidationException("No hay saldo suficiente en la cuenta seleccionada.", AccountErrorCode.INSUFFICIENT_FUNDS);
        }
    }

    private void validateAccountActive(Account account) {
        if (account.isArchived()) {
            throw new ValidationException("No puedes usar una cuenta archivada.", AccountErrorCode.ACCOUNT_ARCHIVED);
        }
    }

    private String normalizeDirection(String direction) {
        var value = direction == null ? "" : direction.trim().toUpperCase(Locale.ROOT);
        if (!value.equals(I_OWE) && !value.equals(OWED_TO_ME)) {
            throw new ValidationException("Direccion de deuda invalida.", TransactionErrorCode.INVALID_TYPE);
        }
        return value;
    }

    private String normalizeCurrency(String currency) {
        var value = currency == null || currency.isBlank() ? "COP" : currency.trim().toUpperCase(Locale.ROOT);
        if (!value.matches("^[A-Z]{3}$")) {
            throw new ValidationException("Moneda invalida.", null);
        }
        return value;
    }

    private String requiredText(String value, String message) {
        if (value == null || value.isBlank()) throw new ValidationException(message, null);
        return value.trim();
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private LocalDate parseDate(String value, LocalDate fallback) {
        return value == null || value.isBlank() ? fallback : LocalDate.parse(value);
    }

    private String movementDescription(String direction, String counterparty) {
        return I_OWE.equals(direction)
                ? "Prestamo recibido de " + counterparty
                : "Prestamo a " + counterparty;
    }

    private String paymentDescription(DebtEntity debt) {
        return I_OWE.equals(debt.getDirection())
                ? "Pago de deuda a " + debt.getCounterparty()
                : "Pago recibido de " + debt.getCounterparty();
    }
}
