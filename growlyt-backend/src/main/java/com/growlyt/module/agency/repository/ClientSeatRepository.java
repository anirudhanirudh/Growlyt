package com.growlyt.module.agency.repository;

import com.growlyt.module.agency.entity.ClientSeat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ClientSeat entities.
 */
@Repository
public interface ClientSeatRepository extends JpaRepository<ClientSeat, UUID> {

    /**
     * Find all seats for a client.
     */
    List<ClientSeat> findByClientId(UUID clientId);

    /**
     * Find active seats for a client.
     */
    List<ClientSeat> findByClientIdAndStatus(UUID clientId, String status);

    /**
     * Find seat by email.
     */
    Optional<ClientSeat> findByClientIdAndEmail(UUID clientId, String email);

    /**
     * Find seat by user.
     */
    Optional<ClientSeat> findByClientIdAndUserId(UUID clientId, UUID userId);

    /**
     * Find seat by invitation token.
     */
    Optional<ClientSeat> findByInvitationTokenHash(String tokenHash);

    /**
     * Check if email is already a seat for client.
     */
    boolean existsByClientIdAndEmail(UUID clientId, String email);

    /**
     * Count active seats for client.
     */
    long countByClientIdAndStatus(UUID clientId, String status);

    /**
     * Count all seats for client.
     */
    long countByClientId(UUID clientId);

    /**
     * Find seats for user across all clients.
     */
    @Query("SELECT s FROM ClientSeat s JOIN FETCH s.client WHERE s.user.id = :userId AND s.status = 'active'")
    List<ClientSeat> findActiveByUserId(@Param("userId") UUID userId);

    /**
     * Find seat with client details.
     */
    @Query("SELECT s FROM ClientSeat s JOIN FETCH s.client WHERE s.id = :id")
    Optional<ClientSeat> findByIdWithClient(@Param("id") UUID id);

    /**
     * Find pending invitations for a client.
     */
    @Query("SELECT s FROM ClientSeat s WHERE s.client.id = :clientId AND s.status = 'invited'")
    List<ClientSeat> findPendingInvitations(@Param("clientId") UUID clientId);
}
