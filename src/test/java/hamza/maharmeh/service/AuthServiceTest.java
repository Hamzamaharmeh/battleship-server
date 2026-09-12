package hamza.maharmeh.service;

import hamza.maharmeh.dto.LoginRequest;
import hamza.maharmeh.dto.RegisterRequest;
import hamza.maharmeh.dto.VerificationRequest;
import hamza.maharmeh.exceptions.EmailDoesNotExistException;
import hamza.maharmeh.exceptions.EmailUsedAlreadyException;
import hamza.maharmeh.exceptions.VerificationCodeExpired;
import hamza.maharmeh.model.UnverifiedUser;
import hamza.maharmeh.model.User;
import hamza.maharmeh.repository.UnverifiedUserRepository;
import hamza.maharmeh.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private EmailService emailService;
    @Mock
    private UserDetailsService userDetailsService;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private UserRepository userRepository;
    @Mock
    private UnverifiedUserRepository unverifiedUserRepository;

    @Captor
    private ArgumentCaptor<User> userCaptor;
    @Captor
    private ArgumentCaptor<UnverifiedUser> unverifiedUserCaptor;
    @InjectMocks
    private AuthService authService;
    private static String verificationCode = "123456";
    @BeforeEach
    public void setUp() {
        User mockUser = new User("1","test@gmail.com",
                "hamza",
                "a",
                true,
                true,
                true,
                true,
                null,
                null);

        UnverifiedUser unverifiedUser = new UnverifiedUser("unverified@gmail.com","hamza","a",verificationCode);

        UnverifiedUser expiredUser = new UnverifiedUser("expired@gmail.com","hamza","123",verificationCode);
        ReflectionTestUtils.setField(expiredUser,"registrationTime", Instant.now().minus(1, ChronoUnit.DAYS));
        lenient().when(userRepository.existsByEmail("test@gmail.com")).thenReturn(true);
        lenient().when(userRepository.findByEmail("test@gmail.com")).thenReturn(Optional.of(mockUser));

        lenient().when(unverifiedUserRepository.existsByEmail("unverified@gmail.com")).thenReturn(true);
        lenient().when(unverifiedUserRepository.findByEmail("unverified@gmail.com")).thenReturn(Optional.of(unverifiedUser));

        lenient().when(unverifiedUserRepository.existsByEmail("expired@gmail.com")).thenReturn(true);
        lenient().when(unverifiedUserRepository.findByEmail("expired@gmail.com")).thenReturn(Optional.of(expiredUser));

        lenient().doNothing().when(emailService).sendAuthenticationEmail(any(RegisterRequest.class),any(String.class));
        lenient().when(passwordEncoder.encode(any(String.class))).thenReturn("test");
        ReflectionTestUtils.setField(authService,"signupWaitTime",300);
    }

    @Test
    public void testLoggedIn() {
        LoginRequest request1 = new LoginRequest("test@gmail.com","a");
        LoginRequest request2 = new LoginRequest("unverified@gmail.com","a");
        LoginRequest fakeRequest = new LoginRequest("fake@gmail.com","a");
        assertTrue(authService.isLoggedIn(request1));
        assertFalse(authService.isLoggedIn(request2));
        assertFalse(authService.isLoggedIn(fakeRequest));
    }
    @Test
    public void testRegisterWithDuplicateEmail() {
        assertThrows( EmailUsedAlreadyException.class,() -> authService.register(new RegisterRequest("test@gmail.com","hmz","a")));
    }
    @Test
    public void testRegisterUserSuccessfully() {
        RegisterRequest registerRequest = new RegisterRequest("test2@gmail.com","hmz",verificationCode);
        authService.register(registerRequest);
        verify(unverifiedUserRepository).save(unverifiedUserCaptor.capture());
        UnverifiedUser capturedUser = unverifiedUserCaptor.getValue();

        assertEquals("test2@gmail.com", capturedUser.getEmail());
    }

    @Test
    public void testVerifyOnNonExistentEmail() {
        VerificationRequest request = new VerificationRequest("fake@gmail.com",verificationCode);
        assertThrows( EmailDoesNotExistException.class, () -> authService.verify(request));
    }

    @Test
    public void testVerifyOnExpiredCode() {
        VerificationRequest request = new VerificationRequest("expired@gmail.com",verificationCode);
        assertThrows(VerificationCodeExpired.class, () -> authService.verify(request));
    }
    @Test
    public void testSuccessfulVerification() {
        VerificationRequest request = new VerificationRequest("unverified@gmail.com",verificationCode);
        authService.verify(request);
        verify(userRepository).save(userCaptor.capture());

        User capturedUser =  userCaptor.getValue();
        assertTrue(capturedUser.isEnabled());
    }
}
