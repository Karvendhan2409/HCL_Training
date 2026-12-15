package com.ngo.service;

import com.ngo.dto.response.DonationResponse;
import com.ngo.model.Donation;
import org.springframework.stereotype.Component;

@Component
public class DonationMapper {

    public DonationResponse toResponse(Donation donation) {
        return new DonationResponse(
            donation.getId(),
            donation.getAmount(),
            donation.getDonatedAt(),
            donation.getStatus(),
            donation.getDonor().getId(),
            donation.getDonor().getName(),
            donation.getCampaign() == null ? null : donation.getCampaign().getId(),
            donation.getCampaign() == null ? null : donation.getCampaign().getTitle()
        );
    }
}
