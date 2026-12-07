package com.cefet.backend.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.cefet.backend.exception.BusinessException;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    @Value("${app.email.modo:console}")
    private String modo;

    @Value("${app.email.remetente:no-reply@testroom.com}")
    private String remetente;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    public void enviarCodigoVerificacao(String destino, String codigo, int minutos) {
        if (!"smtp".equalsIgnoreCase(modo)) {
            log.info("[E-MAIL CONSOLE] Para: {} | Código de confirmação: {}", destino, codigo);
            return;
        }
        if (mailSender == null) {
            throw new IllegalStateException(
                    "app.email.modo=smtp, mas o SMTP não está configurado (spring.mail.*).");
        }

        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(remetente);
        msg.setTo(destino);
        msg.setSubject("Testroom - código de confirmação");
        msg.setText("Seu código de confirmação do Testroom é: " + codigo + "\n\n"
                + "Ele expira em " + minutos + " minutos.\n"
                + "Se você não criou esta conta, ignore este e-mail.");
        try {
            mailSender.send(msg);
        } catch (MailException e) {
            throw new BusinessException(
                    "Não foi possível enviar o código para " + destino + ". Confira o endereço de e-mail.");
        }
    }
}
