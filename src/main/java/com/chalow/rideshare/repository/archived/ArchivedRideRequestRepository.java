package com.chalow.rideshare.repository.archived;

import com.chalow.rideshare.entity.archived.ArchivedRideRequest;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ArchivedRideRequestRepository extends JpaRepository<ArchivedRideRequest, Long> {
    Optional<ArchivedRideRequest> findByTripId(String tripId);

    Optional<ArchivedRideRequest> findByOriginalId(Long originalId);

    Page<ArchivedRideRequest> findByRiderIdOrderByArchivedAtDesc(Long riderId, Pageable pageable);

    @Query(
            "SELECT ar FROM ArchivedRideRequest ar WHERE ar.archiveReason = :reason ORDER BY ar.archivedAt DESC")
    Page<ArchivedRideRequest> findByArchiveReasonOrderByArchivedAtDesc(String reason, Pageable pageable);

    @Query("SELECT ar FROM ArchivedRideRequest ar WHERE ar.archivedAt < :cutoffDate")
    Page<ArchivedRideRequest> findRecordsScheduledForDeletion(LocalDateTime cutoffDate, Pageable pageable);

    @Modifying
    @Query("DELETE FROM ArchivedRideRequest ar WHERE ar.archivedAt < :cutoffDate")
    int deleteExpiredRecords(LocalDateTime cutoffDate);

    // Statistics helper used in DataArchivalService
    long countByRiderIdAndDateRange(Long riderId, LocalDateTime start, LocalDateTime end);
}
