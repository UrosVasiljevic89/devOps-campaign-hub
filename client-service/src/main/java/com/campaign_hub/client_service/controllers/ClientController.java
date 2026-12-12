package com.campaign_hub.client_service.controllers;

import com.campaign_hub.client_service.dto.ClientRequest;
import com.campaign_hub.client_service.models.Client;
import com.campaign_hub.client_service.models.ClientStatus;
import com.campaign_hub.client_service.services.ClientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.campaign_hub.client_service.dto.ContactRequest;
import com.campaign_hub.client_service.dto.ContractRequest;
import com.campaign_hub.client_service.models.ContactPerson;
import com.campaign_hub.client_service.models.Contract;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    public List<Client> getAll(@RequestParam(required = false) ClientStatus status) {
        if (status != null) {
            return clientService.getByStatus(status);
        }
        return clientService.getAll();
    }

    @GetMapping("/{id}")
    public Client getById(@PathVariable Long id) {
        return clientService.getById(id);
    }

    @PostMapping
    public ResponseEntity<Client> create(@Valid @RequestBody ClientRequest request) {
        Client saved = clientService.create(request.toEntity());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public Client update(@PathVariable Long id, @Valid @RequestBody ClientRequest request) {
        return clientService.update(id, request.toEntity());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        clientService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/contacts")
    public List<ContactPerson> getContacts(@PathVariable Long id) {
        return clientService.getContacts(id);
    }

    @PostMapping("/{id}/contacts")
    public ResponseEntity<ContactPerson> addContact(@PathVariable Long id,
                                                    @Valid @RequestBody ContactRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(clientService.addContact(id, request.toEntity()));
    }

    @PutMapping("/{id}/contacts/{contactId}/primary")
    public ContactPerson makePrimary(@PathVariable Long id, @PathVariable Long contactId) {
        return clientService.makePrimary(id, contactId);
    }

    @GetMapping("/{id}/contracts")
    public List<Contract> getContracts(@PathVariable Long id) {
        return clientService.getContracts(id);
    }

    @PostMapping("/{id}/contracts")
    public ResponseEntity<Contract> signContract(@PathVariable Long id,
                                                 @Valid @RequestBody ContractRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(clientService.signContract(id, request.toEntity()));
    }

    @PostMapping("/{id}/activate")
    public Client activate(@PathVariable Long id) {
        return clientService.activate(id);
    }
}