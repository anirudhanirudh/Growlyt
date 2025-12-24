package com.growlyt.module.billing.repository;

import com.growlyt.module.billing.entity.Invoice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Invoice entity operations.
 */
@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {

    /**
     * Find invoice by Stripe invoice ID.
     */
    Optional<Invoice> findByStripeInvoiceId(String stripeInvoiceId);

    /**
     * Check if invoice exists by Stripe invoice ID.
     */
    boolean existsByStripeInvoiceId(String stripeInvoiceId);

    /**
     * Find all invoices for an organization.
     */
    List<Invoice> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);

    /**
     * Find all invoices for an organization with pagination.
     */
    Page<Invoice> findByOrganizationId(UUID organizationId, Pageable pageable);

    /**
     * Find all invoices for an organization with pagination, ordered by created date desc.
     */
    Page<Invoice> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId, Pageable pageable);

    /**
     * Find invoices by status.
     */
    List<Invoice> findByOrganizationIdAndStatus(UUID organizationId, String status);
}
