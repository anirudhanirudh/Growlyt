package com.growlyt.unit.onboarding;

import com.growlyt.common.exception.ConflictException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.onboarding.dto.CreateBusinessProfileRequest;
import com.growlyt.module.onboarding.dto.UpdateBusinessProfileRequest;
import com.growlyt.module.onboarding.dto.BusinessProfileResponse;
import com.growlyt.module.onboarding.entity.*;
import com.growlyt.module.onboarding.mapper.BusinessProfileMapper;
import com.growlyt.module.onboarding.repository.BusinessProfileRepository;
import com.growlyt.module.onboarding.repository.IndustryRepository;
import com.growlyt.module.onboarding.service.BusinessProfileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for BusinessProfileService.
 * These tests verify the business logic for profile CRUD operations.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("BusinessProfileService Tests")
class BusinessProfileServiceTest {

    @Mock
    private BusinessProfileRepository businessProfileRepository;

    @Mock
    private IndustryRepository industryRepository;

    @Mock
    private BusinessProfileMapper businessProfileMapper;

    @InjectMocks
    private BusinessProfileService businessProfileService;

    private UUID organizationId;
    private BusinessProfile testProfile;
    private Industry testIndustry;
    private CreateBusinessProfileRequest testCreateRequest;
    private UpdateBusinessProfileRequest testUpdateRequest;
    private BusinessProfileResponse testResponse;

    @BeforeEach
    void setUp() {
        organizationId = UUID.randomUUID();

        testIndustry = Industry.builder()
                .id(UUID.randomUUID())
                .name("Professional Services")
                .slug("professional-services")
                .build();

        testProfile = BusinessProfile.builder()
                .id(UUID.randomUUID())
                .organizationId(organizationId)
                .businessName("Test Business")
                .businessDescription("A test business description")
                .industry(testIndustry)
                .niche("Consulting")
                .businessModel(BusinessModel.B2B)
                .companyStage(CompanyStage.GROWTH)
                .headquartersCity("Austin")
                .headquartersCountry("USA")
                .valueProposition("We help businesses grow")
                .uniqueSellingPoints(List.of("Expert team", "Fast results"))
                .status(ProfileStatus.ACTIVE)
                .onboardingCompleted(false)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        testCreateRequest = CreateBusinessProfileRequest.builder()
                .businessName("Test Business")
                .businessDescription("A test business description")
                .industryId(testIndustry.getId())
                .niche("Consulting")
                .businessModel(BusinessModel.B2B)
                .companyStage(CompanyStage.GROWTH)
                .headquartersCity("Austin")
                .headquartersCountry("USA")
                .valueProposition("We help businesses grow")
                .uniqueSellingPoints(List.of("Expert team", "Fast results"))
                .build();

        testUpdateRequest = UpdateBusinessProfileRequest.builder()
                .businessName("Updated Business Name")
                .businessDescription("Updated description")
                .valueProposition("New value proposition")
                .build();

        testResponse = BusinessProfileResponse.builder()
                .id(testProfile.getId())
                .organizationId(organizationId)
                .businessName("Test Business")
                .businessDescription("A test business description")
                .niche("Consulting")
                .businessModel("B2B")
                .companyStage("GROWTH")
                .valueProposition("We help businesses grow")
                .uniqueSellingPoints(List.of("Expert team", "Fast results"))
                .status("ACTIVE")
                .onboardingCompleted(false)
                .createdAt(testProfile.getCreatedAt())
                .updatedAt(testProfile.getUpdatedAt())
                .build();
    }

    @Nested
    @DisplayName("Get Profile Tests")
    class GetProfileTests {

        @Test
        @DisplayName("Should return business profile for organization")
        void shouldReturnBusinessProfileForOrganization() {
            // Arrange
            when(businessProfileRepository.findActiveByOrganizationId(organizationId))
                    .thenReturn(Optional.of(testProfile));
            when(businessProfileMapper.toResponse(testProfile)).thenReturn(testResponse);

            // Act
            BusinessProfileResponse result = businessProfileService.getProfile(organizationId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getBusinessName()).isEqualTo("Test Business");
            assertThat(result.getOrganizationId()).isEqualTo(organizationId);
            verify(businessProfileRepository).findActiveByOrganizationId(organizationId);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when profile not found")
        void shouldThrowResourceNotFoundExceptionWhenProfileNotFound() {
            // Arrange
            when(businessProfileRepository.findActiveByOrganizationId(organizationId))
                    .thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> businessProfileService.getProfile(organizationId))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Business profile not found");
        }
    }

    @Nested
    @DisplayName("Create Profile Tests")
    class CreateProfileTests {

        @Test
        @DisplayName("Should create business profile successfully")
        void shouldCreateBusinessProfileSuccessfully() {
            // Arrange
            when(businessProfileRepository.existsActiveByOrganizationId(organizationId))
                    .thenReturn(false);
            when(industryRepository.findById(testIndustry.getId())).thenReturn(Optional.of(testIndustry));
            when(businessProfileRepository.save(any(BusinessProfile.class))).thenReturn(testProfile);
            when(businessProfileMapper.toResponse(any(BusinessProfile.class))).thenReturn(testResponse);

            // Act
            BusinessProfileResponse result = businessProfileService.createProfile(testCreateRequest, organizationId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getBusinessName()).isEqualTo("Test Business");
            verify(businessProfileRepository).save(any(BusinessProfile.class));
        }

        @Test
        @DisplayName("Should throw ConflictException when profile already exists")
        void shouldThrowConflictExceptionWhenProfileExists() {
            // Arrange
            when(businessProfileRepository.existsActiveByOrganizationId(organizationId))
                    .thenReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> businessProfileService.createProfile(testCreateRequest, organizationId))
                    .isInstanceOf(ConflictException.class)
                    .hasMessageContaining("already exists");
        }

        @Test
        @DisplayName("Should create profile without industry when industry ID not provided")
        void shouldCreateProfileWithoutIndustryWhenNotProvided() {
            // Arrange
            CreateBusinessProfileRequest requestWithoutIndustry = CreateBusinessProfileRequest.builder()
                    .businessName("Test Business")
                    .businessDescription("A test business")
                    .build();

            when(businessProfileRepository.existsActiveByOrganizationId(organizationId))
                    .thenReturn(false);
            when(businessProfileRepository.save(any(BusinessProfile.class))).thenReturn(testProfile);
            when(businessProfileMapper.toResponse(any(BusinessProfile.class))).thenReturn(testResponse);

            // Act
            BusinessProfileResponse result = businessProfileService.createProfile(requestWithoutIndustry, organizationId);

            // Assert
            assertThat(result).isNotNull();
            verify(industryRepository, never()).findById(any());
        }
    }

    @Nested
    @DisplayName("Update Profile Tests")
    class UpdateProfileTests {

        @Test
        @DisplayName("Should update business profile successfully")
        void shouldUpdateBusinessProfileSuccessfully() {
            // Arrange
            when(businessProfileRepository.findActiveByOrganizationId(organizationId))
                    .thenReturn(Optional.of(testProfile));
            when(businessProfileRepository.save(any(BusinessProfile.class))).thenReturn(testProfile);

            BusinessProfileResponse updatedResponse = BusinessProfileResponse.builder()
                    .id(testProfile.getId())
                    .businessName("Updated Business Name")
                    .businessDescription("Updated description")
                    .valueProposition("New value proposition")
                    .build();
            when(businessProfileMapper.toResponse(any(BusinessProfile.class))).thenReturn(updatedResponse);

            // Act
            BusinessProfileResponse result = businessProfileService.updateProfile(testUpdateRequest, organizationId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getBusinessName()).isEqualTo("Updated Business Name");
            verify(businessProfileRepository).save(any(BusinessProfile.class));
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when updating non-existent profile")
        void shouldThrowResourceNotFoundExceptionWhenUpdatingNonExistentProfile() {
            // Arrange
            when(businessProfileRepository.findActiveByOrganizationId(organizationId))
                    .thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> businessProfileService.updateProfile(testUpdateRequest, organizationId))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("Should update industry when industry ID provided")
        void shouldUpdateIndustryWhenProvided() {
            // Arrange
            UUID newIndustryId = UUID.randomUUID();
            Industry newIndustry = Industry.builder()
                    .id(newIndustryId)
                    .name("Technology")
                    .slug("technology")
                    .build();

            UpdateBusinessProfileRequest updateRequest = UpdateBusinessProfileRequest.builder()
                    .businessName("Test Business")
                    .industryId(newIndustryId)
                    .build();

            when(businessProfileRepository.findActiveByOrganizationId(organizationId))
                    .thenReturn(Optional.of(testProfile));
            when(industryRepository.findById(newIndustryId)).thenReturn(Optional.of(newIndustry));
            when(businessProfileRepository.save(any(BusinessProfile.class))).thenReturn(testProfile);
            when(businessProfileMapper.toResponse(any(BusinessProfile.class))).thenReturn(testResponse);

            // Act
            businessProfileService.updateProfile(updateRequest, organizationId);

            // Assert
            verify(industryRepository).findById(newIndustryId);
            verify(businessProfileRepository).save(any(BusinessProfile.class));
        }
    }

    @Nested
    @DisplayName("Activate Profile Tests")
    class ActivateProfileTests {

        @Test
        @DisplayName("Should activate profile successfully")
        void shouldActivateProfileSuccessfully() {
            // Arrange
            testProfile.setStatus(ProfileStatus.DRAFT);
            when(businessProfileRepository.findActiveByOrganizationId(organizationId))
                    .thenReturn(Optional.of(testProfile));
            when(businessProfileRepository.save(any(BusinessProfile.class))).thenReturn(testProfile);

            BusinessProfileResponse activatedResponse = BusinessProfileResponse.builder()
                    .id(testProfile.getId())
                    .status("ACTIVE")
                    .build();
            when(businessProfileMapper.toResponse(any(BusinessProfile.class))).thenReturn(activatedResponse);

            // Act
            BusinessProfileResponse result = businessProfileService.activateProfile(organizationId);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo("ACTIVE");
            verify(businessProfileRepository).save(any(BusinessProfile.class));
        }
    }

    @Nested
    @DisplayName("Validation Tests")
    class ValidationTests {

        @Test
        @DisplayName("Should handle null optional fields gracefully")
        void shouldHandleNullOptionalFieldsGracefully() {
            // Arrange
            CreateBusinessProfileRequest minimalRequest = CreateBusinessProfileRequest.builder()
                    .businessName("Minimal Business")
                    .build();

            when(businessProfileRepository.existsActiveByOrganizationId(organizationId))
                    .thenReturn(false);
            when(businessProfileRepository.save(any(BusinessProfile.class))).thenReturn(testProfile);
            when(businessProfileMapper.toResponse(any(BusinessProfile.class))).thenReturn(testResponse);

            // Act
            BusinessProfileResponse result = businessProfileService.createProfile(minimalRequest, organizationId);

            // Assert
            assertThat(result).isNotNull();
            verify(businessProfileRepository).save(argThat(profile ->
                profile.getBusinessName().equals("Minimal Business")
            ));
        }
    }
}
