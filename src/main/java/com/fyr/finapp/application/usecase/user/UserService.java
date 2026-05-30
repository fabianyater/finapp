package com.fyr.finapp.application.usecase.user;

import com.fyr.finapp.domain.api.user.CreateUserUseCase;
import com.fyr.finapp.domain.exception.ConflictException;
import com.fyr.finapp.domain.exception.messages.UserErrorMessages;
import com.fyr.finapp.domain.model.account.Account;
import com.fyr.finapp.domain.model.user.User;
import com.fyr.finapp.domain.model.user.UserPreference;
import com.fyr.finapp.domain.model.user.exception.UserErrorCode;
import com.fyr.finapp.domain.model.user.vo.*;
import com.fyr.finapp.domain.spi.account.IAccountRepository;
import com.fyr.finapp.domain.spi.auth.IEncryptionRepository;
import com.fyr.finapp.domain.spi.event.IEventPublisher;
import com.fyr.finapp.domain.spi.user.IUserPreferenceRepository;
import com.fyr.finapp.domain.spi.user.IUserRepository;

import java.util.Map;

public class UserService implements CreateUserUseCase {
    public static final String AT_SYMBOL = "@";
    private final IUserRepository userRepository;
    private final IUserPreferenceRepository userPreferenceRepository;
    private final IAccountRepository accountRepository;
    private final IEncryptionRepository encryptionRepository;
    private final IEventPublisher eventPublisher;

    public UserService(IUserRepository userRepository,
                       IUserPreferenceRepository userPreferenceRepository,
                       IAccountRepository accountRepository,
                       IEncryptionRepository encryptionRepository) {
        this(userRepository, userPreferenceRepository, accountRepository, encryptionRepository, IEventPublisher.noop());
    }

    public UserService(IUserRepository userRepository,
                       IUserPreferenceRepository userPreferenceRepository,
                       IAccountRepository accountRepository,
                       IEncryptionRepository encryptionRepository,
                       IEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.userPreferenceRepository = userPreferenceRepository;
        this.accountRepository = accountRepository;
        this.encryptionRepository = encryptionRepository;
        this.eventPublisher = eventPublisher;
    }


    @Override
    public UserResult create(CreateUserCommand command) {
        Email email = new Email(command.email());

        if (userRepository.existsByEmail(email.value())) {
            throw new ConflictException(
                    UserErrorMessages.EMAIL_ALREADY_EXISTS,
                    UserErrorCode.EMAIL_ALREADY_EXISTS);
        }

        PlainPassword plainPassword = new PlainPassword(command.password());
        PasswordHash hash = encryptionRepository.encode(plainPassword.value());
        String username = email.value().split(AT_SYMBOL)[0];

        User user = new User();
        user.setName(new PersonName(command.name()));
        user.setSurname(new PersonName(command.surname()));
        user.setUsername(new Username(username));
        user.setEmail(email);
        user.setPasswordHash(hash);

        var savedUser = userRepository.save(user);
        var userId = savedUser.getId();

        UserPreference userPreference = UserPreference.defaultFor(userId);

        userPreferenceRepository.save(userPreference);

        setupNewUser(userId);

        eventPublisher.publish(
                "UserRegistered",
                "User",
                userId.value().toString(),
                Map.of("userId", userId.value().toString(), "email", email.value())
        );

        return new UserResult(
                userId.value().toString(),
                email.value()
        );
    }

    private void setupNewUser(UserId userId) {
        createDefaultAccount(userId);
    }

    private void createDefaultAccount(UserId userId) {
        Account defaultAccount = Account.createDefaultAccountForUser(userId);

        accountRepository.save(defaultAccount);
    }
}
