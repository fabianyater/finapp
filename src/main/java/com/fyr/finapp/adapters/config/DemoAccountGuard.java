package com.fyr.finapp.adapters.config;

import com.fyr.finapp.domain.exception.ForbiddenException;
import com.fyr.finapp.domain.shared.exception.SharedErrorCode;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class DemoAccountGuard {
    private static final String MESSAGE = "Esta accion esta deshabilitada para el usuario demo.";

    private final DemoAccountProperties properties;

    public DemoAccountGuard(DemoAccountProperties properties) {
        this.properties = properties;
    }

    public boolean isDemoEmail(String email) {
        return properties.isEnabled()
                && email != null
                && email.toLowerCase(Locale.ROOT).equals(properties.getEmail().toLowerCase(Locale.ROOT));
    }

    public void rejectIfDemoEmail(String email) {
        if (isDemoEmail(email)) {
            throw new ForbiddenException(MESSAGE, SharedErrorCode.DEMO_ACCOUNT_RESTRICTED);
        }
    }

    public String message() {
        return MESSAGE;
    }
}
