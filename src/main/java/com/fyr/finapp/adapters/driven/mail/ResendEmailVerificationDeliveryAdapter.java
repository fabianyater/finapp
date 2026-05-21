package com.fyr.finapp.adapters.driven.mail;

import com.fyr.finapp.domain.spi.auth.IEmailVerificationDeliveryRepository;
import com.resend.Resend;
import com.resend.core.exception.ResendException;
import com.resend.services.emails.model.CreateEmailOptions;
import lombok.RequiredArgsConstructor;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RequiredArgsConstructor
public class ResendEmailVerificationDeliveryAdapter implements IEmailVerificationDeliveryRepository {
    private final Resend resend;
    private final String from;
    private final String verificationUrl;

    @Override
    public void send(String email, String token) {
        var options = CreateEmailOptions.builder()
                .from(from)
                .to(email)
                .subject("Verifica tu correo de FinApp")
                .html(body(verificationLink(token)))
                .build();

        try {
            resend.emails().send(options);
        } catch (ResendException ex) {
            throw new IllegalStateException("Unable to send email verification email through Resend", ex);
        }
    }

    private String verificationLink(String token) {
        var separator = verificationUrl.contains("?") ? "&" : "?";
        return verificationUrl + separator + "token=" + URLEncoder.encode(token, StandardCharsets.UTF_8);
    }

    private String body(String link) {
        return """
                <p>Confirma tu correo para activar tu cuenta de FinApp.</p>
                <p><a href="%s">Verificar correo</a></p>
                <p>Este enlace vence en 24 horas y solo se puede usar una vez.</p>
                """.formatted(link);
    }
}
