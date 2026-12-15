package com.ngo.repository;

import com.ngo.model.Campaign;
import com.ngo.model.CampaignStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CampaignRepository extends JpaRepository<Campaign, Long> {

    @Override
    @EntityGraph(attributePaths = "createdBy")
    Optional<Campaign> findById(Long id);

    @Override
    @EntityGraph(attributePaths = "createdBy")
    Page<Campaign> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "createdBy")
    Page<Campaign> findAllByStatus(CampaignStatus status, Pageable pageable);
}
