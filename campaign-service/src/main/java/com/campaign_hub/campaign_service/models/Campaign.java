package com.campaign_hub.campaign_service.models;

import com.campaign_hub.campaign_service.exceptions.CampaignRuleViolationException;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class Campaign {

    private Long campaignId;

    @NotNull
    private Long clientId;

    @NotBlank
    private String name;

    @NotNull
    private Channel channel;

    @NotNull
    @Positive
    private BigDecimal budget;

    private CampaignStatus status;

    private LocalDateTime createdAt;

    private final List<AdGroup> adGroups = new ArrayList<>();

    public Campaign() {}

    public Campaign(Long clientId, String name, Channel channel, BigDecimal budget) {
        this.clientId = clientId;
        this.name = name;
        this.channel = channel;
        this.budget = budget;
    }

    public AdGroup addAdGroup(AdGroup adGroup) {
        if (isFinished()) {
            throw new CampaignRuleViolationException("Završenoj kampanji se ne mogu dodavati ad grupe (R9)");
        }
        adGroup.setAdGroupId((long) adGroups.size() + 1);
        adGroups.add(adGroup);
        return adGroup;
    }

    public void activate() {
        requireStatus(EnumSet.of(CampaignStatus.DRAFT, CampaignStatus.PAUSED), "aktivirati");
        if (adGroups.stream().noneMatch(AdGroup::isActive)) {
            throw new CampaignRuleViolationException("Za aktivaciju je potrebna bar jedna aktivna ad grupa (R10)");
        }
        status = CampaignStatus.ACTIVE;
    }

    public void pause() {
        requireStatus(EnumSet.of(CampaignStatus.ACTIVE), "pauzirati");
        status = CampaignStatus.PAUSED;
    }

    public void complete() {
        requireStatus(EnumSet.of(CampaignStatus.ACTIVE, CampaignStatus.PAUSED), "završiti");
        status = CampaignStatus.COMPLETED;
    }

    public void cancel() {
        requireStatus(EnumSet.of(CampaignStatus.DRAFT, CampaignStatus.ACTIVE, CampaignStatus.PAUSED), "otkazati");
        status = CampaignStatus.CANCELLED;
    }

    private boolean isFinished() {
        return status == CampaignStatus.COMPLETED || status == CampaignStatus.CANCELLED;
    }

    private void requireStatus(Set<CampaignStatus> allowed, String action) {
        if (!allowed.contains(status)) {
            throw new CampaignRuleViolationException(
                    "Kampanja u statusu " + status + " se ne može " + action + " (R9)");
        }
    }

    public Long getCampaignId() { return campaignId; }
    public void setCampaignId(Long campaignId) { this.campaignId = campaignId; }

    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Channel getChannel() { return channel; }
    public void setChannel(Channel channel) { this.channel = channel; }

    public BigDecimal getBudget() { return budget; }
    public void setBudget(BigDecimal budget) { this.budget = budget; }

    public CampaignStatus getStatus() { return status; }
    public void setStatus(CampaignStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public List<AdGroup> getAdGroups() { return adGroups; }
}