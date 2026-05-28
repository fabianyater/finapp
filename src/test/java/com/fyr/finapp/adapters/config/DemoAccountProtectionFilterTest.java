package com.fyr.finapp.adapters.config;

import com.fyr.finapp.adapters.driven.security.user.SecurityUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class DemoAccountProtectionFilterTest {
    private final DemoAccountProperties properties = new DemoAccountProperties();
    private final DemoAccountGuard guard = new DemoAccountGuard(properties);
    private final DemoAccountProtectionFilter filter = new DemoAccountProtectionFilter(guard);

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void blocksProtectedActionsForDemoUser() throws Exception {
        authenticateAs("demo@finapp.com");
        var request = new MockHttpServletRequest("DELETE", "/api/v1/accounts/account-1");
        var response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(response.getContentAsString()).contains("DEMO_ACCOUNT_RESTRICTED");
    }

    @Test
    void allowsProductActionsForDemoUser() throws Exception {
        authenticateAs("demo@finapp.com");
        var request = new MockHttpServletRequest("POST", "/api/v1/accounts/account-1/transactions");
        var response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertThat(response.getStatus()).isEqualTo(200);
    }

    @Test
    void allowsProtectedActionsForRegularUsers() throws Exception {
        authenticateAs("user@example.com");
        var request = new MockHttpServletRequest("DELETE", "/api/v1/accounts/account-1");
        var response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertThat(response.getStatus()).isEqualTo(200);
    }

    private void authenticateAs(String email) {
        var user = new SecurityUser(UUID.randomUUID(), email, "Demo User", email, "hash");
        var authentication = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
