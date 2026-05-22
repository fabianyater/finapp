package com.fyr.finapp.adapters.driving.http.admin;

import com.fyr.finapp.adapters.driven.security.user.SecurityUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Component("adminMetricsAccess")
public class AdminMetricsAccess {
    private final Set<String> emails;

    public AdminMetricsAccess(@Value("${admin.metrics.emails:}") String configuredEmails) {
        this.emails = Arrays.stream(configuredEmails.split(","))
                .map(String::trim)
                .filter(email -> !email.isBlank())
                .map(email -> email.toLowerCase(Locale.ROOT))
                .collect(Collectors.toUnmodifiableSet());
    }

    public boolean canRead(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof SecurityUser user)) {
            return false;
        }

        return emails.contains(user.getEmail().toLowerCase(Locale.ROOT));
    }
}
