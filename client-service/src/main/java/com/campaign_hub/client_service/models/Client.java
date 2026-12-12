package com.campaign_hub.client_service.models;

import com.campaign_hub.client_service.exceptions.ClientRuleViolationException;
import com.campaign_hub.client_service.exceptions.ContactNotFoundException;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "client")
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "client_seq")
    @SequenceGenerator(name = "client_seq", sequenceName = "client_seq", allocationSize = 1)
    private Long clientId;

    @NotBlank //ne sme biti null ili prazan string
    private String name;

    @NotBlank
    @Pattern(regexp = "\\d{9}", message = "PIB mora imati tačno 9 cifara")
    @Column(unique = true)
    private String taxId;

    @Email
    private String email;

    @Enumerated(EnumType.STRING)
    private Industry industry;

    @Enumerated(EnumType.STRING)
    private ClientStatus status;

    private LocalDateTime createdAt;

    @JsonIgnore
    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ContactPerson> contacts = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Contract> contracts = new ArrayList<>();

    public Client() {}

    public Client(String name, String taxId, String email, Industry industry) {
        this.name = name;
        this.taxId = taxId;
        this.email = email;
        this.industry = industry;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.status == null) this.status = ClientStatus.ACTIVE;
    }

    public void addContact(ContactPerson contact) {
        contact.setClient(this);
        if (contacts.isEmpty()) {
            contact.setPrimary(true);
        } else if (contact.isPrimary()) {
            contacts.forEach(c -> c.setPrimary(false));
        }
        contacts.add(contact);
    }

    public ContactPerson makePrimary(Long contactId) {
        ContactPerson target = contacts.stream()
                .filter(c -> contactId.equals(c.getContactId()))
                .findFirst()
                .orElseThrow(() -> new ContactNotFoundException(clientId, contactId));
        contacts.forEach(c -> c.setPrimary(c == target));
        return target;
    }

    public void signContract(Contract contract) {
        if (!contract.getEndDate().isAfter(contract.getStartDate())) {
            throw new ClientRuleViolationException("Kraj ugovora mora biti posle početka");
        }
        if (contracts.stream().anyMatch(c -> c.getStatus() == ContractStatus.ACTIVE)) {
            throw new ClientRuleViolationException("Klijent već ima aktivan ugovor (R4)");
        }
        boolean overlaps = contracts.stream()
                .filter(c -> c.getStatus() != ContractStatus.TERMINATED)
                .anyMatch(c -> c.overlaps(contract));
        if (overlaps) {
            throw new ClientRuleViolationException("Period ugovora se preklapa sa postojećim ugovorom (R4)");
        }
        contract.setClient(this);
        contract.setStatus(ContractStatus.ACTIVE);
        contracts.add(contract);
    }

    public void activate() {
        boolean hasActiveContract = contracts.stream().anyMatch(c -> c.getStatus() == ContractStatus.ACTIVE);
        if (status == ClientStatus.CHURNED && !hasActiveContract) {
            throw new ClientRuleViolationException("CHURNED klijent se ne može aktivirati bez novog ugovora (R5)");
        }
        status = ClientStatus.ACTIVE;
    }


    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getTaxId() { return taxId; }
    public void setTaxId(String taxId) { this.taxId = taxId; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Industry getIndustry() { return industry; }
    public void setIndustry(Industry industry) { this.industry = industry; }

    public ClientStatus getStatus() { return status; }
    public void setStatus(ClientStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public List<ContactPerson> getContacts() { return contacts; }
    public List<Contract> getContracts() { return contracts; }
}