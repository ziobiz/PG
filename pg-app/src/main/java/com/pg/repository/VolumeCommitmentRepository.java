package com.pg.repository;

import com.pg.entity.VolumeCommitment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface VolumeCommitmentRepository extends JpaRepository<VolumeCommitment, Long> {
    Optional<VolumeCommitment> findByMerchantId(String merchantId);
}
