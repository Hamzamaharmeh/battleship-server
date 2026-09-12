package hamza.maharmeh.service;

import hamza.maharmeh.dto.RegisterRequest;
import io.jsonwebtoken.Jwt;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class EmailService {
    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    public EmailService(JavaMailSender mailSender,
                        TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    @Async
    public void sendAuthenticationEmail(RegisterRequest request,String code) {
        try {
            String email = request.email();
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom("hamzaabuhmez@gmail.com");
            helper.setTo(email);
            helper.setSubject("Account verification");
            Context context = new Context();
            context.setVariable("username", request.username());
            context.setVariable("code", code);
            String html = templateEngine.process("email",context);
            helper.setText(html, true);
            mailSender.send(message);
        }catch (Exception e) {

            // TODO better exception handling
            e.printStackTrace();
        }
    }
}
