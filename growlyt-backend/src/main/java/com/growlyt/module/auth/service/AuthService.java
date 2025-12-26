package com.growlyt.module.auth.service;

import com.growlyt.common.exception.*;
import com.growlyt.common.util.SlugUtil;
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
import com.growlyt.module.onboarding.entity.BusinessProfile;
import com.growlyt.module.onboarding.entity.ProfileSourceType;
import com.growlyt.module.onboarding.entity.ProfileStatus;
import com.growlyt.module.onboarding.repository.BusinessProfileRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.entity.OrganizationMember;
import com.growlyt.module.organization.entity.Role;
import com.growlyt.module.organization.entity.SubscriptionStatus;
import com.growlyt.module.organization.repository.OrganizationMemberRepository;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.organization.repository.RoleRepository;
import com.growlyt.module.system.service.AuditService;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.entity.UserStatus;
import com.growlyt.module.user.repository.UserRepository;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Service for authentication operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository organizationMemberRepository;
    private final RoleRepository roleRepository;
    private final SessionRepository sessionRepository;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final BusinessProfileRepository businessProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenHashingService tokenHashingService;
    private final TokenBlacklistService tokenBlacklistService;
    private final EmailService emailService;
    private final AuditService auditService;

    // Rate limit: 3 verification emails per hour
    private static final int VERIFICATION_EMAIL_RATE_LIMIT = 3;
    // Rate limit: 3 password reset emails per hour
    private static final int PASSWORD_RESET_RATE_LIMIT = 3;

    /**
     * Register a new user with organization.
     */
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        log.info("Registering new user: {}", request.getEmail());

        // Check if email already exists
        if (userRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new ConflictException("User with this email already exists");
        }

        // Create user
        User user = User.builder()
                .email(request.getEmail().toLowerCase().trim())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName().trim())
                .lastName(request.getLastName().trim())
                .status(UserStatus.PENDING_VERIFICATION)
                .build();
        user = userRepository.save(user);

        // Create organization
        String slug = generateUniqueSlug(request.getOrganizationName());
        Organization organization = Organization.builder()
                .name(request.getOrganizationName().trim())
                .slug(slug)
                .industry(request.getIndustry())
                .companySize(request.getCompanySize())
                .timezone(request.getTimezone() != null ? request.getTimezone() : "UTC")
                .subscriptionStatus(SubscriptionStatus.TRIALING)
                .trialEndsAt(Instant.now().plus(14, ChronoUnit.DAYS))
                .build();
        organization = organizationRepository.save(organization);

        // Get OWNER role
        Role ownerRole = roleRepository.findOwnerRole()
                .orElseThrow(() -> new ServiceUnavailableException("System roles not configured"));

        // Create organization membership
        OrganizationMember membership = OrganizationMember.builder()
                .organization(organization)
                .user(user)
                .role(ownerRole)
                .isPrimary(true)
                .acceptedAt(Instant.now()) // Owner is auto-accepted
                .build();
        organizationMemberRepository.save(membership);

        // Create initial business profile
        BusinessProfile businessProfile = BusinessProfile.builder()
                .organization(organization)
                .businessName(request.getOrganizationName().trim())
                .status(ProfileStatus.DRAFT)
                .sourceType(ProfileSourceType.MANUAL)
                .onboardingCompleted(false)
                .onboardingStep(1)
                .build();
        businessProfileRepository.save(businessProfile);

        // Generate verification token
        String token = tokenHashingService.generateShortToken();
        EmailVerificationToken verificationToken = EmailVerificationToken.builder()
                .user(user)
                .tokenHash(tokenHashingService.hashToken(token))
                .expiresAt(Instant.now().plus(24, ChronoUnit.HOURS))
                .build();
        emailVerificationTokenRepository.save(verificationToken);

        // Send verification email asynchronously
        emailService.sendVerificationEmail(user.getEmail(), user.getFirstName(), token);

        // Audit log
        auditService.logAsync("User", user.getId(), "CREATE", null, Map.of(
                "email", user.getEmail(),
                "organizationId", organization.getId().toString()
        ));

        log.info("User registered successfully: {}", user.getId());

        return RegisterResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .status(user.getStatus().name())
                .organization(RegisterResponse.OrganizationInfo.builder()
                        .id(organization.getId())
                        .name(organization.getName())
                        .slug(organization.getSlug())
                        .build())
                .createdAt(user.getCreatedAt())
                .build();
    }

    /**
     * Verify user email.
     */
    @Transactional
    public Map<String, Object> verifyEmail(VerifyEmailRequest request) {
        log.info("Verifying email with token");

        String tokenHash = tokenHashingService.hashToken(request.getToken());
        EmailVerificationToken verificationToken = emailVerificationTokenRepository
                .findValidByTokenHash(tokenHash, Instant.now())
                .orElseThrow(() -> new BusinessException("INVALID_TOKEN", "Verification token is invalid or expired"));

        User user = verificationToken.getUser();

        // Mark token as used
        verificationToken.markUsed();
        emailVerificationTokenRepository.save(verificationToken);

        // Verify user email
        user.verifyEmail();
        userRepository.save(user);

        // Audit log
        auditService.logAsync("User", user.getId(), "ACCESS", null,
                Map.of("action", "EMAIL_VERIFIED"));

        log.info("Email verified for user: {}", user.getId());

        return Map.of(
                "message", "Email verified successfully",
                "user", Map.of(
                        "id", user.getId(),
                        "email", user.getEmail(),
                        "status", user.getStatus().name()
                )
        );
    }

    /**
     * Resend verification email.
     */
    @Transactional
    public Map<String, String> resendVerificationEmail(ResendVerificationRequest request) {
        log.info("Resending verification email to: {}", request.getEmail());

        User user = userRepository.findByEmailIgnoreCase(request.getEmail())
                .orElse(null);

        // Always return success message for security (don't reveal if email exists)
        if (user == null || user.isEmailVerified()) {
            return Map.of("message", "Verification email sent");
        }

        // Check rate limit
        Instant oneHourAgo = Instant.now().minus(1, ChronoUnit.HOURS);
        long recentCount = emailVerificationTokenRepository.countRecentByUserId(user.getId(), oneHourAgo);
        if (recentCount >= VERIFICATION_EMAIL_RATE_LIMIT) {
            throw new RateLimitExceededException("Too many verification requests. Please try again later.", 3600);
        }

        // Mark previous tokens as used
        emailVerificationTokenRepository.markPreviousTokensUsed(user.getId(), Instant.now());

        // Generate new token
        String token = tokenHashingService.generateShortToken();
        EmailVerificationToken verificationToken = EmailVerificationToken.builder()
                .user(user)
                .tokenHash(tokenHashingService.hashToken(token))
                .expiresAt(Instant.now().plus(24, ChronoUnit.HOURS))
                .build();
        emailVerificationTokenRepository.save(verificationToken);

        // Send email
        emailService.sendVerificationEmail(user.getEmail(), user.getFirstName(), token);

        return Map.of("message", "Verification email sent");
    }

    /**
     * Login user.
     */
    @Transactional
    public LoginResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        log.info("Login attempt for: {}", request.getEmail());

        User user = userRepository.findByEmailIgnoreCase(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        // Check if account is locked
        if (user.isLocked()) {
            throw new ForbiddenException("Account locked due to too many failed attempts. Try again in 15 minutes.");
        }

        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            user.recordFailedLogin();
            userRepository.save(user);

            auditService.logAsync("User", user.getId(), "ACCESS",
                    null, Map.of("action", "LOGIN_FAILED", "reason", "invalid_password"));

            throw new UnauthorizedException("Invalid email or password");
        }

        // Check email verification
        if (!user.isEmailVerified()) {
            throw new ForbiddenException("Please verify your email before logging in");
        }

        // Check account status
        if (user.getStatus() == UserStatus.SUSPENDED) {
            throw new ForbiddenException("Your account has been suspended");
        }

        // Get primary organization membership
        OrganizationMember membership = organizationMemberRepository
                .findByUser_IdAndIsPrimaryTrue(user.getId())
                .orElseGet(() -> organizationMemberRepository.findByUser_Id(user.getId()).stream()
                        .findFirst()
                        .orElseThrow(() -> new BusinessException("NO_ORGANIZATION", "User has no organization membership")));

        Organization organization = membership.getOrganization();
        Role role = membership.getRole();

        // Record successful login
        user.recordSuccessfulLogin();
        userRepository.save(user);

        // Create session
        String refreshTokenRaw = tokenHashingService.generateToken();
        Session session = Session.builder()
                .user(user)
                .refreshTokenHash(tokenHashingService.hashToken(refreshTokenRaw))
                .ipAddress(getClientIp(httpRequest))
                .userAgent(httpRequest.getHeader("User-Agent"))
                .deviceInfo(buildDeviceInfo(httpRequest))
                .expiresAt(Instant.now().plusMillis(
                        jwtService.getRefreshTokenExpirationMillis(Boolean.TRUE.equals(request.getRememberMe()))))
                .build();
        session = sessionRepository.save(session);

        // Generate tokens
        String accessToken = jwtService.generateAccessToken(
                user.getId(),
                user.getEmail(),
                organization.getId(),
                role.getName(),
                role.getPermissions()
        );
        String refreshToken = jwtService.generateRefreshToken(
                user.getId(),
                session.getId(),
                Boolean.TRUE.equals(request.getRememberMe())
        );

        // Audit log
        auditService.logAsync("User", user.getId(), "ACCESS",
                null, Map.of("action", "LOGIN", "ip", getClientIp(httpRequest)));

        log.info("User logged in successfully: {}", user.getId());

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getAccessTokenExpirationSeconds())
                .user(LoginResponse.UserInfo.builder()
                        .id(user.getId())
                        .email(user.getEmail())
                        .firstName(user.getFirstName())
                        .lastName(user.getLastName())
                        .avatarUrl(user.getAvatarUrl())
                        .status(user.getStatus().name())
                        .organization(LoginResponse.OrganizationContext.builder()
                                .id(organization.getId())
                                .name(organization.getName())
                                .slug(organization.getSlug())
                                .role(role.getName())
                                .permissions(role.getPermissions())
                                .build())
                        .build())
                .organization(LoginResponse.OrganizationInfo.builder()
                        .id(organization.getId())
                        .name(organization.getName())
                        .slug(organization.getSlug())
                        .logoUrl(organization.getLogoUrl())
                        .subscriptionTier(organization.getSubscriptionTier() != null ? organization.getSubscriptionTier().name() : "FREE")
                        .subscriptionStatus(organization.getSubscriptionStatus() != null ? organization.getSubscriptionStatus().name() : "ACTIVE")
                        .membersCount(0)
                        .sitesCount(0)
                        .build())
                .build();
    }

    /**
     * Refresh access token.
     */
    @Transactional
    public TokenRefreshResponse refreshToken(TokenRefreshRequest request) {
        log.debug("Refreshing token");

        try {
            // Validate refresh token
            if (!jwtService.isRefreshToken(request.getRefreshToken())) {
                throw new UnauthorizedException("Invalid refresh token");
            }

            UUID userId = jwtService.extractUserId(request.getRefreshToken());
            UUID sessionId = jwtService.extractSessionId(request.getRefreshToken());

            // Find active session
            Session session = sessionRepository.findById(sessionId)
                    .orElseThrow(() -> new UnauthorizedException("Session not found"));

            if (!session.isActive()) {
                throw new UnauthorizedException("Session is expired or revoked");
            }

            if (!session.getUser().getId().equals(userId)) {
                throw new UnauthorizedException("Token mismatch");
            }

            User user = session.getUser();

            // Get organization membership
            OrganizationMember membership = organizationMemberRepository
                    .findByUser_IdAndIsPrimaryTrue(user.getId())
                    .orElseGet(() -> organizationMemberRepository.findByUser_Id(user.getId()).stream()
                            .findFirst()
                            .orElseThrow(() -> new BusinessException("NO_ORGANIZATION", "User has no organization")));

            Organization organization = membership.getOrganization();
            Role role = membership.getRole();

            // Rotate refresh token
            String newRefreshTokenRaw = tokenHashingService.generateToken();
            session.setRefreshTokenHash(tokenHashingService.hashToken(newRefreshTokenRaw));
            session.setExpiresAt(Instant.now().plusMillis(jwtService.getRefreshTokenExpirationMillis(false)));
            sessionRepository.save(session);

            // Generate new tokens
            String accessToken = jwtService.generateAccessToken(
                    user.getId(),
                    user.getEmail(),
                    organization.getId(),
                    role.getName(),
                    role.getPermissions()
            );
            String refreshToken = jwtService.generateRefreshToken(user.getId(), session.getId(), false);

            return TokenRefreshResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .tokenType("Bearer")
                    .expiresIn(jwtService.getAccessTokenExpirationSeconds())
                    .build();

        } catch (ExpiredJwtException e) {
            throw new UnauthorizedException("Refresh token has expired");
        } catch (JwtException e) {
            throw new UnauthorizedException("Invalid refresh token");
        }
    }

    /**
     * Logout current session.
     */
    @Transactional
    public Map<String, String> logout(String accessToken, UUID userId) {
        log.info("Logging out user: {}", userId);

        // Blacklist the access token
        if (accessToken != null) {
            tokenBlacklistService.blacklistToken(accessToken);
        }

        // Audit log
        auditService.logAsync("User", userId, "ACCESS", null,
                Map.of("action", "LOGOUT"));

        return Map.of("message", "Logged out successfully");
    }

    /**
     * Logout from all sessions.
     */
    @Transactional
    public Map<String, Object> logoutAll(String accessToken, UUID userId) {
        log.info("Logging out all sessions for user: {}", userId);

        // Blacklist current access token
        if (accessToken != null) {
            tokenBlacklistService.blacklistToken(accessToken);
        }

        // Revoke all sessions
        int revokedCount = sessionRepository.revokeAllByUserId(userId, Instant.now());

        // Audit log
        auditService.logAsync("User", userId, "ACCESS",
                null, Map.of("action", "LOGOUT_ALL", "sessionsRevoked", String.valueOf(revokedCount)));

        return Map.of(
                "message", "Logged out from all devices",
                "sessionsRevoked", revokedCount
        );
    }

    /**
     * Request password reset.
     */
    @Transactional
    public Map<String, String> forgotPassword(ForgotPasswordRequest request) {
        log.info("Password reset requested for: {}", request.getEmail());

        User user = userRepository.findByEmailIgnoreCase(request.getEmail()).orElse(null);

        // Always return same response for security
        String message = "If an account exists with this email, a password reset link has been sent";

        if (user == null) {
            return Map.of("message", message);
        }

        // Check rate limit
        Instant oneHourAgo = Instant.now().minus(1, ChronoUnit.HOURS);
        long recentCount = passwordResetTokenRepository.countRecentByUserId(user.getId(), oneHourAgo);
        if (recentCount >= PASSWORD_RESET_RATE_LIMIT) {
            // Still return success message for security
            return Map.of("message", message);
        }

        // Mark previous tokens as used
        passwordResetTokenRepository.markPreviousTokensUsed(user.getId(), Instant.now());

        // Generate token
        String token = tokenHashingService.generateShortToken();
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .user(user)
                .tokenHash(tokenHashingService.hashToken(token))
                .expiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                .build();
        passwordResetTokenRepository.save(resetToken);

        // Send email
        emailService.sendPasswordResetEmail(user.getEmail(), user.getFirstName(), token);

        // Audit log
        auditService.logAsync("User", user.getId(), "ACCESS", null,
                Map.of("action", "PASSWORD_RESET_REQUESTED"));

        return Map.of("message", message);
    }

    /**
     * Reset password with token.
     */
    @Transactional
    public Map<String, String> resetPassword(ResetPasswordRequest request) {
        log.info("Resetting password with token");

        // Validate password confirmation
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new ValidationException("Passwords do not match");
        }

        String tokenHash = tokenHashingService.hashToken(request.getToken());
        PasswordResetToken resetToken = passwordResetTokenRepository
                .findValidByTokenHash(tokenHash, Instant.now())
                .orElseThrow(() -> new BusinessException("INVALID_TOKEN", "Reset token is invalid or expired"));

        User user = resetToken.getUser();

        // Mark token as used
        resetToken.markUsed();
        passwordResetTokenRepository.save(resetToken);

        // Update password
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setPasswordChangedAt(Instant.now());
        userRepository.save(user);

        // Revoke all sessions
        sessionRepository.revokeAllByUserId(user.getId(), Instant.now());

        // Send notification email
        emailService.sendPasswordChangedNotification(user.getEmail(), user.getFirstName());

        // Audit log
        auditService.logAsync("User", user.getId(), "UPDATE", null,
                Map.of("action", "PASSWORD_RESET"));

        log.info("Password reset successfully for user: {}", user.getId());

        return Map.of("message", "Password reset successfully");
    }

    /**
     * Generate unique slug for organization.
     */
    private String generateUniqueSlug(String name) {
        String baseSlug = SlugUtil.slugify(name);
        String slug = baseSlug;
        int counter = 1;

        while (organizationRepository.existsBySlug(slug)) {
            slug = baseSlug + "-" + counter++;
        }

        return slug;
    }

    /**
     * Get client IP address from request.
     */
    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    /**
     * Build device info from request headers.
     */
    private Map<String, Object> buildDeviceInfo(HttpServletRequest request) {
        Map<String, Object> deviceInfo = new HashMap<>();
        deviceInfo.put("userAgent", request.getHeader("User-Agent"));
        deviceInfo.put("acceptLanguage", request.getHeader("Accept-Language"));
        return deviceInfo;
    }
}
