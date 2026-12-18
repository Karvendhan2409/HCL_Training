package com.ngo.repository;

import com.ngo.model.Donation;
import com.ngo.model.DonationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface DonationRepository extends JpaRepository<Donation, Long> {

    Page<Donation> findAllByStatus(DonationStatus status, Pageable pageable);

    @Query("select donation from Donation donation where donation.donor.id = :donorId")
    Page<Donation> findByDonorId(@Param("donorId") Long donorId, Pageable pageable);

    long countByStatus(DonationStatus status);

    List<Donation> findByStatus(DonationStatus status);

    @Query("""
        select donation from Donation donation
        where donation.status = :status
          and donation.donatedAt >= :startInclusive
          and donation.donatedAt < :endExclusive
        """)
    List<Donation> findByStatusAndDateRange(
        @Param("status") DonationStatus status,
        @Param("startInclusive") LocalDateTime startInclusive,
        @Param("endExclusive") LocalDateTime endExclusive
    );
}
