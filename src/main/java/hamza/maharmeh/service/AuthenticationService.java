package hamza.maharmeh.service;

import hamza.maharmeh.model.User;
import hamza.maharmeh.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationService {

    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    public AuthenticationService(UserRepository userRepository,
                                 PasswordEncoder encoder,
                                 UserDetailsService userDetailsService,
                                 AuthenticationManager authenticationManager) {
        this.userDetailsService = userDetailsService;
        this.userRepository = userRepository;
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = encoder;
    }
    public void login(String username,String password) {
        var token = new UsernamePasswordAuthenticationToken(username,password);
        authenticationManager.authenticate(token);
    }
    public void register(String username, String password) {
        if(userRepository.existsByUsername(username)) {
            // throw some exception
        }
        User user = new User(username, passwordEncoder.encode(password),0,0);
        userRepository.save(user);
    }
}
