package com.campaign_hub.campaign_service.integration;

import com.campaign_hub.campaign_service.clients.ClientApiClient;
import com.campaign_hub.campaign_service.clients.ClientDto;
import com.campaign_hub.campaign_service.exceptions.ClientNotFoundException;
import com.campaign_hub.campaign_service.repositories.CampaignRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import static org.mockito.Mockito.when;

import com.campaign_hub.campaign_service.messaging.CampaignEventPublisher;
import com.jayway.jsonpath.JsonPath;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CampaignControllerIntegrationTest {

    private static final String VALID_CAMPAIGN = """
            {"clientId":1,"name":"Black Friday","channel":"META_ADS","budget":500}
            """;

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private CampaignRepository campaignRepository;

    @MockitoBean
    private ClientApiClient clientApiClient;

    @MockitoBean
    private CampaignEventPublisher eventPublisher;

    @BeforeEach
    void cleanStore() {
        campaignRepository.deleteAll();
    }

    @Test
    void createCampaign_returns201_asDraft_whenClientActive() {
        when(clientApiClient.findClient(1L)).thenReturn(Mono.just(new ClientDto(1L, "Kafic", "ACTIVE")));

        webTestClient.post().uri("/api/campaigns")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(VALID_CAMPAIGN)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.campaignId").exists()
                .jsonPath("$.status").isEqualTo("DRAFT");
    }

    @Test
    void createCampaign_returns409_whenClientNotActive() {
        when(clientApiClient.findClient(1L)).thenReturn(Mono.just(new ClientDto(1L, "Kafic", "CHURNED")));

        webTestClient.post().uri("/api/campaigns")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(VALID_CAMPAIGN)
                .exchange()
                .expectStatus().isEqualTo(409);
    }

    @Test
    void createCampaign_returns400_whenClientMissing() {
        when(clientApiClient.findClient(1L)).thenReturn(Mono.error(new ClientNotFoundException(1L)));

        webTestClient.post().uri("/api/campaigns")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(VALID_CAMPAIGN)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.error").exists();
    }

    @Test
    void createCampaign_returns400_whenInputInvalid() {
        webTestClient.post().uri("/api/campaigns")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"name":"","channel":"SEO","budget":-5}
                        """)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.clientId").exists()
                .jsonPath("$.name").exists()
                .jsonPath("$.budget").exists();
    }

    @Test
    void getCampaign_returns404_whenMissing() {
        webTestClient.get().uri("/api/campaigns/999")
                .exchange()
                .expectStatus().isNotFound();
    }
    
    @Test
    void unknownUrl_returns404_notServerError() {
        webTestClient.get().uri("/api/nepostojeci")
                .exchange()
                .expectStatus().isNotFound();
    }

    private Integer createCampaign() {
        when(clientApiClient.findClient(1L)).thenReturn(Mono.just(new ClientDto(1L, "Kafic", "ACTIVE")));
        String body = webTestClient.post().uri("/api/campaigns")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(VALID_CAMPAIGN)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(String.class).returnResult().getResponseBody();
        return JsonPath.read(body, "$.campaignId");
    }

    private void post(String uri, int expectedStatus) {
        webTestClient.post().uri(uri).exchange().expectStatus().isEqualTo(expectedStatus);
    }

    @Test
    void addAdGroup_returns201_andIsListed() {
        Integer id = createCampaign();

        webTestClient.post().uri("/api/campaigns/" + id + "/ad-groups")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"name":"Mladi 18-24","dailyBudget":20}
                        """)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.adGroupId").isEqualTo(1)
                .jsonPath("$.active").isEqualTo(true);

        webTestClient.get().uri("/api/campaigns/" + id + "/ad-groups")
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.length()").isEqualTo(1);
    }

    @Test
    void addAdGroup_returns400_whenInvalid() {
        Integer id = createCampaign();

        webTestClient.post().uri("/api/campaigns/" + id + "/ad-groups")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"name":"","dailyBudget":-5}
                        """)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void activate_withoutAdGroup_returns409() {
        Integer id = createCampaign();

        post("/api/campaigns/" + id + "/activate", 409);
    }

    @Test
    void lifecycle_activatePauseCompleteThenLocked() {
        Integer id = createCampaign();
        webTestClient.post().uri("/api/campaigns/" + id + "/ad-groups")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"name":"Mladi 18-24","dailyBudget":20}
                        """)
                .exchange()
                .expectStatus().isCreated();

        webTestClient.post().uri("/api/campaigns/" + id + "/activate").exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.status").isEqualTo("ACTIVE");
        webTestClient.post().uri("/api/campaigns/" + id + "/pause").exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.status").isEqualTo("PAUSED");
        webTestClient.post().uri("/api/campaigns/" + id + "/complete").exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.status").isEqualTo("COMPLETED");

        post("/api/campaigns/" + id + "/activate", 409);
        post("/api/campaigns/" + id + "/cancel", 409);
    }

    @Test
    void cancel_draftCampaign_returns200() {
        Integer id = createCampaign();

        webTestClient.post().uri("/api/campaigns/" + id + "/cancel").exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.status").isEqualTo("CANCELLED");
    }

    @Test
    void activate_missingCampaign_returns404() {
        post("/api/campaigns/999/activate", 404);
    }
}