package com.campaign_hub.campaign_service.model;

import com.campaign_hub.campaign_service.exceptions.CampaignRuleViolationException;
import com.campaign_hub.campaign_service.models.AdGroup;
import com.campaign_hub.campaign_service.models.Campaign;
import com.campaign_hub.campaign_service.models.CampaignStatus;
import com.campaign_hub.campaign_service.models.Channel;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CampaignTest {

    private Campaign campaign(CampaignStatus status) {
        Campaign c = new Campaign(1L, "Black Friday", Channel.META_ADS, new BigDecimal("500"));
        c.setCampaignId(7L);
        c.setStatus(status);
        return c;
    }

    private AdGroup adGroup(String name, boolean active) {
        return new AdGroup(name, active, new BigDecimal("20"));
    }

    private Campaign activeCampaign() {
        Campaign c = campaign(CampaignStatus.DRAFT);
        c.addAdGroup(adGroup("Mladi 18-24", true));
        c.activate();
        return c;
    }

    // --- AdGroup ---

    @Test
    void addAdGroup_assignsSequentialIds() {
        Campaign c = campaign(CampaignStatus.DRAFT);

        AdGroup first = c.addAdGroup(adGroup("Mladi 18-24", true));
        AdGroup second = c.addAdGroup(adGroup("Porodice", false));

        assertEquals(1L, first.getAdGroupId());
        assertEquals(2L, second.getAdGroupId());
        assertEquals(2, c.getAdGroups().size());
    }

    @Test
    void addAdGroup_rejectedForFinishedCampaign() {
        Campaign c = campaign(CampaignStatus.COMPLETED);

        assertThrows(CampaignRuleViolationException.class, () -> c.addAdGroup(adGroup("Kasno", true)));
        assertTrue(c.getAdGroups().isEmpty());
    }

    @Test
    void activate_withoutAdGroups_throws() {
        Campaign c = campaign(CampaignStatus.DRAFT);

        assertThrows(CampaignRuleViolationException.class, c::activate);
        assertEquals(CampaignStatus.DRAFT, c.getStatus());
    }

    @Test
    void activate_withOnlyInactiveAdGroups_throws() {
        Campaign c = campaign(CampaignStatus.DRAFT);
        c.addAdGroup(adGroup("Porodice", false));

        assertThrows(CampaignRuleViolationException.class, c::activate);
    }

    @Test
    void activate_draftWithActiveAdGroup_becomesActive() {
        Campaign c = activeCampaign();

        assertEquals(CampaignStatus.ACTIVE, c.getStatus());
    }

    @Test
    void pause_fromActive_becomesPaused() {
        Campaign c = activeCampaign();

        c.pause();

        assertEquals(CampaignStatus.PAUSED, c.getStatus());
    }

    @Test
    void pause_fromDraft_throws() {
        Campaign c = campaign(CampaignStatus.DRAFT);

        assertThrows(CampaignRuleViolationException.class, c::pause);
    }

    @Test
    void activate_fromPaused_becomesActiveAgain() {
        Campaign c = activeCampaign();
        c.pause();

        c.activate();

        assertEquals(CampaignStatus.ACTIVE, c.getStatus());
    }

    @Test
    void complete_fromPaused_becomesCompleted() {
        Campaign c = activeCampaign();
        c.pause();

        c.complete();

        assertEquals(CampaignStatus.COMPLETED, c.getStatus());
    }

    @Test
    void complete_fromDraft_throws() {
        Campaign c = campaign(CampaignStatus.DRAFT);

        assertThrows(CampaignRuleViolationException.class, c::complete);
    }

    @Test
    void cancel_fromDraft_becomesCancelled() {
        Campaign c = campaign(CampaignStatus.DRAFT);

        c.cancel();

        assertEquals(CampaignStatus.CANCELLED, c.getStatus());
    }

    @Test
    void finishedCampaign_cannotChangeStatusAnymore() {
        Campaign completed = activeCampaign();
        completed.complete();
        Campaign cancelled = campaign(CampaignStatus.CANCELLED);

        assertThrows(CampaignRuleViolationException.class, completed::activate);
        assertThrows(CampaignRuleViolationException.class, completed::cancel);
        assertThrows(CampaignRuleViolationException.class, cancelled::activate);
        assertThrows(CampaignRuleViolationException.class, cancelled::pause);
        assertEquals(CampaignStatus.COMPLETED, completed.getStatus());
        assertEquals(CampaignStatus.CANCELLED, cancelled.getStatus());
    }
}