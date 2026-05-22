package com.fyr.finapp.domain.model.account.vo;

import com.fyr.finapp.domain.exception.ValidationException;
import com.fyr.finapp.domain.model.account.exception.AccountErrorCode;

import static com.fyr.finapp.domain.model.account.AccountConstraints.ACCOUNT_NAME_MAX_LENGTH;

public record AccountName(String value) {
    public AccountName {
        if (value == null || value.isBlank()) {
            throw new ValidationException("Escribe el nombre de la cuenta.", AccountErrorCode.NAME_REQUIRED);
        }

        String trimmed = value.trim();
        if (trimmed.length() > ACCOUNT_NAME_MAX_LENGTH) {
            throw new ValidationException(
                    "El nombre de la cuenta no puede superar " + ACCOUNT_NAME_MAX_LENGTH + " caracteres.",
                    AccountErrorCode.NAME_TOO_LONG
            );
        }

        value = trimmed;
    }

    public static AccountName of(String name) {
        return new AccountName(name);
    }
}
