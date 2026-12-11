package com.pg.service.settlement;

import com.pg.entity.SettlementRun;
import com.pg.service.MasterDistSettlementCronZoneService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 정산 구간의 총판 운영 국가 벽시계를 원장 표준시각(태국)으로 바꿔 거래를 조회합니다.
 * RT 건당 마감은 거래 생성시각(태국)을 그대로 씁니다.
 */
@Service
public class SettlementLedgerQueryBounds {

    private final MasterDistSettlementCronZoneService masterDistSettlementCronZoneService;

    public SettlementLedgerQueryBounds(MasterDistSettlementCronZoneService masterDistSettlementCronZoneService) {
        this.masterDistSettlementCronZoneService = masterDistSettlementCronZoneService;
    }

    public LocalDateTime queryStart(SettlementRun r) {
        return convert(r, r != null ? r.resolvePeriodStartAt() : null);
    }

    public LocalDateTime queryEnd(SettlementRun r) {
        return convert(r, r != null ? r.resolvePeriodEndAt() : null);
    }

    private LocalDateTime convert(SettlementRun r, LocalDateTime stored) {
        if (r == null || stored == null) {
            return stored;
        }
        String snap = r.getCalcCycleSnapshot();
        String norm = SettlementPeriodResolver.normalizeCalcCycle(snap != null ? snap : "");
        if (SettlementCycleTiming.isRtPerTransactionCode(norm)) {
            return stored;
        }
        return masterDistSettlementCronZoneService.toLedgerWallClockForMerchant(r.getMerchantId(), stored);
    }
}
