package com.pg.service.ops;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpsExportPaymentTxnTest {

    @Test
    void maskOpsCustomerLabel_masksNameAndEmail() {
        String label = OpsExportService.maskOpsCustomerLabel("Makoto Kondo", "buyer@example.com");
        assertTrue(label.contains("|"));
        assertTrue(label.contains("@example.com"));
        assertTrue(label.startsWith("M"));
    }

    @Test
    void resolveOpsApprovalNo_prefersKsnetPayNo() {
        OpsExportService.PaymentTxnRow row = new OpsExportService.PaymentTxnRow();
        row.van = "KSNET";
        row.payNo = "527580452719";
        row.approvalNo = "414694142042";
        assertEquals("527580452719", OpsExportService.resolveOpsApprovalNo(row));
    }

    @Test
    void parseDateOrNull_acceptsIsoDay() {
        assertEquals(java.time.LocalDate.of(2026, 12, 28), OpsExportService.parseDateOrNull("2026-12-28"));
    }
}