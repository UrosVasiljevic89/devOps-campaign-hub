package com.campaign_hub.campaign_service.services;

import com.campaign_hub.campaign_service.clients.ClientApiClient;
import com.campaign_hub.campaign_service.exceptions.CampaignNotFoundException;
import com.campaign_hub.campaign_service.exceptions.ClientNotActiveException;
import com.campaign_hub.campaign_service.models.Campaign;
import com.campaign_hub.campaign_service.models.CampaignStatus;
import com.campaign_hub.campaign_service.repositories.CampaignRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import com.campaign_hub.campaign_service.models.AdGroup;
import reactor.core.publisher.Flux;
import java.util.function.Consumer;

import java.time.LocalDateTime;

import com.campaign_hub.campaign_service.messaging.CampaignEventPublisher;
import reactor.core.scheduler.Schedulers;

@Service
public class CampaignService {

    private static final Logger log = LoggerFactory.getLogger(CampaignService.class);

    private final CampaignRepository campaignRepository;
    private final ClientApiClient clientApiClient;
    private final CampaignEventPublisher eventPublisher;

    public CampaignService(CampaignRepository campaignRepository, ClientApiClient clientApiClient,
                           CampaignEventPublisher eventPublisher) {
        this.campaignRepository = campaignRepository;
        this.clientApiClient = clientApiClient;
        this.eventPublisher = eventPublisher;
    }

    public Flux<Campaign> getAll() {
        return campaignRepository.findAll();
    }

    public Flux<Campaign> getByClient(Long clientId) {
        return campaignRepository.findByClientId(clientId);
    }

    public Mono<Campaign> getById(Long id) {
        return campaignRepository.findById(id)
                .switchIfEmpty(Mono.error(new CampaignNotFoundException(id)));
    }

        public Mono<Campaign> create(Campaign campaign) {
        return clientApiClient.findClient(campaign.getClientId())
                .flatMap(client -> {
                    if (!"ACTIVE".equals(client.status())) {
                        log.warn("Odbijena kampanja: klijent {} ima status {}", client.clientId(), client.status());
                        return Mono.error(new ClientNotActiveException(client.clientId(), client.status()));
                    }
                    campaign.setStatus(CampaignStatus.DRAFT);
                    campaign.setCreatedAt(LocalDateTime.now());
                    return campaignRepository.save(campaign);
                })
                .doOnNext(saved -> log.info("Kreirana kampanja id={} clientId={}",
                        saved.getCampaignId(), saved.getClientId()))
                .flatMap(saved -> Mono.fromRunnable(() -> eventPublisher.publishCampaignCreated(saved))
                        .subscribeOn(Schedulers.boundedElastic())
                        .thenReturn(saved));
    }

    public Mono<Void> delete(Long id) {
        return getById(id)
                .flatMap(existing -> campaignRepository.deleteById(id))
                .doOnSuccess(v -> log.info("Obrisana kampanja id={}", id));
    }

    public Flux<AdGroup> getAdGroups(Long campaignId) {
        return getById(campaignId)
                .flatMapMany(campaign -> Flux.fromIterable(campaign.getAdGroups()));
    }

    public Mono<AdGroup> addAdGroup(Long campaignId, AdGroup adGroup) {
        return getById(campaignId)
                .flatMap(campaign -> {
                    AdGroup added = campaign.addAdGroup(adGroup);
                    return campaignRepository.save(campaign).thenReturn(added);
                })
                .doOnNext(added -> log.info("Dodata ad grupa id={} kampanji id={}",
                        added.getAdGroupId(), campaignId));
    }

    public Mono<Campaign> activate(Long campaignId) {
        return changeStatus(campaignId, Campaign::activate);
    }

    public Mono<Campaign> pause(Long campaignId) {
        return changeStatus(campaignId, Campaign::pause);
    }

    public Mono<Campaign> complete(Long campaignId) {
        return changeStatus(campaignId, Campaign::complete);
    }

    public Mono<Campaign> cancel(Long campaignId) {
        return changeStatus(campaignId, Campaign::cancel);
    }

    private Mono<Campaign> changeStatus(Long campaignId, Consumer<Campaign> action) {
        return getById(campaignId)
                .doOnNext(action)
                .flatMap(campaignRepository::save)
                .doOnNext(saved -> log.info("Kampanja id={} je sada {}",
                        saved.getCampaignId(), saved.getStatus()));
    }
}