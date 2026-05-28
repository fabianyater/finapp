package com.fyr.finapp.adapters.config;

import com.fyr.finapp.adapters.driven.security.user.SecurityUser;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class DemoAccountProtectionFilter extends OncePerRequestFilter {
    private final DemoAccountGuard demoAccountGuard;

    public DemoAccountProtectionFilter(DemoAccountGuard demoAccountGuard) {
        this.demoAccountGuard = demoAccountGuard;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof SecurityUser user)) {
            filterChain.doFilter(request, response);
            return;
        }

        if (!demoAccountGuard.isDemoEmail(user.getEmail()) || !isProtectedDemoAction(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(
                String.format(
                        "{\"status\":\"DEMO_ACCOUNT_RESTRICTED\",\"code\":403,\"message\":\"%s\",\"errors\":{}}",
                        demoAccountGuard.message()
                )
        );
    }

    private boolean isProtectedDemoAction(HttpServletRequest request) {
        String method = request.getMethod();
        String path = request.getRequestURI();

        if (path.equals("/api/v1/users/me")) {
            return method.equals("PATCH") || method.equals("DELETE");
        }

        if (path.equals("/api/v1/users/me/preferences")) {
            return method.equals("PATCH");
        }

        if (path.matches("/api/v1/accounts/[^/]+")) {
            return method.equals("PUT") || method.equals("DELETE");
        }

        if (path.matches("/api/v1/accounts/[^/]+/(archive|unarchive)")) {
            return method.equals("PATCH");
        }

        if (path.matches("/api/v1/accounts/[^/]+/members(/[^/]+)?")) {
            return method.equals("POST") || method.equals("DELETE");
        }

        return false;
    }
}
