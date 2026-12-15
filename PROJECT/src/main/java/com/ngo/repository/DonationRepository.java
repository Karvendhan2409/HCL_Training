package com.ngo.repository;

import com.ngo.model.Donation;
import com.ngo.model.DonationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface DonationRepository extends JpaRepository<Donation, Long> {

    @Override
    @EntityGraph(attributePaths = {"donor", "campaign"})
    Page<Donation> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"donor", "campaign"})
    Page<Donation> findAllByStatus(DonationStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"donor", "campaign"})
    Page<Donation> findByDonorEmail(String email, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"donor", "campaign"})
    Optional<Donation> findById(Long id);

    @Query("""
        select coalesce(sum(donation.amount), 0)
        from Donation donation
        where donation.status = :status
        """)
    BigDecimal sumByStatus(@Param("status") DonationStatus status);

    long countByStatus(DonationStatus status);

    @Query("""
        select year(donation.donatedAt),
               month(donation.donatedAt),
               sum(donation.amount),
               count(donation)
        from Donation donation
        where donation.status = :status
          and donation.donatedAt >= :startInclusive
          and donation.donatedAt < :endExclusive
        group by year(donation.donatedAt), month(donation.donatedAt)
        order by year(donation.donatedAt), month(donation.donatedAt)
        """)
    List<Object[]> summarizeMonthly(
        @Param("status") DonationStatus status,
        @Param("startInclusive") LocalDateTime startInclusive,
        @Param("endExclusive") LocalDateTime endExclusive
    );
}
