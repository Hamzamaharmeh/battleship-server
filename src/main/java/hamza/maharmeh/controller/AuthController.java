package hamza.maharmeh.controller;

import hamza.maharmeh.dto.LoginRequest;
import hamza.maharmeh.dto.RegisterRequest;
import hamza.maharmeh.dto.VerificationRequest;
import hamza.maharmeh.exceptions.EmailUsedAlreadyException;
import hamza.maharmeh.exceptions.InvalidCodeException;
import hamza.maharmeh.exceptions.VerificationCodeExpired;
import hamza.maharmeh.service.AuthService;
import hamza.maharmeh.service.JwtService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@Slf4j
@CrossOrigin("${frontend.url}")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;
    public AuthController(AuthService authService,
                          JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest){
        if(authService.isLoggedIn(loginRequest)){
            Map<String,String> map = new HashMap<>();
            map.put("jwt",jwtService.buildToken(loginRequest.email()));
            log.info("Successful Login by {}", loginRequest.email());
            return ResponseEntity.ok().body(map);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest registerRequest) {
        authService.register(registerRequest);
        log.info("Successful Register request {}", registerRequest);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyEmail(@RequestBody VerificationRequest verificationRequest) {
        authService.verify(verificationRequest);
        log.info("Successful Verification request {}",verificationRequest);
        return ResponseEntity.ok().build();
    }

    @ExceptionHandler(EmailUsedAlreadyException.class)
    public ResponseEntity<?> handleEmailUsed() {
        return ResponseEntity.status(HttpStatus.CONFLICT).body("Email is used already");
    }

    @ExceptionHandler(VerificationCodeExpired.class)
    public ResponseEntity<?> handleCodeExpiration() {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Verification code has expired");
    }
    @ExceptionHandler(InvalidCodeException.class)
    public ResponseEntity<?> handleInvalidCode() {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Wrong verification code");
    }
}
