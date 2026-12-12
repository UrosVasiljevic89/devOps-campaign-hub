package com.campaign_hub.client_service.integration;

import com.campaign_hub.client_service.repositories.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ClientControllerIntegrationTest {

    private static final String VALID_CLIENT = """
            {"name":"Kafic Centar","taxId":"123456789","email":"kafic@example.com","industry":"HOSPITALITY"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClientRepository clientRepository;

    @BeforeEach
    void cleanDatabase() {
        clientRepository.deleteAll();
    }

    @Test
    void createClient_returns201_withIdAndActiveStatus() throws Exception {
        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_CLIENT))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.clientId").exists())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void createClient_returns400_whenInputInvalid() throws Exception {
        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","taxId":"123","email":"nije-mejl"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.taxId").exists())
                .andExpect(jsonPath("$.name").exists())
                .andExpect(jsonPath("$.email").exists());
    }

    @Test
    void createClient_returns409_whenTaxIdDuplicate() throws Exception {
        mockMvc.perform(post("/api/clients").contentType(MediaType.APPLICATION_JSON).content(VALID_CLIENT))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/clients").contentType(MediaType.APPLICATION_JSON).content(VALID_CLIENT))
                .andExpect(status().isConflict());
    }

    @Test
    void getClient_returns404_whenMissing() throws Exception {
        mockMvc.perform(get("/api/clients/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void getClients_returns400_whenStatusUnknown() throws Exception {
        mockMvc.perform(get("/api/clients").param("status", "XYZ"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteClient_returns204_thenGetReturns404() throws Exception {
        String body = mockMvc.perform(post("/api/clients").contentType(MediaType.APPLICATION_JSON).content(VALID_CLIENT))
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(body, "$.clientId");
        mockMvc.perform(delete("/api/clients/" + id))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/clients/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void unknownUrl_returns404_notServerError() throws Exception {
        mockMvc.perform(get("/api/nepostojeci"))
                .andExpect(status().isNotFound());
    }

    private Integer createClient() throws Exception {
        String body = mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_CLIENT))
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.clientId");
    }

        @Test
    void contacts_firstIsPrimary_andPrimaryCanBeChanged() throws Exception {
        Integer id = createClient();

        mockMvc.perform(post("/api/clients/" + id + "/contacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Ana Anic","role":"Direktor","email":"ana@example.com"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.contactId").isNumber())
                .andExpect(jsonPath("$.primary").value(true));

        String second = mockMvc.perform(post("/api/clients/" + id + "/contacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Marko Markovic","role":"Marketing"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.contactId").isNumber())
                .andExpect(jsonPath("$.primary").value(false))
                .andReturn().getResponse().getContentAsString();
        Integer markoId = JsonPath.read(second, "$.contactId");

        mockMvc.perform(put("/api/clients/" + id + "/contacts/" + markoId + "/primary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contactId").value(markoId))
                .andExpect(jsonPath("$.primary").value(true));

        mockMvc.perform(get("/api/clients/" + id + "/contacts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[?(@.primary == true)].fullName").value("Marko Markovic"));
    }

    @Test
    void addContact_returns400_whenNameMissing() throws Exception {
        Integer id = createClient();

        mockMvc.perform(post("/api/clients/" + id + "/contacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"","email":"nije-mejl"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void contracts_secondActiveContract_returns409() throws Exception {
        Integer id = createClient();
        String contract = """
                {"startDate":"2026-01-01","endDate":"2026-12-31","monthlyRetainer":1500}
                """;

        mockMvc.perform(post("/api/clients/" + id + "/contracts")
                        .contentType(MediaType.APPLICATION_JSON).content(contract))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        mockMvc.perform(post("/api/clients/" + id + "/contracts")
                        .contentType(MediaType.APPLICATION_JSON).content(contract))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/clients/" + id + "/contracts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void activate_churnedClient_returns409_thenSucceedsAfterContract() throws Exception {
        Integer id = createClient();

        mockMvc.perform(put("/api/clients/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Kafic Centar","taxId":"123456789","email":"kafic@example.com",
                                 "industry":"HOSPITALITY","status":"CHURNED"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/clients/" + id + "/activate"))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/clients/" + id + "/contracts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"startDate":"2026-01-01","endDate":"2026-12-31","monthlyRetainer":1500}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/clients/" + id + "/activate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void makePrimary_returns404_whenContactMissing() throws Exception {
        Integer id = createClient();

        mockMvc.perform(put("/api/clients/" + id + "/contacts/999/primary"))
                .andExpect(status().isNotFound());
    }
}