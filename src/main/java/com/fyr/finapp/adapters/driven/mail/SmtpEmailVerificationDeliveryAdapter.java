package com.fyr.finapp.adapters.driven.mail;

import com.fyr.finapp.domain.spi.auth.IEmailVerificationDeliveryRepository;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RequiredArgsConstructor
public class SmtpEmailVerificationDeliveryAdapter implements IEmailVerificationDeliveryRepository {
    private final JavaMailSender mailSender;
    private final String from;
    private final String verificationUrl;

    @Override
    public void send(String email, String token) {
        try {
            var message = mailSender.createMimeMessage();
            var helper = new MimeMessageHelper(message, StandardCharsets.UTF_8.name());
            helper.setFrom(from);
            helper.setTo(email);
            helper.setSubject("Verifica tu correo de FinApp");
            helper.setText(body(verificationLink(token)), true);
            mailSender.send(message);
        } catch (MessagingException ex) {
            throw new IllegalStateException("Unable to create email verification email", ex);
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
