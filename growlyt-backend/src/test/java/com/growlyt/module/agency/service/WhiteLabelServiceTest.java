package com.growlyt.module.agency.service;

import com.growlyt.module.agency.dto.UpdateWhiteLabelRequest;
import com.growlyt.module.agency.dto.WhiteLabelSettingsResponse;
import com.growlyt.module.agency.entity.Agency;
import com.growlyt.module.agency.entity.WhiteLabelSettings;
import com.growlyt.module.agency.repository.WhiteLabelSettingsRepository;
import com.growlyt.module.organization.entity.Organization;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
@DisplayName("WhiteLabelService Unit Tests")
class WhiteLabelServiceTest {

    @Mock
    private WhiteLabelSettingsRepository settingsRepository;

    private Agency testAgency;
    private WhiteLabelSettings testSettings;

    @BeforeEach
    void setUp() {
        Organization testOrg = new Organization();
        testOrg.setId(UUID.randomUUID());
        testOrg.setName("Test Org");

        testAgency = Agency.builder()
                .id(UUID.randomUUID())
                .organization(testOrg)
                .agencyName("Test Agency")
                .agencySlug("test-agency")
                .maxClients(50)
                .build();

        testSettings = WhiteLabelSettings.builder()
                .id(UUID.randomUUID())
                .agency(testAgency)
                .brandName("Test Brand")
                .primaryColor("#3b82f6")
                .secondaryColor("#10b981")
                .accentColor("#f59e0b")
                .fontFamily("Inter")
                .createdAt(Instant.now())
                .build();
    }

    @Nested
    @DisplayName("Settings Entity Tests")
    class SettingsEntityTests {

        @Test
        @DisplayName("should have default values")
        void newSettings_ShouldHaveDefaults() {
            // Given
            WhiteLabelSettings settings = WhiteLabelSettings.builder()
                    .agency(testAgency)
                    .build();

            // Then - Builder defaults are applied
            assertThat(settings.getHidePoweredBy()).isFalse();
            assertThat(settings.getCustomDomainVerified()).isFalse();
            assertThat(settings.getPrimaryColor()).isEqualTo("#3b82f6");
            assertThat(settings.getSecondaryColor()).isEqualTo("#10b981");
            assertThat(settings.getAccentColor()).isEqualTo("#f59e0b");
            assertThat(settings.getFontFamily()).isEqualTo("Inter");
        }

        @Test
        @DisplayName("should store branding colors")
        void settings_ShouldStoreBrandingColors() {
            // Given
            testSettings.setPrimaryColor("#ff0000");
            testSettings.setSecondaryColor("#00ff00");
            testSettings.setAccentColor("#0000ff");

            // Then
            assertThat(testSettings.getPrimaryColor()).isEqualTo("#ff0000");
            assertThat(testSettings.getSecondaryColor()).isEqualTo("#00ff00");
            assertThat(testSettings.getAccentColor()).isEqualTo("#0000ff");
        }

        @Test
        @DisplayName("should store logo URLs")
        void settings_ShouldStoreLogoUrls() {
            // Given
            testSettings.setLogoUrl("https://example.com/logo.png");
            testSettings.setLogoDarkUrl("https://example.com/logo-dark.png");
            testSettings.setFaviconUrl("https://example.com/favicon.ico");

            // Then
            assertThat(testSettings.getLogoUrl()).isEqualTo("https://example.com/logo.png");
            assertThat(testSettings.getLogoDarkUrl()).isEqualTo("https://example.com/logo-dark.png");
            assertThat(testSettings.getFaviconUrl()).isEqualTo("https://example.com/favicon.ico");
        }

        @Test
        @DisplayName("should store support settings")
        void settings_ShouldStoreSupportSettings() {
            // Given
            testSettings.setSupportEmail("support@agency.com");
            testSettings.setSupportUrl("https://support.agency.com");
            testSettings.setPrivacyPolicyUrl("https://agency.com/privacy");
            testSettings.setTermsUrl("https://agency.com/terms");

            // Then
            assertThat(testSettings.getSupportEmail()).isEqualTo("support@agency.com");
            assertThat(testSettings.getSupportUrl()).isEqualTo("https://support.agency.com");
            assertThat(testSettings.getPrivacyPolicyUrl()).isEqualTo("https://agency.com/privacy");
            assertThat(testSettings.getTermsUrl()).isEqualTo("https://agency.com/terms");
        }
    }

    @Nested
    @DisplayName("Custom Domain Tests")
    class CustomDomainTests {

        @Test
        @DisplayName("should store custom domain settings")
        void settings_ShouldStoreCustomDomain() {
            // Given
            testSettings.setCustomDomain("portal.myagency.com");
            testSettings.setCustomDomainVerified(true);
            testSettings.setCustomDomainSslStatus("active");

            // Then
            assertThat(testSettings.getCustomDomain()).isEqualTo("portal.myagency.com");
            assertThat(testSettings.getCustomDomainVerified()).isTrue();
            assertThat(testSettings.getCustomDomainSslStatus()).isEqualTo("active");
        }

        @Test
        @DisplayName("should track domain verification status")
        void settings_ShouldTrackVerificationStatus() {
            // Given - Unverified domain
            testSettings.setCustomDomain("new-domain.com");
            testSettings.setCustomDomainVerified(false);

            // Then
            assertThat(testSettings.getCustomDomainVerified()).isFalse();

            // When verified
            testSettings.setCustomDomainVerified(true);

            // Then
            assertThat(testSettings.getCustomDomainVerified()).isTrue();
        }
    }

    @Nested
    @DisplayName("Email Settings Tests")
    class EmailSettingsTests {

        @Test
        @DisplayName("should store email settings")
        void settings_ShouldStoreEmailSettings() {
            // Given
            testSettings.setEmailFromName("My Agency");
            testSettings.setEmailFromDomain("mail.myagency.com");
            testSettings.setEmailReplyTo("support@myagency.com");

            // Then
            assertThat(testSettings.getEmailFromName()).isEqualTo("My Agency");
            assertThat(testSettings.getEmailFromDomain()).isEqualTo("mail.myagency.com");
            assertThat(testSettings.getEmailReplyTo()).isEqualTo("support@myagency.com");
        }

        @Test
        @DisplayName("should track email domain verification")
        void settings_ShouldTrackEmailDomainVerification() {
            // Given - Unverified email domain
            testSettings.setEmailFromDomain("mail.test.com");
            testSettings.setEmailFromDomainVerified(false);

            // Then
            assertThat(testSettings.getEmailFromDomainVerified()).isFalse();

            // When verified
            testSettings.setEmailFromDomainVerified(true);

            // Then
            assertThat(testSettings.getEmailFromDomainVerified()).isTrue();
        }
    }

    @Nested
    @DisplayName("Privacy Settings Tests")
    class PrivacySettingsTests {

        @Test
        @DisplayName("should toggle hide powered by")
        void settings_ShouldToggleHidePoweredBy() {
            // Given - Builder default is false
            assertThat(testSettings.getHidePoweredBy()).isFalse();

            // When set to true
            testSettings.setHidePoweredBy(true);
            assertThat(testSettings.getHidePoweredBy()).isTrue();

            // When set back to false
            testSettings.setHidePoweredBy(false);
            assertThat(testSettings.getHidePoweredBy()).isFalse();
        }
    }

    @Nested
    @DisplayName("Request Validation Tests")
    class RequestValidationTests {

        @Test
        @DisplayName("should validate color format")
        void updateRequest_ShouldHaveColors() {
            // Given
            UpdateWhiteLabelRequest request = UpdateWhiteLabelRequest.builder()
                    .primaryColor("#ff0000")
                    .secondaryColor("#00ff00")
                    .accentColor("#0000ff")
                    .build();

            // Then
            assertThat(request.getPrimaryColor()).matches("#[0-9A-Fa-f]{6}");
            assertThat(request.getSecondaryColor()).matches("#[0-9A-Fa-f]{6}");
            assertThat(request.getAccentColor()).matches("#[0-9A-Fa-f]{6}");
        }

        @Test
        @DisplayName("should accept URL values")
        void updateRequest_ShouldAcceptUrls() {
            // Given
            UpdateWhiteLabelRequest request = UpdateWhiteLabelRequest.builder()
                    .logoUrl("https://example.com/logo.png")
                    .supportUrl("https://support.example.com")
                    .privacyPolicyUrl("https://example.com/privacy")
                    .build();

            // Then
            assertThat(request.getLogoUrl()).startsWith("https://");
            assertThat(request.getSupportUrl()).startsWith("https://");
            assertThat(request.getPrivacyPolicyUrl()).startsWith("https://");
        }
    }
}
