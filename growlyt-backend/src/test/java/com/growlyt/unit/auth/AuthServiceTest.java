package com.growlyt.unit.auth;

import com.growlyt.common.exception.ConflictException;
import com.growlyt.common.exception.UnauthorizedException;
import com.growlyt.common.exception.ForbiddenException;
import com.growlyt.module.auth.dto.*;
import com.growlyt.module.auth.entity.EmailVerificationToken;
import com.growlyt.module.auth.entity.PasswordResetToken;
import com.growlyt.module.auth.entity.Session;
import com.growlyt.module.auth.repository.EmailVerificationTokenRepository;
import com.growlyt.module.auth.repository.PasswordResetTokenRepository;
import com.growlyt.module.auth.repository.SessionRepository;
import com.growlyt.module.auth.security.JwtService;
import com.growlyt.module.auth.security.TokenBlacklistService;
import com.growlyt.module.auth.security.TokenHashingService;
import com.growlyt.module.auth.service.AuthService;
import com.growlyt.module.auth.service.EmailService;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.entity.OrganizationMember;
import com.growlyt.module.organization.entity.Role;
import com.growlyt.module.organization.repository.OrganizationMemberRepository;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.organization.repository.RoleRepository;
import com.growlyt.module.system.service.AuditService;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.entity.UserStatus;
import com.growlyt.module.user.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AuthService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Tests")
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private OrganizationRepository organizationRepository;
    @Mock
    private OrganizationMemberRepository organizationMemberRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private SessionRepository sessionRepository;
    @Mock
    private EmailVerificationTokenRepository emailVerificationTokenRepository;
    @Mock
    private PasswordResetTokenRepository passwordResetTokenRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private TokenHashingService tokenHashingService;
    @Mock
    private TokenBlacklistService tokenBlacklistService;
    @Mock
    private EmailService emailService;
    @Mock
    private AuditService auditService;
    @Mock
    private HttpServletRequest httpServletRequest;

    @InjectMocks
    private AuthService authService;

    private User testUser;
    private Organization testOrganization;
    private Role ownerRole;
    private OrganizationMember testMembership;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(UUID.randomUUID())
                .email("test@example.com")
                .passwordHash("$2a$12$hashedpassword")
                .firstName("Test")
                .lastName("User")
                .status(UserStatus.ACTIVE)
                .emailVerifiedAt(Instant.now())
                .failedLoginAttempts(0)
                .loginCount(0)
                .build();

        testOrganization = Organization.builder()
                .id(UUID.randomUUID())
                .name("Test Org")
                .slug("test-org")
                .build();

        ownerRole = Role.builder()
                .id(UUID.randomUUID())
                .name("OWNER")
                .permissions(List.of("*"))
                .isSystem(true)
                .build();

        testMembership = OrganizationMember.builder()
                .id(UUID.randomUUID())
                .user(testUser)
                .organization(testOrganization)
                .role(ownerRole)
                .isPrimary(true)
                .build();
    }

    @Nested
    @DisplayName("Registration Tests")
    class RegistrationTests {

        @Test
        @DisplayName("Should successfully register new user")
        void shouldRegisterNewUser() {
            // Arrange
            RegisterRequest request = RegisterRequest.builder()
                    .email("new@example.com")
                    .password("SecureP@ss123")
                    .firstName("New")
                    .lastName("User")
                    .organizationName("New Org")
                    .build();

            when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
            when(organizationRepository.existsBySlug(anyString())).thenReturn(false);
            when(passwordEncoder.encode(anyString())).thenReturn("$2a$12$encoded");
            when(userRepository.save(any(User.class))).thenAnswer(inv -> {
                User u = inv.getArgument(0);
                u.setId(UUID.randomUUID());
                return u;
            });
            when(organizationRepository.save(any(Organization.class))).thenAnswer(inv -> {
                Organization o = inv.getArgument(0);
                o.setId(UUID.randomUUID());
                return o;
            });
            when(roleRepository.findOwnerRole()).thenReturn(Optional.of(ownerRole));
            when(organizationMemberRepository.save(any(OrganizationMember.class))).thenAnswer(inv -> inv.getArgument(0));
            when(emailVerificationTokenRepository.save(any(EmailVerificationToken.class))).thenAnswer(inv -> inv.getArgument(0));
            when(tokenHashingService.generateShortToken()).thenReturn("shorttoken");
            when(tokenHashingService.hashToken(anyString())).thenReturn("hashedtoken");

            // Act
            RegisterResponse response = authService.register(request);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getEmail()).isEqualTo("new@example.com");
            assertThat(response.getFirstName()).isEqualTo("New");
            assertThat(response.getLastName()).isEqualTo("User");
            assertThat(response.getStatus()).isEqualTo("PENDING_VERIFICATION");
            assertThat(response.getOrganization()).isNotNull();
            assertThat(response.getOrganization().getName()).isEqualTo("New Org");

            verify(emailService).sendVerificationEmail(anyString(), anyString(), anyString());
            verify(auditService).logAsync(eq("User"), any(UUID.class), eq("CREATE"), isNull(), any());
        }

        @Test
        @DisplayName("Should throw ConflictException for duplicate email")
        void shouldThrowConflictExceptionForDuplicateEmail() {
            // Arrange
            RegisterRequest request = RegisterRequest.builder()
                    .email("existing@example.com")
                    .password("SecureP@ss123")
                    .firstName("New")
                    .lastName("User")
                    .organizationName("New Org")
                    .build();

            when(userRepository.existsByEmailIgnoreCase("existing@example.com")).thenReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> authService.register(request))
                    .isInstanceOf(ConflictException.class)
                    .hasMessageContaining("email already exists");
        }
    }

    @Nested
    @DisplayName("Login Tests")
    class LoginTests {

        @Test
        @DisplayName("Should successfully login user")
        void shouldLoginUser() {
            // Arrange
            LoginRequest request = LoginRequest.builder()
                    .email("test@example.com")
                    .password("correctpassword")
                    .rememberMe(false)
                    .build();

            when(userRepository.findByEmailIgnoreCase("test@example.com")).thenReturn(Optional.of(testUser));
            when(passwordEncoder.matches("correctpassword", testUser.getPasswordHash())).thenReturn(true);
            when(organizationMemberRepository.findByUser_IdAndIsPrimaryTrue(testUser.getId()))
                    .thenReturn(Optional.of(testMembership));
            when(jwtService.generateAccessToken(any(), any(), any(), any(), any())).thenReturn("access-token");
            when(jwtService.generateRefreshToken(any(), any(), anyBoolean())).thenReturn("refresh-token");
            when(jwtService.getRefreshTokenExpirationMillis(anyBoolean())).thenReturn(604800000L);
            when(jwtService.getAccessTokenExpirationSeconds()).thenReturn(900L);
            when(tokenHashingService.generateToken()).thenReturn("raw-refresh-token");
            when(tokenHashingService.hashToken("raw-refresh-token")).thenReturn("hashed-refresh");
            when(sessionRepository.save(any(Session.class))).thenAnswer(inv -> {
                Session s = inv.getArgument(0);
                s.setId(UUID.randomUUID());
                return s;
            });
            when(httpServletRequest.getHeader(anyString())).thenReturn(null);
            when(httpServletRequest.getHeader("User-Agent")).thenReturn("Test Browser");
            when(httpServletRequest.getRemoteAddr()).thenReturn("127.0.0.1");

            // Act
            LoginResponse response = authService.login(request, httpServletRequest);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.getAccessToken()).isEqualTo("access-token");
            assertThat(response.getRefreshToken()).isEqualTo("refresh-token");
            assertThat(response.getTokenType()).isEqualTo("Bearer");
            assertThat(response.getUser()).isNotNull();
            assertThat(response.getUser().getEmail()).isEqualTo("test@example.com");
        }

        @Test
        @DisplayName("Should throw UnauthorizedException for invalid credentials")
        void shouldThrowUnauthorizedExceptionForInvalidCredentials() {
            // Arrange
            LoginRequest request = LoginRequest.builder()
                    .email("test@example.com")
                    .password("wrongpassword")
                    .build();

            when(userRepository.findByEmailIgnoreCase("test@example.com")).thenReturn(Optional.of(testUser));
            when(passwordEncoder.matches("wrongpassword", testUser.getPasswordHash())).thenReturn(false);
            when(userRepository.save(any(User.class))).thenReturn(testUser);

            // Act & Assert
            assertThatThrownBy(() -> authService.login(request, httpServletRequest))
                    .isInstanceOf(UnauthorizedException.class)
                    .hasMessageContaining("Invalid email or password");
        }

        @Test
        @DisplayName("Should throw ForbiddenException for unverified email")
        void shouldThrowForbiddenExceptionForUnverifiedEmail() {
            // Arrange
            testUser.setStatus(UserStatus.PENDING_VERIFICATION);
            testUser.setEmailVerifiedAt(null);

            LoginRequest request = LoginRequest.builder()
                    .email("test@example.com")
                    .password("correctpassword")
                    .build();

            when(userRepository.findByEmailIgnoreCase("test@example.com")).thenReturn(Optional.of(testUser));
            when(passwordEncoder.matches("correctpassword", testUser.getPasswordHash())).thenReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> authService.login(request, httpServletRequest))
                    .isInstanceOf(ForbiddenException.class)
                    .hasMessageContaining("verify your email");
        }

        @Test
        @DisplayName("Should increment failed login attempts on wrong password")
        void shouldIncrementFailedLoginAttempts() {
            // Arrange
            LoginRequest request = LoginRequest.builder()
                    .email("test@example.com")
                    .password("wrongpassword")
                    .build();

            when(userRepository.findByEmailIgnoreCase("test@example.com")).thenReturn(Optional.of(testUser));
            when(passwordEncoder.matches("wrongpassword", testUser.getPasswordHash())).thenReturn(false);

            ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
            when(userRepository.save(userCaptor.capture())).thenReturn(testUser);

            // Act & Assert
            assertThatThrownBy(() -> authService.login(request, httpServletRequest))
                    .isInstanceOf(UnauthorizedException.class);

            User savedUser = userCaptor.getValue();
            assertThat(savedUser.getFailedLoginAttempts()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("Email Verification Tests")
    class EmailVerificationTests {

        @Test
        @DisplayName("Should verify email with valid token")
        void shouldVerifyEmailWithValidToken() {
            // Arrange
            testUser.setStatus(UserStatus.PENDING_VERIFICATION);
            testUser.setEmailVerifiedAt(null);

            EmailVerificationToken token = EmailVerificationToken.builder()
                    .id(UUID.randomUUID())
                    .user(testUser)
                    .tokenHash("hashedtoken")
                    .expiresAt(Instant.now().plusSeconds(3600))
                    .build();

            VerifyEmailRequest request = VerifyEmailRequest.builder()
                    .token("rawtoken")
                    .build();

            when(tokenHashingService.hashToken("rawtoken")).thenReturn("hashedtoken");
            when(emailVerificationTokenRepository.findValidByTokenHash(eq("hashedtoken"), any(Instant.class)))
                    .thenReturn(Optional.of(token));
            when(userRepository.save(any(User.class))).thenReturn(testUser);
            when(emailVerificationTokenRepository.save(any(EmailVerificationToken.class))).thenReturn(token);

            // Act
            var response = authService.verifyEmail(request);

            // Assert
            assertThat(response).containsKey("message");
            assertThat(response).containsKey("user");
        }
    }

    @Nested
    @DisplayName("Password Reset Tests")
    class PasswordResetTests {

        @Test
        @DisplayName("Should send reset email for existing user")
        void shouldSendResetEmailForExistingUser() {
            // Arrange
            ForgotPasswordRequest request = ForgotPasswordRequest.builder()
                    .email("test@example.com")
                    .build();

            when(userRepository.findByEmailIgnoreCase("test@example.com")).thenReturn(Optional.of(testUser));
            when(passwordResetTokenRepository.countRecentByUserId(any(UUID.class), any(Instant.class))).thenReturn(0L);
            when(tokenHashingService.generateShortToken()).thenReturn("shorttoken");
            when(tokenHashingService.hashToken(anyString())).thenReturn("hashedtoken");
            when(passwordResetTokenRepository.save(any(PasswordResetToken.class))).thenAnswer(inv -> inv.getArgument(0));

            // Act
            var response = authService.forgotPassword(request);

            // Assert
            assertThat(response).containsKey("message");
            verify(emailService).sendPasswordResetEmail(eq("test@example.com"), eq("Test"), anyString());
        }

        @Test
        @DisplayName("Should return same response for non-existing user (security)")
        void shouldReturnSameResponseForNonExistingUser() {
            // Arrange
            ForgotPasswordRequest request = ForgotPasswordRequest.builder()
                    .email("nonexistent@example.com")
                    .build();

            when(userRepository.findByEmailIgnoreCase("nonexistent@example.com")).thenReturn(Optional.empty());

            // Act
            var response = authService.forgotPassword(request);

            // Assert
            assertThat(response).containsKey("message");
            verify(emailService, never()).sendPasswordResetEmail(anyString(), anyString(), anyString());
        }

        @Test
        @DisplayName("Should reset password with valid token")
        void shouldResetPasswordWithValidToken() {
            // Arrange
            PasswordResetToken token = PasswordResetToken.builder()
                    .id(UUID.randomUUID())
                    .user(testUser)
                    .tokenHash("hashedtoken")
                    .expiresAt(Instant.now().plusSeconds(3600))
                    .build();

            ResetPasswordRequest request = ResetPasswordRequest.builder()
                    .token("rawtoken")
                    .password("NewSecureP@ss123")
                    .confirmPassword("NewSecureP@ss123")
                    .build();

            when(tokenHashingService.hashToken("rawtoken")).thenReturn("hashedtoken");
            when(passwordResetTokenRepository.findValidByTokenHash(eq("hashedtoken"), any(Instant.class)))
                    .thenReturn(Optional.of(token));
            when(passwordEncoder.encode("NewSecureP@ss123")).thenReturn("$2a$12$newhash");
            when(userRepository.save(any(User.class))).thenReturn(testUser);
            when(passwordResetTokenRepository.save(any(PasswordResetToken.class))).thenReturn(token);

            // Act
            var response = authService.resetPassword(request);

            // Assert
            assertThat(response).containsKey("message");
            verify(sessionRepository).revokeAllByUserId(eq(testUser.getId()), any(Instant.class));
            verify(emailService).sendPasswordChangedNotification(eq("test@example.com"), eq("Test"));
        }
    }

    @Nested
    @DisplayName("Logout Tests")
    class LogoutTests {

        @Test
        @DisplayName("Should logout successfully")
        void shouldLogoutSuccessfully() {
            // Arrange
            doNothing().when(tokenBlacklistService).blacklistToken(anyString());

            // Act
            var response = authService.logout("access-token", testUser.getId());

            // Assert
            assertThat(response).containsKey("message");
            verify(tokenBlacklistService).blacklistToken(eq("access-token"));
        }

        @Test
        @DisplayName("Should logout from all sessions")
        void shouldLogoutFromAllSessions() {
            // Arrange
            doNothing().when(tokenBlacklistService).blacklistToken(anyString());
            when(sessionRepository.revokeAllByUserId(eq(testUser.getId()), any(Instant.class))).thenReturn(3);

            // Act
            var response = authService.logoutAll("access-token", testUser.getId());

            // Assert
            assertThat(response).containsKey("message");
            assertThat(response).containsKey("sessionsRevoked");
            verify(sessionRepository).revokeAllByUserId(eq(testUser.getId()), any(Instant.class));
        }
    }
}
