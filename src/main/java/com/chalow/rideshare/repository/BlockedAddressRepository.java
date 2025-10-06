package com.chalow.rideshare.repository;

import com.chalow.rideshare.entity.BlockedAddress;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BlockedAddressRepository extends JpaRepository<BlockedAddress, Long> {

    List<BlockedAddress> findByIsActiveTrue();

    Page<BlockedAddress> findByIsActiveTrueOrderByBlockedAtDesc(Pageable pageable);

    @Query("SELECT ba FROM BlockedAddress ba WHERE ba.isActive = true AND (LOWER(ba.address) = LOWER(:address) OR LOWER(ba.normalizedAddress) = LOWER(:address))")
    Optional<BlockedAddress> findActiveBlockedAddress(String address);

    @Query("SELECT ba FROM BlockedAddress ba WHERE ba.isActive = true AND ba.blockType = 'PARTIAL_MATCH' AND (LOWER(:address) LIKE CONCAT('%', LOWER(ba.address), '%') OR LOWER(:address) LIKE CONCAT('%', LOWER(ba.normalizedAddress), '%'))")
    List<BlockedAddress> findPartialMatches(String address);

    @Query("SELECT ba FROM BlockedAddress ba WHERE ba.isActive = true AND ba.blockType = 'EXACT_MATCH' AND (LOWER(ba.address) = LOWER(:address) OR LOWER(ba.normalizedAddress) = LOWER(:address))")
    Optional<BlockedAddress> findExactMatch(String address);

    boolean existsByAddressIgnoreCaseAndIsActiveTrue(String address);
}
