package com.ngo.repository;

import com.ngo.model.Campaign;
import com.ngo.model.CampaignStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CampaignRepository extends JpaRepository<Campaign, Long> {

    Page<Campaign> findAllByStatus(CampaignStatus status, Pageable pageable);
}
