package com.fyr.finapp.adapters.driven.mail;

import com.fyr.finapp.domain.spi.auth.IPasswordResetDeliveryRepository;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

import java.nio.charset.StandardCharsets;
import java.net.URLEncoder;

@RequiredArgsConstructor
public class SmtpPasswordResetDeliveryAdapter implements IPasswordResetDeliveryRepository {
    private final JavaMailSender mailSender;
    private final String from;
    private final String resetUrl;

    @Override
    public void send(String email, String token) {
        try {
            var message = mailSender.createMimeMessage();
            var helper = new MimeMessageHelper(message, StandardCharsets.UTF_8.name());
            helper.setFrom(from);
            helper.setTo(email);
            helper.setSubject("Recupera tu contrasena de FinApp");
            helper.setText(body(resetLink(token)), true);
            mailSender.send(message);
        } catch (MessagingException ex) {
            throw new IllegalStateException("Unable to create password reset email", ex);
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
