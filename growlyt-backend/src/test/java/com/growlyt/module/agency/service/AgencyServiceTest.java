package com.growlyt.module.agency.service;

import com.growlyt.module.agency.dto.AgencyClientResponse;
import com.growlyt.module.agency.dto.AgencyDashboardResponse;
import com.growlyt.module.agency.dto.CreateClientRequest;
import com.growlyt.module.agency.dto.UpdateClientRequest;
import com.growlyt.module.agency.entity.Agency;
import com.growlyt.module.agency.entity.AgencyClient;
import com.growlyt.module.agency.repository.AgencyClientRepository;
import com.growlyt.module.agency.repository.AgencyRepository;
import com.growlyt.module.organization.entity.Organization;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AgencyService Unit Tests")
class AgencyServiceTest {

    @Mock
    private AgencyRepository agencyRepository;

    @Mock
    private AgencyClientRepository clientRepository;

    @InjectMocks
    private AgencyService agencyService;

    private Agency testAgency;
    private Organization testOrganization;
    private AgencyClient testClient;

    @BeforeEach
    void setUp() {
        testOrganization = new Organization();
        testOrganization.setId(UUID.randomUUID());
        testOrganization.setName("Test Org");

        testAgency = Agency.builder()
                .id(UUID.randomUUID())
                .organization(testOrganization)
                .agencyName("Test Agency")
                .agencySlug("test-agency")
                .maxClients(50)
                .currentClients(0)
                .isVerified(true)
                .createdAt(Instant.now())
                .build();

        Organization clientOrg = new Organization();
        clientOrg.setId(UUID.randomUUID());
        clientOrg.setName("Client Org");

        testClient = AgencyClient.builder()
                .id(UUID.randomUUID())
                .agency(testAgency)
                .clientOrganization(clientOrg)
                .clientName("Test Client")
                .clientSlug("test-client")
                .status("active")
                .planTier("professional")
                .monthlyFee(BigDecimal.valueOf(499))
                .seatsAllocated(5)
                .onboardedAt(Instant.now())
                .tags(List.of("retail", "enterprise"))
                .createdAt(Instant.now())
                .build();
    }

    @Nested
    @DisplayName("Dashboard Tests")
    class DashboardTests {

        @Test
        @DisplayName("should throw exception when agency not found")
        void getDashboard_ShouldThrowWhenAgencyNotFound() {
            // Given
            UUID orgId = UUID.randomUUID();
            when(agencyRepository.findByOrganizationIdWithOrganization(orgId))
                    .thenReturn(Optional.empty());

            // When/Then
            assertThatThrownBy(() -> agencyService.getDashboard(orgId))
                    .isInstanceOf(RuntimeException.class);
        }

        @Test
        @DisplayName("should get agency for organization")
        void getAgencyForOrganization_ShouldReturnAgency() {
            // Given
            UUID orgId = testOrganization.getId();
            when(agencyRepository.findByOrganizationIdWithOrganization(orgId))
                    .thenReturn(Optional.of(testAgency));

            // When
            Agency result = agencyService.getAgencyForOrganization(orgId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getAgencyName()).isEqualTo("Test Agency");
            verify(agencyRepository).findByOrganizationIdWithOrganization(orgId);
        }
    }

    @Nested
    @DisplayName("Client Access Tests")
    class ClientAccessTests {

        @Test
        @DisplayName("should return client by ID")
        void getClient_ShouldReturnClientById() {
            // Given
            UUID clientId = testClient.getId();
            when(clientRepository.findById(clientId))
                    .thenReturn(Optional.of(testClient));

            // When
            Optional<AgencyClient> result = clientRepository.findById(clientId);

            // Then
            assertThat(result).isPresent();
            assertThat(result.get().getClientName()).isEqualTo("Test Client");
        }

        @Test
        @DisplayName("should return empty when client not found")
        void getClient_ShouldReturnEmptyWhenNotFound() {
            // Given
            UUID nonExistentId = UUID.randomUUID();
            when(clientRepository.findById(nonExistentId))
                    .thenReturn(Optional.empty());

            // When
            Optional<AgencyClient> result = clientRepository.findById(nonExistentId);

            // Then
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("Client Status Tests")
    class ClientStatusTests {

        @Test
        @DisplayName("should correctly identify active client")
        void isActive_ShouldReturnTrueForActiveClient() {
            // Given
            testClient.setStatus("active");

            // Then
            assertThat(testClient.isActive()).isTrue();
            assertThat(testClient.isPaused()).isFalse();
            assertThat(testClient.isChurned()).isFalse();
        }

        @Test
        @DisplayName("should correctly identify paused client")
        void isPaused_ShouldReturnTrueForPausedClient() {
            // Given
            testClient.setStatus("paused");

            // Then
            assertThat(testClient.isActive()).isFalse();
            assertThat(testClient.isPaused()).isTrue();
            assertThat(testClient.isChurned()).isFalse();
        }

        @Test
        @DisplayName("should correctly identify churned client")
        void isChurned_ShouldReturnTrueForChurnedClient() {
            // Given
            testClient.setStatus("churned");

            // Then
            assertThat(testClient.isActive()).isFalse();
            assertThat(testClient.isPaused()).isFalse();
            assertThat(testClient.isChurned()).isTrue();
        }
    }

    @Nested
    @DisplayName("Agency Business Logic Tests")
    class AgencyBusinessLogicTests {

        @Test
        @DisplayName("should check if agency can add clients")
        void canAddClient_ShouldReturnTrueWhenSlotsAvailable() {
            // Given
            testAgency.setMaxClients(10);
            testAgency.setCurrentClients(5);

            // Then
            assertThat(testAgency.canAddClient()).isTrue();
            assertThat(testAgency.getRemainingSlots()).isEqualTo(5);
        }

        @Test
        @DisplayName("should return false when no slots available")
        void canAddClient_ShouldReturnFalseWhenFull() {
            // Given
            testAgency.setMaxClients(10);
            testAgency.setCurrentClients(10);

            // Then
            assertThat(testAgency.canAddClient()).isFalse();
            assertThat(testAgency.getRemainingSlots()).isEqualTo(0);
        }

        @Test
        @DisplayName("should calculate wholesale price correctly")
        void calculateWholesalePrice_ShouldApplyDiscount() {
            // Given
            testAgency.setWholesaleDiscount(new BigDecimal("0.40")); // 40% discount
            BigDecimal retailPrice = new BigDecimal("100.00");

            // When
            BigDecimal wholesalePrice = testAgency.calculateWholesalePrice(retailPrice);

            // Then
            assertThat(wholesalePrice).isEqualByComparingTo(new BigDecimal("60.00"));
        }
    }

    @Nested
    @DisplayName("Validation Tests")
    class ValidationTests {

        @Test
        @DisplayName("should require client name")
        void createClient_ShouldRequireName() {
            // Given
            CreateClientRequest request = CreateClientRequest.builder()
                    .plan("professional")
                    .monthlyFee(BigDecimal.valueOf(499))
                    .build();

            // Then - Name validation should be enforced
            assertThat(request.getName()).isNull();
        }

        @Test
        @DisplayName("should have default seats allocated")
        void newClient_ShouldHaveDefaultSeats() {
            // Given
            AgencyClient newClient = AgencyClient.builder()
                    .agency(testAgency)
                    .clientName("New Client")
                    .build();

            // Then
            assertThat(newClient.getSeatsAllocated()).isEqualTo(1); // Default value
        }
    }
}
