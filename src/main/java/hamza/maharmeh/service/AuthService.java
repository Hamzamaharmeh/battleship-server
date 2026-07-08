package hamza.maharmeh.service;

import hamza.maharmeh.dto.RegisterRequest;
import hamza.maharmeh.exceptions.EmailExistsException;
import hamza.maharmeh.model.User;
import hamza.maharmeh.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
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

    public String register(RegisterRequest request) {
        if(userRepository.existsById(request.email())) {
            throw new EmailExistsException();
        }
        User user = User.getUnAuthenticatedUser(request.email(),request.username(),passwordEncoder.encode(request.password()));
        emailService.sendAuthenticationEmail(request.email());
    }
}
