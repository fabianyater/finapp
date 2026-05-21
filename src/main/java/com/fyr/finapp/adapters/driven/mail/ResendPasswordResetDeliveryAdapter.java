package com.fyr.finapp.adapters.driven.mail;

import com.fyr.finapp.domain.spi.auth.IPasswordResetDeliveryRepository;
import com.resend.Resend;
import com.resend.core.exception.ResendException;
import com.resend.services.emails.model.CreateEmailOptions;
import lombok.RequiredArgsConstructor;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RequiredArgsConstructor
public class ResendPasswordResetDeliveryAdapter implements IPasswordResetDeliveryRepository {
    private final Resend resend;
    private final String from;
    private final String resetUrl;

    @Override
    public void send(String email, String token) {
        var options = CreateEmailOptions.builder()
                .from(from)
                .to(email)
                .subject("Recupera tu contrasena de FinApp")
                .html(body(resetLink(token)))
                .build();

        try {
            resend.emails().send(options);
        } catch (ResendException ex) {
            throw new IllegalStateException("Unable to send password reset email through Resend", ex);
        }
    }

    private String resetLink(String token) {
        var separator = resetUrl.contains("?") ? "&" : "?";
        return resetUrl + separator + "token=" + URLEncoder.encode(token, StandardCharsets.UTF_8);
    }

    private String body(String resetLink) {
        return """
                <p>Recibimos una solicitud para recuperar tu contrasena de FinApp.</p>
                <p><a href="%s">Crear una nueva contrasena</a></p>
                <p>Este enlace vence en 1 hora y solo se puede usar una vez.</p>
                <p>Si no pediste este cambio, ignora este correo.</p>
                """.formatted(resetLink);
    }
}
