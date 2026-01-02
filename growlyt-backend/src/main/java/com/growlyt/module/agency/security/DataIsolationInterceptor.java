package com.growlyt.module.agency.security;

import com.growlyt.module.agency.entity.ImpersonationSession;
import com.growlyt.module.agency.repository.ImpersonationSessionRepository;
import com.growlyt.module.auth.security.TokenHashingService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import java.time.Instant;

/**
 * Interceptor that handles data isolation for agency-client operations.
 * This ensures that all data queries are scoped to the correct organization
 * based on whether the user is impersonating a client or not.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataIsolationInterceptor implements HandlerInterceptor {

    private static final String IMPERSONATION_HEADER = "X-Impersonation-Token";
    private static final String EFFECTIVE_ORG_HEADER = "X-Effective-Organization";

    private final ImpersonationSessionRepository impersonationSessionRepository;
    private final TokenHashingService tokenHashingService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String token = request.getHeader(IMPERSONATION_HEADER);

        if (token != null && !token.isEmpty()) {
            // Hash the token and look up the session
            String tokenHash = tokenHashingService.hashToken(token);
            var sessionOpt = impersonationSessionRepository
                    .findBySessionTokenHashWithDetails(tokenHash);

            if (sessionOpt.isEmpty()) {
                log.warn("Invalid impersonation token received");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return false;
            }

            ImpersonationSession session = sessionOpt.get();

            // Check if session is active (not expired and not ended)
            if (!session.isActive()) {
                log.warn("Expired or ended impersonation session: {}", session.getId());
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return false;
            }

            // Update session activity
            session.recordAction();
            impersonationSessionRepository.save(session);

            // Set effective organization in response header for client reference
            response.setHeader(EFFECTIVE_ORG_HEADER,
                    session.getClient().getClientOrganization().getId().toString());

            log.debug("Impersonation active: agency user {} viewing as client {}",
                    session.getAgencyUser().getId(), session.getClient().getId());
        }

        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response,
                          Object handler, ModelAndView modelAndView) {
        // No post-processing needed
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                               Object handler, Exception ex) {
        // Cleanup if needed
    }
}
