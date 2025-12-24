package com.growlyt.unit;

import com.growlyt.common.dto.ErrorResponse;
import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.GlobalExceptionHandler;
import com.growlyt.common.exception.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Unit tests for GlobalExceptionHandler.
 * Tests exception handling logic directly without Spring context.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("GlobalExceptionHandler Unit Tests")
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;

    @Mock
    private HttpServletRequest mockRequest;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
        // Common mock setup - some handlers may or may not use these
        when(mockRequest.getRequestURI()).thenReturn("/api/v1/test");
        when(mockRequest.getMethod()).thenReturn("GET");
    }

    @Test
    @DisplayName("ResourceNotFoundException should return 404 with standard error format")
    void resourceNotFoundException_ShouldReturn404() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Test", "id", "123");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleBusinessException(ex, mockRequest);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo("NOT_FOUND");
        assertThat(response.getBody().getMessage()).contains("Test");
    }

    @Test
    @DisplayName("BusinessException should return 400 with error code")
    void businessException_ShouldReturn400() {
        BusinessException ex = new BusinessException("TEST_ERROR", "Test business error");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleBusinessException(ex, mockRequest);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo("TEST_ERROR");
        assertThat(response.getBody().getMessage()).isEqualTo("Test business error");
    }

    @Test
    @DisplayName("BusinessException with custom status should return that status")
    void businessExceptionWithCustomStatus_ShouldReturnCustomStatus() {
        BusinessException ex = new BusinessException("CONFLICT_ERROR", "Resource conflict", HttpStatus.CONFLICT);

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleBusinessException(ex, mockRequest);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo("CONFLICT_ERROR");
    }

    @Test
    @DisplayName("Generic exception should return 500")
    void genericException_ShouldReturn500() {
        RuntimeException ex = new RuntimeException("Unexpected error occurred");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleGenericException(ex, mockRequest);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo("INTERNAL_ERROR");
    }

    @Test
    @DisplayName("Error response should include timestamp")
    void errorResponse_ShouldIncludeTimestamp() {
        BusinessException ex = new BusinessException("TEST_ERROR", "Test business error");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleBusinessException(ex, mockRequest);

        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getTimestamp()).isNotNull();
    }

    @Test
    @DisplayName("Error response should include traceId")
    void errorResponse_ShouldIncludeTraceId() {
        BusinessException ex = new BusinessException("TEST_ERROR", "Test business error");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleBusinessException(ex, mockRequest);

        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getTraceId()).isNotNull();
    }
}
