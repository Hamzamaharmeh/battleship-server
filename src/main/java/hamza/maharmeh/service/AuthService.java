package hamza.maharmeh.service;

import hamza.maharmeh.dto.RegisterRequest;
import hamza.maharmeh.exceptions.EmailExistsException;
import hamza.maharmeh.model.User;
import hamza.maharmeh.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AuthService {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public AuthService(JwtService jwtService,
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder,
            UserRepository userRepository,
            EmailService emailService) {

        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    /**
     * @param request this is the registration dto coming from the client
     */
    public void register(RegisterRequest request) {
        if (userRepository.existsById(request.email())) {
            throw new EmailExistsException();
        }
        log.info("Register request");
        User user = User.getUnAuthenticatedUser(request.email(), request.username(),
                passwordEncoder.encode(request.password()));
        emailService.sendAuthenticationEmail(request.email());
        userRepository.save(user);
    }
}
