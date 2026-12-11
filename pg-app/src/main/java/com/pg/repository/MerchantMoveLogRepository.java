package com.pg.repository;

import com.pg.entity.MerchantMoveLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface MerchantMoveLogRepository extends JpaRepository<MerchantMoveLog, Long>, JpaSpecificationExecutor<MerchantMoveLog> {
    List<MerchantMoveLog> findByOrgUnitId(Long orgUnitId);
}
