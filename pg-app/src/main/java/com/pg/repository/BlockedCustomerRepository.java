package com.pg.repository;

import com.pg.entity.BlockedCustomer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BlockedCustomerRepository extends JpaRepository<BlockedCustomer, Long> {

    Optional<BlockedCustomer> findFirstByNameNormAndEmailNormAndActiveYn(String nameNorm, String emailNorm, String activeYn);

    Optional<BlockedCustomer> findFirstByNameNormAndEmailNormAndActiveYnOrderByIdDesc(String nameNorm, String emailNorm, String activeYn);

    boolean existsByNameNormAndEmailNorm(String nameNorm, String emailNorm);

    Optional<BlockedCustomer> findFirstByNameNormAndEmailNormAndActiveYnInOrderByIdDesc(
            String nameNorm, String emailNorm, java.util.Collection<String> activeYn);

    List<BlockedCustomer> findByActiveYnAndSourceAndRegisteredBy(String activeYn, String source, String registeredBy);

    List<BlockedCustomer> findByNameNormAndEmailNorm(String nameNorm, String emailNorm);

    @Query("""
            select b from BlockedCustomer b
            where b.activeYn in ('Y', 'N')
              and (:active = 'ALL' or b.activeYn = :active)
              and (:kw = '' or lower(b.customerName) like lower(concat('%', :kw, '%'))
                   or lower(b.customerEmail) like lower(concat('%', :kw, '%'))
                   or lower(coalesce(b.registeredCompId, '')) like lower(concat('%', :kw, '%'))
                   or lower(coalesce(b.registeredCompNm, '')) like lower(concat('%', :kw, '%')))
              and b.createdAt >= :fromAt
              and b.createdAt <= :toAt
            order by b.createdAt desc, b.id desc
            """)
    Page<BlockedCustomer> searchDesc(@Param("active") String active, @Param("kw") String kw,
                                     @Param("fromAt") LocalDateTime fromAt, @Param("toAt") LocalDateTime toAt,
                                     Pageable pageable);

    @Query("""
            select b from BlockedCustomer b
            where b.activeYn in ('Y', 'N')
              and (:active = 'ALL' or b.activeYn = :active)
              and (:kw = '' or lower(b.customerName) like lower(concat('%', :kw, '%'))
                   or lower(b.customerEmail) like lower(concat('%', :kw, '%'))
                   or lower(coalesce(b.registeredCompId, '')) like lower(concat('%', :kw, '%'))
                   or lower(coalesce(b.registeredCompNm, '')) like lower(concat('%', :kw, '%')))
              and b.createdAt >= :fromAt
              and b.createdAt <= :toAt
            order by b.createdAt asc, b.id asc
            """)
    Page<BlockedCustomer> searchAsc(@Param("active") String active, @Param("kw") String kw,
                                    @Param("fromAt") LocalDateTime fromAt, @Param("toAt") LocalDateTime toAt,
                                    Pageable pageable);

    @Query("""
            select b from BlockedCustomer b
            where b.activeYn in ('P', 'H')
              and (:kw = '' or lower(b.customerName) like lower(concat('%', :kw, '%'))
                   or lower(b.customerEmail) like lower(concat('%', :kw, '%'))
                   or lower(coalesce(b.registeredCompId, '')) like lower(concat('%', :kw, '%'))
                   or lower(coalesce(b.registeredCompNm, '')) like lower(concat('%', :kw, '%')))
            order by b.createdAt desc, b.id desc
            """)
    Page<BlockedCustomer> searchPending(@Param("kw") String kw, Pageable pageable);

    @Query("""
            select b from BlockedCustomer b
            where b.activeYn = 'Y'
              and (:active = 'ALL' or b.activeYn = :active)
              and (:kw = '' or lower(b.customerName) like lower(concat('%', :kw, '%'))
                   or lower(b.customerEmail) like lower(concat('%', :kw, '%'))
                   or lower(coalesce(b.registeredCompId, '')) like lower(concat('%', :kw, '%'))
                   or lower(coalesce(b.registeredCompNm, '')) like lower(concat('%', :kw, '%')))
              and b.createdAt >= :fromAt
              and b.createdAt <= :toAt
            """)
    List<BlockedCustomer> findActiveForBulk(@Param("active") String active, @Param("kw") String kw,
                                            @Param("fromAt") LocalDateTime fromAt, @Param("toAt") LocalDateTime toAt);
}
