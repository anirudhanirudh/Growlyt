package com.growlyt.module.distribution.repository;

import com.growlyt.module.distribution.entity.NewsletterSend;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for NewsletterSend entity.
 */
@Repository
public interface NewsletterSendRepository extends JpaRepository<NewsletterSend, UUID> {

    List<NewsletterSend> findByNewsletterId(UUID newsletterId);

    Optional<NewsletterSend> findByNewsletterIdAndPlatformCampaignId(UUID newsletterId, String campaignId);

    @Query("SELECT ns FROM NewsletterSend ns WHERE ns.newsletterId = :newsletterId ORDER BY ns.sentAt DESC")
    List<NewsletterSend> findLatestByNewsletterId(@Param("newsletterId") UUID newsletterId);

    @Query("SELECT AVG(ns.openRate) FROM NewsletterSend ns WHERE ns.newsletterId IN :newsletterIds AND ns.openRate IS NOT NULL")
    BigDecimal getAverageOpenRate(@Param("newsletterIds") List<UUID> newsletterIds);

    @Query("SELECT AVG(ns.clickRate) FROM NewsletterSend ns WHERE ns.newsletterId IN :newsletterIds AND ns.clickRate IS NOT NULL")
    BigDecimal getAverageClickRate(@Param("newsletterIds") List<UUID> newsletterIds);

    @Query("SELECT COALESCE(SUM(ns.recipientCount), 0) FROM NewsletterSend ns WHERE ns.newsletterId IN :newsletterIds")
    long getTotalRecipients(@Param("newsletterIds") List<UUID> newsletterIds);

    void deleteByNewsletterId(UUID newsletterId);
}
