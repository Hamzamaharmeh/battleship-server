package hamza.maharmeh.service;

import hamza.maharmeh.dto.LoginRequest;
import hamza.maharmeh.dto.RegisterRequest;
import hamza.maharmeh.dto.VerificationRequest;
import hamza.maharmeh.exceptions.EmailDoesNotExistException;
import hamza.maharmeh.exceptions.EmailUsedAlreadyException;
import hamza.maharmeh.exceptions.InvalidCodeException;
import hamza.maharmeh.exceptions.VerificationCodeExpired;
import hamza.maharmeh.model.UnverifiedUser;
import hamza.maharmeh.model.User;
import hamza.maharmeh.repository.UnverifiedUserRepository;
import hamza.maharmeh.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Random;

@Service
@Slf4j
public class AuthService {

    @Value("${signup.wait.time.seconds}")
    private int signupWaitTime;
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final UnverifiedUserRepository unverifiedUserRepository;
    private final EmailService emailService;

    public AuthService(UserDetailsService userDetailsService,
            UnverifiedUserRepository unverifiedUserRepository,
            PasswordEncoder passwordEncoder,
            UserRepository userRepository,
            EmailService emailService) {

        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.unverifiedUserRepository = unverifiedUserRepository;
    }

    public boolean isLoggedIn(LoginRequest loginRequest) {
        var user = userRepository.findByEmail(loginRequest.email());
        return user.isPresent() && user.get().isEnabled();
    }
    /**
     * @param request this is the registration dto coming from the client
     */
    public void register(RegisterRequest request) {
        if(userRepository.existsByEmail(request.email())) {
            throw new EmailUsedAlreadyException();
        }
        var u = unverifiedUserRepository.findByEmail(request.email());
        Instant current = Instant.now();
        if(u.isEmpty() ||
        current.isBefore(u.get().getRegistrationTime().plusSeconds(signupWaitTime))) {
            String code = generateVerificationCode();
            emailService.sendAuthenticationEmail(request, code);
            UnverifiedUser user = new UnverifiedUser(request.email(),request.username(),passwordEncoder.encode(request.password()),code);
            unverifiedUserRepository.save(user);
        }else {
            throw new EmailUsedAlreadyException();
        }
    }

    public void verify(VerificationRequest request) {
        String email = request.email();
        var user = unverifiedUserRepository.findByEmail(email)
                .orElseThrow(EmailDoesNotExistException::new);
        if(user.getRegistrationTime().plusSeconds(signupWaitTime).isBefore(Instant.now())) {
            throw new VerificationCodeExpired();
        }
        if(!user.getVerificationCode().equals(request.code())) {
            throw new InvalidCodeException();
        }
        var loggedUser = User.getLoggedInUser(user.getEmail(),user.getUsername(),user.getHashedPassword());
        userRepository.save(loggedUser);
        unverifiedUserRepository.delete(user);
    }

    private String generateVerificationCode() {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for(int i =0 ; i < 6; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }
}
