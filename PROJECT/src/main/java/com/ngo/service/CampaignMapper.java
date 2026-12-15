package com.ngo.service;

import com.ngo.dto.response.CampaignResponse;
import com.ngo.model.Campaign;
import org.springframework.stereotype.Component;

@Component
public class CampaignMapper {

    public CampaignResponse toResponse(Campaign campaign) {
        return new CampaignResponse(
            campaign.getId(),
            campaign.getTitle(),
            campaign.getDescription(),
            campaign.getTargetAmount(),
            campaign.getStartDate(),
            campaign.getEndDate(),
            campaign.getStatus(),
            campaign.getCreatedBy().getId(),
            campaign.getCreatedBy().getName()
        );
    }
}
