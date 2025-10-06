package com.chalow.rideshare.repository.archived;

import com.chalow.rideshare.entity.archived.ArchivedRideOffer;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ArchivedRideOfferRepository extends JpaRepository<ArchivedRideOffer, Long> {
    Optional<ArchivedRideOffer> findByOfferId(String offerId);

    Optional<ArchivedRideOffer> findByOriginalId(Long originalId);

    List<ArchivedRideOffer> findByDriverIdOrderByArchivedAtDesc(Long driverId);

    List<ArchivedRideOffer> findByRideRequestTripIdOrderByArchivedAtDesc(String rideRequestTripId);

    List<ArchivedRideOffer> findByArchiveReasonOrderByArchivedAtDesc(String archiveReason);

    @Query("SELECT aro FROM ArchivedRideOffer aro WHERE aro.archivedAt < :cutoffDate")
    Page<ArchivedRideOffer> findRecordsScheduledForDeletion(LocalDateTime cutoffDate, Pageable pageable);

    @Modifying
    @Query("DELETE FROM ArchivedRideOffer aro WHERE aro.archivedAt < :cutoffDate")
    int deleteExpiredRecords(LocalDateTime cutoffDate);

    // Support statistics queries used by DataArchivalService
    long countByDriverIdAndDateRange(Long driverId, LocalDateTime start, LocalDateTime end);
}
