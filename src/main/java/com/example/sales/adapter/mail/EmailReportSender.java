package com.example.sales.adapter.mail;

import com.example.sales.port.ReportSender;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EmailReportSender implements ReportSender {
    private final JavaMailSender mailSender;

    public EmailReportSender(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendPdfReport(String subject, String text, byte[] pdfBytes, String filename, List<String> recipients) {
        if (recipients == null || recipients.isEmpty()) {
            throw new IllegalArgumentException("Список отримувачів email порожній");
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(recipients.toArray(new String[0]));
            helper.setSubject(subject);
            helper.setText(text, false);
            helper.addAttachment(filename, new ByteArrayResource(pdfBytes), "application/pdf");
            mailSender.send(message);
        } catch (MessagingException error) {
            throw new IllegalStateException("Не вдалося надіслати email зі звітом", error);
        }
    }
}
