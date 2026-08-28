package hamza.maharmeh.service;

import io.jsonwebtoken.Jwt;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailService {
    private final JavaMailSender mailSender;
    private final JwtService jwtService;

    public EmailService(JavaMailSender mailSender,
            JwtService jwtService) {
        this.mailSender = mailSender;
        this.jwtService = jwtService;
    }

    public void sendAuthenticationEmail(String email) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom("hamzaabuhmez@gmail.com");
            helper.setTo(email);
            helper.setSubject("Account verification");
            // String token = jwtService.;
            message.setText("Welcome to Hamza!");
            // message.set;
            log.info("BEFORE");
            mailSender.send(message);
            log.info("Email sent");
        } catch (Exception e) {

        }
    }
}
