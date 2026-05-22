package com.fyr.finapp.adapters.driving.http.admin;

import com.fyr.finapp.adapters.driven.security.user.SecurityUser;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AdminMetricsAccessTest {
    @Test
    void shouldAllowConfiguredAdminEmailIgnoringWhitespaceAndCase() {
        var access = new AdminMetricsAccess("owner@finapp.test, Admin@Finapp.test ");
        var authentication = new UsernamePasswordAuthenticationToken(
                user("admin@finapp.test"),
                null,
                List.of()
        );

        assertThat(access.canRead(authentication)).isTrue();
    }

    @Test
    void shouldDenyUsersOutsideConfiguredEmails() {
        var access = new AdminMetricsAccess("owner@finapp.test");
        var authentication = new UsernamePasswordAuthenticationToken(
                user("member@finapp.test"),
                null,
                List.of()
        );

        assertThat(access.canRead(authentication)).isFalse();
    }

    private SecurityUser user(String email) {
        return new SecurityUser(UUID.randomUUID(), email, "Finapp Admin", email, "hash");
    }
}
