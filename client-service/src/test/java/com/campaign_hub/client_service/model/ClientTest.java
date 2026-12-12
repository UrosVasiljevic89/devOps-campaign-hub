package com.campaign_hub.client_service.model;

import com.campaign_hub.client_service.exceptions.ClientRuleViolationException;
import com.campaign_hub.client_service.exceptions.ContactNotFoundException;
import com.campaign_hub.client_service.models.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ClientTest {

    private Client client(ClientStatus status) {
        Client c = new Client("Kafic Centar", "123456789", "kafic@example.com", Industry.HOSPITALITY);
        c.setClientId(1L);
        c.setStatus(status);
        return c;
    }

    private ContactPerson contact(Long id, String name, boolean primary) {
        ContactPerson cp = new ContactPerson(name, "Direktor", null, null, primary);
        cp.setContactId(id);
        return cp;
    }

    private Contract contract(String from, String to) {
        return new Contract(LocalDate.parse(from), LocalDate.parse(to), new BigDecimal("1000"));
    }

    private long primaryCount(Client c) {
        return c.getContacts().stream().filter(ContactPerson::isPrimary).count();
    }


    @Test
    void addContact_firstContactBecomesPrimary() {
        Client c = client(ClientStatus.ACTIVE);
        ContactPerson first = contact(1L, "Ana", false);

        c.addContact(first);

        assertTrue(first.isPrimary());
        assertSame(c, first.getClient());
    }

    @Test
    void addContact_newPrimaryRemovesPrimaryFromOthers() {
        Client c = client(ClientStatus.ACTIVE);
        ContactPerson ana = contact(1L, "Ana", false);
        ContactPerson marko = contact(2L, "Marko", true);

        c.addContact(ana);
        c.addContact(marko);

        assertFalse(ana.isPrimary());
        assertTrue(marko.isPrimary());
        assertEquals(1, primaryCount(c));
    }

    @Test
    void addContact_nonPrimaryKeepsExistingPrimary() {
        Client c = client(ClientStatus.ACTIVE);
        ContactPerson ana = contact(1L, "Ana", false);
        ContactPerson marko = contact(2L, "Marko", false);

        c.addContact(ana);
        c.addContact(marko);

        assertTrue(ana.isPrimary());
        assertFalse(marko.isPrimary());
    }

    @Test
    void makePrimary_switchesPrimaryToChosenContact() {
        Client c = client(ClientStatus.ACTIVE);
        ContactPerson ana = contact(1L, "Ana", false);
        ContactPerson marko = contact(2L, "Marko", false);
        c.addContact(ana);
        c.addContact(marko);

        ContactPerson result = c.makePrimary(2L);

        assertSame(marko, result);
        assertTrue(marko.isPrimary());
        assertFalse(ana.isPrimary());
        assertEquals(1, primaryCount(c));
    }

    @Test
    void makePrimary_throwsWhenContactDoesNotExist() {
        Client c = client(ClientStatus.ACTIVE);
        c.addContact(contact(1L, "Ana", false));

        assertThrows(ContactNotFoundException.class, () -> c.makePrimary(99L));
    }

    @Test
    void signContract_setsActiveAndLinksToClient() {
        Client c = client(ClientStatus.ACTIVE);
        Contract k = contract("2026-01-01", "2026-12-31");

        c.signContract(k);

        assertEquals(ContractStatus.ACTIVE, k.getStatus());
        assertSame(c, k.getClient());
        assertEquals(1, c.getContracts().size());
    }

    @Test
    void signContract_rejectsSecondActiveContract() {
        Client c = client(ClientStatus.ACTIVE);
        c.signContract(contract("2026-01-01", "2026-06-30"));

        assertThrows(ClientRuleViolationException.class,
                () -> c.signContract(contract("2026-07-01", "2026-12-31")));
        assertEquals(1, c.getContracts().size());
    }

    @Test
    void signContract_rejectsEndBeforeStart() {
        Client c = client(ClientStatus.ACTIVE);

        assertThrows(ClientRuleViolationException.class,
                () -> c.signContract(contract("2026-12-31", "2026-01-01")));
    }

    @Test
    void signContract_rejectsOverlapWithExpiredContract() {
        Client c = client(ClientStatus.ACTIVE);
        Contract old = contract("2026-01-01", "2026-06-30");
        c.signContract(old);
        old.setStatus(ContractStatus.EXPIRED);

        assertThrows(ClientRuleViolationException.class,
                () -> c.signContract(contract("2026-06-01", "2026-12-31")));
    }

    @Test
    void signContract_allowsNewPeriodAfterExpiredContract() {
        Client c = client(ClientStatus.ACTIVE);
        Contract old = contract("2026-01-01", "2026-06-30");
        c.signContract(old);
        old.setStatus(ContractStatus.EXPIRED);

        c.signContract(contract("2026-07-01", "2026-12-31"));

        assertEquals(2, c.getContracts().size());
    }

    @Test
    void activate_churnedClientWithoutContract_throws() {
        Client c = client(ClientStatus.CHURNED);

        assertThrows(ClientRuleViolationException.class, c::activate);
        assertEquals(ClientStatus.CHURNED, c.getStatus());
    }

    @Test
    void activate_churnedClientWithActiveContract_becomesActive() {
        Client c = client(ClientStatus.CHURNED);
        c.signContract(contract("2026-01-01", "2026-12-31"));

        c.activate();

        assertEquals(ClientStatus.ACTIVE, c.getStatus());
    }

    @Test
    void activate_pausedClientWithoutContract_becomesActive() {
        Client c = client(ClientStatus.PAUSED);

        c.activate();

        assertEquals(ClientStatus.ACTIVE, c.getStatus());
    }
}