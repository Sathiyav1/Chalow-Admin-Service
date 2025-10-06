package com.chalow.rideshare.repository.archived;

import com.chalow.rideshare.entity.archived.ArchivedRide;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ArchivedRideRepository extends JpaRepository<ArchivedRide, Long> {
    Optional<ArchivedRide> findByConfirmationId(String confirmationId);

    Optional<ArchivedRide> findByOriginalId(Long originalId);

    Page<ArchivedRide> findByRideRequestTripIdOrderByArchivedAtDesc(String tripId, Pageable pageable);

    Page<ArchivedRide> findByRideOfferOfferIdOrderByArchivedAtDesc(String offerId, Pageable pageable);

    Page<ArchivedRide> findByArchiveReasonOrderByArchivedAtDesc(String archiveReason, Pageable pageable);

    Page<ArchivedRide> findByRiderIdOrDriverId(Long riderId, Long driverId, Pageable pageable);

    @Query("SELECT ar FROM ArchivedRide ar WHERE ar.archivedAt < :cutoffDate")
    Page<ArchivedRide> findRecordsScheduledForDeletion(LocalDateTime cutoffDate, Pageable pageable);

    @Modifying
    @Query("DELETE FROM ArchivedRide ar WHERE ar.archivedAt < :cutoffDate")
    int deleteExpiredRecords(LocalDateTime cutoffDate);

    // Statistics helper used in DataArchivalService
    long countByRiderIdAndDateRange(Long riderId, LocalDateTime start, LocalDateTime end);
}
