package com.campaign_hub.campaign_service.controllers;

import com.campaign_hub.campaign_service.models.Campaign;
import com.campaign_hub.campaign_service.services.CampaignService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import com.campaign_hub.campaign_service.dto.AdGroupRequest;
import com.campaign_hub.campaign_service.models.AdGroup;

@RestController
@RequestMapping("/api/campaigns")
public class CampaignController {

    private final CampaignService campaignService;

    public CampaignController(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    @GetMapping
    public Flux<Campaign> getAll(@RequestParam(required = false) Long clientId) {
        if (clientId != null) {
            return campaignService.getByClient(clientId);
        }
        return campaignService.getAll();
    }

    @GetMapping("/{id}")
    public Mono<Campaign> getById(@PathVariable Long id) {
        return campaignService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Campaign> create(@Valid @RequestBody Campaign campaign) {
        return campaignService.create(campaign);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> delete(@PathVariable Long id) {
        return campaignService.delete(id);
    }

    @GetMapping("/{id}/ad-groups")
    public Flux<AdGroup> getAdGroups(@PathVariable Long id) {
        return campaignService.getAdGroups(id);
    }

    @PostMapping("/{id}/ad-groups")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<AdGroup> addAdGroup(@PathVariable Long id, @Valid @RequestBody AdGroupRequest request) {
        return campaignService.addAdGroup(id, request.toEntity());
    }

    @PostMapping("/{id}/activate")
    public Mono<Campaign> activate(@PathVariable Long id) {
        return campaignService.activate(id);
    }

    @PostMapping("/{id}/pause")
    public Mono<Campaign> pause(@PathVariable Long id) {
        return campaignService.pause(id);
    }

    @PostMapping("/{id}/complete")
    public Mono<Campaign> complete(@PathVariable Long id) {
        return campaignService.complete(id);
    }

    @PostMapping("/{id}/cancel")
    public Mono<Campaign> cancel(@PathVariable Long id) {
        return campaignService.cancel(id);
    }
}