package com.pg.repository;

import com.pg.entity.VolumeCommitmentResult;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface VolumeCommitmentResultRepository extends JpaRepository<VolumeCommitmentResult, Long> {
    Optional<VolumeCommitmentResult> findByResultTypeAndTargetKeyAndChannelAndTargetMonth(
            String resultType, String targetKey, String channel, String targetMonth);
    List<VolumeCommitmentResult> findByResultTypeOrderByTargetMonthDescIdDesc(String resultType);
}
