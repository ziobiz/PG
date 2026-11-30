package com.pg.util;

import com.pg.entity.PgAgency;
import com.pg.entity.PgAgencyCostPolicy;
import com.pg.service.PayListActionService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PgAgencyPayFollowCapabilityTest {

    @Test
    void linkedAgencyInheritsCostModeAndNIsLocalOffException() {
        PgAgency agency = linkedAgency("CHILLPAY");
        PgAgencyCostPolicy cost = new PgAgencyCostPolicy();
        cost.setPfModeAutoVoid("ACTIVE");

        agency.setPayFollowAutoVoidYn("Y");
        assertEquals(PayFollowActionMode.ACTIVE,
                PgAgencyPayFollowCapability.resolveMode(agency, cost, PayListActionService.PayFollowAction.AUTO_VOID));
        assertTrue(PgAgencyPayFollowCapability.allows(
                agency, cost, PayListActionService.PayFollowAction.AUTO_VOID));

        agency.setPayFollowAutoVoidYn("N");
        assertEquals(PayFollowActionMode.INACTIVE,
                PgAgencyPayFollowCapability.resolveMode(agency, cost, PayListActionService.PayFollowAction.AUTO_VOID));
    }

    @Test
    void observerIsVisibleButNotExecutable() {
        PgAgency agency = linkedAgency("CHILLPAY");
        agency.setPayFollowEmailVoidYn("Y");
        PgAgencyCostPolicy cost = new PgAgencyCostPolicy();
        cost.setPfModeEmailVoid("OBSERVER");

        PayFollowActionMode mode = PgAgencyPayFollowCapability.resolveVisibility(
                agency, cost, PayListActionService.PayFollowAction.EMAIL_VOID);
        assertEquals(PayFollowActionMode.OBSERVER, mode);
        assertTrue(mode.visible());
        assertFalse(PgAgencyPayFollowCapability.allows(
                agency, cost, PayListActionService.PayFollowAction.EMAIL_VOID));
    }

    @Test
    void familyRulePreventsActiveMode() {
        PgAgency agency = linkedAgency("JPAY");
        agency.setPayFollowAutoVoidYn("Y");
        PgAgencyCostPolicy cost = new PgAgencyCostPolicy();
        cost.setPfModeAutoVoid("ACTIVE");

        assertEquals(PayFollowActionMode.INACTIVE,
                PgAgencyPayFollowCapability.resolveMode(agency, cost, PayListActionService.PayFollowAction.AUTO_VOID));
    }

    @Test
    void unlinkedAgencyKeepsLegacyYnBehavior() {
        PgAgency agency = new PgAgency();
        agency.setPgCd("CHILLPAY");
        agency.setPayFollowAutoVoidYn("Y");

        assertEquals(PayFollowActionMode.ACTIVE,
                PgAgencyPayFollowCapability.resolveMode(agency, null, PayListActionService.PayFollowAction.AUTO_VOID));
    }

    private static PgAgency linkedAgency(String pgCd) {
        PgAgency agency = new PgAgency();
        agency.setPgCd(pgCd);
        agency.setCostPolicyId(10L);
        return agency;
    }
}
