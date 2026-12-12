package com.campaign_hub.client_service.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "contract")
public class Contract {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "contract_seq")
    @SequenceGenerator(name = "contract_seq", sequenceName = "contract_seq", allocationSize = 1)
    private Long contractId;

    private LocalDate startDate;

    private LocalDate endDate;

    private BigDecimal monthlyRetainer;

    @Enumerated(EnumType.STRING)
    private ContractStatus status;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private Client client;

    public Contract() {}

    public Contract(LocalDate startDate, LocalDate endDate, BigDecimal monthlyRetainer) {
        this.startDate = startDate;
        this.endDate = endDate;
        this.monthlyRetainer = monthlyRetainer;
    }

    public boolean overlaps(Contract other) {
        return !startDate.isAfter(other.endDate) && !other.startDate.isAfter(endDate);
    }

    public Long getContractId() { return contractId; }
    public void setContractId(Long contractId) { this.contractId = contractId; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public BigDecimal getMonthlyRetainer() { return monthlyRetainer; }
    public void setMonthlyRetainer(BigDecimal monthlyRetainer) { this.monthlyRetainer = monthlyRetainer; }

    public ContractStatus getStatus() { return status; }
    public void setStatus(ContractStatus status) { this.status = status; }

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
}