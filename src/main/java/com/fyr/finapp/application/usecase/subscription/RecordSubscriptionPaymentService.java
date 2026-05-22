package com.fyr.finapp.application.usecase.subscription;

import com.fyr.finapp.application.usecase.account.AccountValidator;
import com.fyr.finapp.domain.api.subscription.RecordSubscriptionPaymentUseCase;
import com.fyr.finapp.domain.exception.NotFoundException;
import com.fyr.finapp.domain.exception.ValidationException;
import com.fyr.finapp.domain.model.account.exception.AccountErrorCode;
import com.fyr.finapp.domain.model.subscription.SubscriptionId;
import com.fyr.finapp.domain.model.subscription.SubscriptionPayment;
import com.fyr.finapp.domain.model.subscription.SubscriptionStatus;
import com.fyr.finapp.domain.model.transaction.Transaction;
import com.fyr.finapp.domain.shared.vo.TransactionType;
import com.fyr.finapp.domain.spi.account.IAccountRepository;
import com.fyr.finapp.domain.spi.auth.IAuthenticationRepository;
import com.fyr.finapp.domain.spi.subscription.ISubscriptionRepository;
import com.fyr.finapp.domain.spi.transaction.ITransactionRepository;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.time.ZoneOffset;

public class RecordSubscriptionPaymentService implements RecordSubscriptionPaymentUseCase {
    private final IAuthenticationRepository authenticationRepository;
    private final ISubscriptionRepository subscriptionRepository;
    private final ITransactionRepository transactionRepository;
    private final IAccountRepository accountRepository;
    private final AccountValidator accountValidator;

    public RecordSubscriptionPaymentService(
            IAuthenticationRepository authenticationRepository,
            ISubscriptionRepository subscriptionRepository,
            ITransactionRepository transactionRepository,
            IAccountRepository accountRepository,
            AccountValidator accountValidator) {
        this.authenticationRepository = authenticationRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.accountValidator = accountValidator;
    }

    @Override
    @Transactional
    public Result record(String id, Command command) {
        var userId = authenticationRepository.getCurrentUserId();
        var subscription = subscriptionRepository.findById(SubscriptionId.of(id), userId)
                .orElseThrow(() -> new NotFoundException("No encontramos esa suscripcion.", null));
        if (subscription.getStatus() == SubscriptionStatus.CANCELED) {
            throw new ValidationException("No puedes registrar pagos en una suscripcion cancelada.", null);
        }

        var account = accountValidator.getAccountAndValidateAccess(subscription.getAccountId(), userId);
        accountValidator.validateAccountNotArchived(account);
        if (account.getCurrentBalance().subtract(subscription.getAmount()).isNegative()) {
            throw new ValidationException("No hay saldo suficiente para registrar este pago.", AccountErrorCode.INSUFFICIENT_FUNDS);
        }

        var paidDate = command.paidDate() != null && !command.paidDate().isBlank()
                ? LocalDate.parse(command.paidDate())
                : LocalDate.now();
        var dueDate = subscription.getNextDueDate();
        var transaction = Transaction.create(
                TransactionType.EXPENSE,
                subscription.getAmount(),
                subscription.getName(),
                command.note(),
                paidDate.atStartOfDay().toInstant(ZoneOffset.UTC),
                userId,
                subscription.getCategoryId(),
                subscription.getAccountId(),
                null,
                null
        );
        var payment = SubscriptionPayment.paid(
                subscription.getId(),
                transaction.getId(),
                dueDate,
                paidDate,
                subscription.getAmount()
        );

        account.applyTransaction(TransactionType.EXPENSE, subscription.getAmount());
        subscription.markPaid(paidDate);

        transactionRepository.save(transaction);
        accountRepository.save(account);
        subscriptionRepository.savePayment(payment);
        subscriptionRepository.save(subscription);

        return new Result(payment.getId().value().toString(), transaction.getId().value().toString());
    }
}
