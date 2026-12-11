package com.pg.repository;

import com.pg.entity.BlockedCustomerFailEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface BlockedCustomerFailEventRepository extends JpaRepository<BlockedCustomerFailEvent, Long> {

    boolean existsByTrnId(String trnId);

    long countByNameNormAndEmailNorm(String nameNorm, String emailNorm);

    long countByNameNormAndEmailNormAndOccurredAtGreaterThanEqual(String nameNorm, String emailNorm, LocalDateTime from);

    @Modifying
    @Query("delete from BlockedCustomerFailEvent e where e.nameNorm = :name and e.emailNorm = :email")
    int deleteIdentity(@Param("name") String name, @Param("email") String email);

    @Modifying
    @Query("delete from BlockedCustomerFailEvent e where e.nameNorm = :name and e.emailNorm = :email and e.occurredAt < :before")
    int deleteOlderThan(@Param("name") String name, @Param("email") String email, @Param("before") LocalDateTime before);
}
