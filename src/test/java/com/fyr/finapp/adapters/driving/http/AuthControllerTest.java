package com.fyr.finapp.adapters.driving.http;

import com.fyr.finapp.adapters.config.DemoAccountGuard;
import com.fyr.finapp.adapters.driving.http.dto.LoginRequest;
import com.fyr.finapp.domain.api.auth.AuthenticateUseCase;
import com.fyr.finapp.domain.api.auth.RequestEmailVerificationUseCase;
import com.fyr.finapp.domain.api.auth.RequestPasswordResetUseCase;
import com.fyr.finapp.domain.api.auth.ResetPasswordUseCase;
import com.fyr.finapp.domain.api.auth.VerifyEmailUseCase;
import com.fyr.finapp.domain.api.auth.AuthenticateUseCase.AuthResult;
import com.fyr.finapp.domain.api.auth.AuthenticateUseCase.LoginCommand;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthenticateUseCase authenticateUseCase;

    @MockitoBean
    private RequestPasswordResetUseCase requestPasswordResetUseCase;

    @MockitoBean
    private ResetPasswordUseCase resetPasswordUseCase;

    @MockitoBean
    private RequestEmailVerificationUseCase requestEmailVerificationUseCase;

    @MockitoBean
    private VerifyEmailUseCase verifyEmailUseCase;

    @MockitoBean
    private DemoAccountGuard demoAccountGuard;

    @Test
    void shouldAuthenticateSuccessfullyWithValidCredentials() throws Exception {
        LoginRequest loginRequest = new LoginRequest("user@example.com", "password123");
        AuthResult authResult = new AuthResult("token123", "", "userId123", loginRequest.email());

        when(authenticateUseCase.authenticate(any(LoginCommand.class))).thenReturn(authResult);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "user@example.com",
                                    "password": "password123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("token123"))
                .andExpect(jsonPath("$.userId").value("userId123"))
                .andExpect(jsonPath("$.email").value("user@example.com"));
    }

    @Test
    void shouldReturnBadRequestForInvalidRequestBody() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "",
                                    "password": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isNotEmpty());
    }

    @Test
    void shouldReturnUnauthorizedWhenAuthenticationFails() throws Exception {
        when(authenticateUseCase.authenticate(any(LoginCommand.class)))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "invaliduser@example.com",
                                    "password": "wrongpassword"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldAcceptPasswordResetRequest() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/auth/password-reset/request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "user@example.com"
                                }
                                """))
                .andExpect(status().isAccepted());
    }

    @Test
    void shouldResetPassword() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/auth/password-reset")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "token": "token123",
                                    "password": "new-password-123"
                                }
                                """))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldAcceptEmailVerificationRequest() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/auth/email-verification/request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "user@example.com"
                                }
                                """))
                .andExpect(status().isAccepted());
    }

    @Test
    void shouldVerifyEmail() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/v1/auth/email-verification")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "token": "token123"
                                }
                                """))
                .andExpect(status().isNoContent());
    }
}
