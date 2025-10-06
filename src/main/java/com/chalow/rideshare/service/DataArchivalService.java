package com.chalow.rideshare.service;

import com.chalow.rideshare.entity.Ride;
import com.chalow.rideshare.entity.RideOffer;
import com.chalow.rideshare.entity.RideRequest;
import com.chalow.rideshare.entity.archived.ArchivedRide;
import com.chalow.rideshare.entity.archived.ArchivedRideOffer;
import com.chalow.rideshare.entity.archived.ArchivedRideRequest;
import com.chalow.rideshare.exception.DataArchivalException;
import com.chalow.rideshare.repository.RideOfferRepository;
import com.chalow.rideshare.repository.RideRepository;
import com.chalow.rideshare.repository.RideRequestRepository;
import com.chalow.rideshare.repository.archived.ArchivedRideOfferRepository;
import com.chalow.rideshare.repository.archived.ArchivedRideRepository;
import com.chalow.rideshare.repository.archived.ArchivedRideRequestRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DataArchivalService {
    private static final Logger LOG = LoggerFactory.getLogger(DataArchivalService.class);

    private final RideRequestRepository rideRequestRepository;
    private final RideOfferRepository rideOfferRepository;
    private final RideRepository rideRepository;
    private final ArchivedRideRequestRepository archivedRideRequestRepository;
    private final ArchivedRideOfferRepository archivedRideOfferRepository;
    private final ArchivedRideRepository archivedRideRepository;

    @Value("${chalow.archival.retention-years:2}")
    private int retentionYears;

    @Value("${chalow.archival.batch-size:100}")
    private int batchSize;

    @Value("${chalow.archival.page-size:200}")
    private int pageSize;

    @Value("${chalow.archival.auto-archive-days:30}")
    private int autoArchiveDays;

    public DataArchivalService(
            RideRequestRepository rideRequestRepository,
            RideOfferRepository rideOfferRepository,
            RideRepository rideRepository,
            ArchivedRideRequestRepository archivedRideRequestRepository,
            ArchivedRideOfferRepository archivedRideOfferRepository,
            ArchivedRideRepository archivedRideRepository) {
        this.rideRequestRepository = rideRequestRepository;
        this.rideOfferRepository = rideOfferRepository;
        this.rideRepository = rideRepository;
        this.archivedRideRequestRepository = archivedRideRequestRepository;
        this.archivedRideOfferRepository = archivedRideOfferRepository;
        this.archivedRideRepository = archivedRideRepository;
    }

    public boolean shouldAutoArchive(LocalDateTime lastActivity) {
        return lastActivity.toLocalDate().isBefore(java.time.LocalDate.now().minusDays(autoArchiveDays));
    }

    public void archiveRideRequest(RideRequest rideRequest, String reason) {
        try {
            LOG.info("Archiving ride request {} with reason: {}", rideRequest.getTripId(), reason);
            ArchivedRideRequest archivedRequest = createArchivedRideRequest(rideRequest, reason);
            archivedRideRequestRepository.save(archivedRequest);

        List<RideOffer> relatedOffers = rideOfferRepository.findByRideRequest_IdAndStatusIn(
            rideRequest.getId(), List.of(RideOffer.OfferStatus.PENDING, RideOffer.OfferStatus.ACCEPTED,
                RideOffer.OfferStatus.REJECTED, RideOffer.OfferStatus.WITHDRAWN));

            for (RideOffer offer : relatedOffers) {
                ArchivedRideOffer archivedOffer = createArchivedRideOffer(offer, "Related to archived request: " + reason);
                archivedRideOfferRepository.save(archivedOffer);
                rideOfferRepository.delete(offer);
            }

            if (rideRequest.getRide() != null) {
                Ride ride = rideRequest.getRide();
                ArchivedRide archivedRide = createArchivedRide(ride, "Related to archived request: " + reason);
                archivedRideRepository.save(archivedRide);
                rideRepository.delete(ride);
            }

            rideRequestRepository.delete(rideRequest);
            LOG.info("Successfully archived ride request {} and {} related offers", rideRequest.getTripId(), relatedOffers.size());
        } catch (Exception e) {
            LOG.error("Error archiving ride request {}", rideRequest.getTripId(), e);
            throw new DataArchivalException("Failed to archive ride request", e);
        }
    }

    public void archiveRideOffer(RideOffer rideOffer, String reason) {
        try {
            LOG.info("Archiving ride offer {} with reason: {}", rideOffer.getOfferId(), reason);
            ArchivedRideOffer archivedOffer = createArchivedRideOffer(rideOffer, reason);
            archivedRideOfferRepository.save(archivedOffer);

            if (rideOffer.getRide() != null) {
                Ride ride = rideOffer.getRide();
                ArchivedRide archivedRide = createArchivedRide(ride, "Related to archived offer: " + reason);
                archivedRideRepository.save(archivedRide);
                rideRepository.delete(ride);
            }

            rideOfferRepository.delete(rideOffer);
            LOG.info("Successfully archived ride offer {}", rideOffer.getOfferId());
        } catch (Exception e) {
            LOG.error("Error archiving ride offer {}", rideOffer.getOfferId(), e);
            throw new DataArchivalException("Failed to archive ride offer", e);
        }
    }

    public void archiveRide(Ride ride, String reason) {
        try {
            LOG.info("Archiving ride {} with reason: {}", ride.getConfirmationId(), reason);
            ArchivedRide archivedRide = createArchivedRide(ride, reason);
            archivedRideRepository.save(archivedRide);
            rideRepository.delete(ride);
            LOG.info("Successfully archived ride {}", ride.getConfirmationId());
        } catch (Exception e) {
            LOG.error("Error archiving ride {}", ride.getConfirmationId(), e);
            throw new DataArchivalException("Failed to archive ride", e);
        }
    }

    @Scheduled(cron = "0 0 2 1 * ?")
    public void archiveOldCompletedRides() {
        try {
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(autoArchiveDays);
            List<Ride> oldCompletedRides = rideRepository.findOldCompletedRides(cutoffDate);
            LOG.info("Found {} completed rides older than {} to archive", oldCompletedRides.size(), cutoffDate);
            int archivedCount = 0;
            for (Ride ride : oldCompletedRides) {
                try {
                    archiveRide(ride, "Automated archival - completed ride older than 30 days");
                    archivedCount++;
                    if (archivedCount % batchSize == 0) {
                        LOG.info("Archived {} rides so far...", archivedCount);
                    }
                } catch (Exception e) {
                    LOG.error("Failed to archive ride {}", ride.getConfirmationId(), e);
                }
            }
            LOG.info("Completed archival of {} old completed rides", archivedCount);
        } catch (Exception e) {
            LOG.error("Error during automated archival of old completed rides", e);
        }
    }

    @Scheduled(cron = "0 0 3 ? * SUN")
    public void deleteExpiredArchivedRecords() {
        try {
            LocalDateTime cutoffDate = LocalDateTime.now();
            LOG.info("Starting deletion of archived records older than scheduled deletion date");
            int totalDeletedRequests = deleteExpiredRecordsPaginated(
                    "ride requests",
                    page -> archivedRideRequestRepository.findRecordsScheduledForDeletion(cutoffDate, page),
                    () -> archivedRideRequestRepository.deleteExpiredRecords(cutoffDate));

            int totalDeletedOffers = deleteExpiredRecordsPaginated(
                    "ride offers",
                    page -> archivedRideOfferRepository.findRecordsScheduledForDeletion(cutoffDate, page),
                    () -> archivedRideOfferRepository.deleteExpiredRecords(cutoffDate));

            int totalDeletedRides = deleteExpiredRecordsPaginated(
                    "rides",
                    page -> archivedRideRepository.findRecordsScheduledForDeletion(cutoffDate, page),
                    () -> archivedRideRepository.deleteExpiredRecords(cutoffDate));

            LOG.info("Completed deletion of expired archived records. Total deleted: {} requests, {} offers, {} rides",
                    totalDeletedRequests, totalDeletedOffers, totalDeletedRides);
        } catch (Exception e) {
            LOG.error("Error during deletion of expired archived records", e);
        }
    }

    private <T> int deleteExpiredRecordsPaginated(String recordType, java.util.function.Function<Pageable, Page<T>> findFunction, Runnable deleteFunction) {
        int totalFound = 0;
        int pageNumber = 0;
        boolean hasMorePages = true;
        LOG.info("Starting paginated deletion of expired archived {}", recordType);
        while (hasMorePages) {
            Pageable pageable = Pageable.ofSize(pageSize);
            Page<T> page = findFunction.apply(pageable);
            if (page.isEmpty()) {
                hasMorePages = false;
            } else {
                totalFound += page.getNumberOfElements();
                LOG.debug("Found {} expired archived {} in page {} (total so far: {})", page.getNumberOfElements(), recordType, pageNumber, totalFound);
                pageNumber++;
                hasMorePages = page.hasNext();
            }
        }
        if (totalFound > 0) {
            deleteFunction.run();
            LOG.info("Deleted {} expired archived {}", totalFound, recordType);
        } else {
            LOG.info("No expired archived {} found for deletion", recordType);
        }
        return totalFound;
    }

    public ArchivalStats getArchivalStats() {
        try {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime lastMonth = now.minusMonths(1);
            LocalDateTime lastYear = now.minusYears(1);

            ArchivalStats stats = new ArchivalStats();
            stats.activeRideRequests = rideRequestRepository.count();
            stats.activeRideOffers = rideOfferRepository.count();
            stats.activeRides = rideRepository.count();

            stats.archivedRideRequests = archivedRideRequestRepository.count();
            stats.archivedRideOffers = archivedRideOfferRepository.count();
            stats.archivedRides = archivedRideRepository.count();

            LocalDateTime deletionCutoff = now.plusDays(30);
            stats.recordsScheduledForDeletion =
                    archivedRideRequestRepository.findRecordsScheduledForDeletion(deletionCutoff, Pageable.unpaged()).getSize()
                            + archivedRideOfferRepository.findRecordsScheduledForDeletion(deletionCutoff, Pageable.unpaged()).getSize()
                            + archivedRideRepository.findRecordsScheduledForDeletion(deletionCutoff, Pageable.unpaged()).getSize();

            stats.recentlyArchivedCount = archivedRideRequestRepository.countByRiderIdAndDateRange(null, lastMonth, now)
                    + archivedRideOfferRepository.countByDriverIdAndDateRange(null, lastMonth, now);

            return stats;
        } catch (Exception e) {
            LOG.error("Error generating archival statistics", e);
            throw new DataArchivalException("Failed to generate archival statistics", e);
        }
    }

    private ArchivedRideRequest createArchivedRideRequest(RideRequest rideRequest, String reason) {
        ArchivedRideRequest archived = new ArchivedRideRequest();
        archived.setOriginalId(rideRequest.getId());
        archived.setTripId(rideRequest.getTripId());
        archived.setRiderId(rideRequest.getRider().getId());
        archived.setStartLocation(rideRequest.getStartLocation());
        archived.setStartAddress(rideRequest.getStartAddress());
        archived.setEndLocation(rideRequest.getEndLocation());
        archived.setEndAddress(rideRequest.getEndAddress());
        archived.setRequestedPickupTime(rideRequest.getRequestedPickupTime());
        archived.setNumberOfPassengers(rideRequest.getNumberOfPassengers());
        archived.setOfferPrice(rideRequest.getOfferPrice());
    archived.setStatus(rideRequest.getStatus());
        archived.setNotes(rideRequest.getNotes());
        archived.setOriginalCreatedAt(rideRequest.getCreatedAt());
        archived.setOriginalUpdatedAt(rideRequest.getUpdatedAt());
        archived.setArchiveReason(reason);
        return archived;
    }

    private ArchivedRideOffer createArchivedRideOffer(RideOffer rideOffer, String reason) {
        ArchivedRideOffer archived = new ArchivedRideOffer();
        archived.setOriginalId(rideOffer.getId());
        archived.setOfferId(rideOffer.getOfferId());
        archived.setDriverId(rideOffer.getDriver().getId());
        archived.setRideRequestTripId(rideOffer.getRideRequest().getTripId());
        archived.setOfferPrice(rideOffer.getOfferPrice());
    archived.setStatus(rideOffer.getStatus() != null ? rideOffer.getStatus().toString() : null);
        archived.setMessage(rideOffer.getMessage());
        archived.setEstimatedPickupTime(rideOffer.getEstimatedPickupTime());
        archived.setOriginalCreatedAt(rideOffer.getCreatedAt());
        archived.setOriginalUpdatedAt(rideOffer.getUpdatedAt());
        archived.setArchiveReason(reason);
        return archived;
    }

    private ArchivedRide createArchivedRide(Ride ride, String reason) {
        ArchivedRide archived = new ArchivedRide();
        archived.setOriginalId(ride.getId());
        archived.setConfirmationId(ride.getConfirmationId());
        archived.setRideRequestTripId(ride.getRideRequest().getTripId());
        archived.setRideOfferOfferId(ride.getRideOffer().getOfferId());
        archived.setFinalPrice(ride.getFinalPrice());
    archived.setStatus(ride.getStatus());
        archived.setScheduledPickupTime(ride.getScheduledPickupTime());
        archived.setActualPickupTime(ride.getActualPickupTime());
        archived.setDropoffTime(ride.getDropoffTime());
        archived.setDriverCurrentLocation(ride.getDriverCurrentLocation());
        archived.setDriverArrivalTime(ride.getDriverArrivalTime());
        archived.setCancellationReason(ride.getCancellationReason());
        archived.setCompletionNotes(ride.getCompletionNotes());
        archived.setOriginalCreatedAt(ride.getCreatedAt());
        archived.setOriginalUpdatedAt(ride.getUpdatedAt());
        archived.setArchiveReason(reason);
        return archived;
    }

    public static class ArchivalStats {
        public long activeRideRequests;
        public long activeRideOffers;
        public long activeRides;
        public long archivedRideRequests;
        public long archivedRideOffers;
        public long archivedRides;
        public long recordsScheduledForDeletion;
        public long recentlyArchivedCount;

        // Getters and setters omitted for brevity (mirrors monolith)
        public long getActiveRideRequests() { return activeRideRequests; }
        public void setActiveRideRequests(long v) { this.activeRideRequests = v; }
        public long getActiveRideOffers() { return activeRideOffers; }
        public void setActiveRideOffers(long v) { this.activeRideOffers = v; }
        public long getActiveRides() { return activeRides; }
        public void setActiveRides(long v) { this.activeRides = v; }
        public long getArchivedRideRequests() { return archivedRideRequests; }
        public void setArchivedRideRequests(long v) { this.archivedRideRequests = v; }
        public long getArchivedRideOffers() { return archivedRideOffers; }
        public void setArchivedRideOffers(long v) { this.archivedRideOffers = v; }
        public long getArchivedRides() { return archivedRides; }
        public void setArchivedRides(long v) { this.archivedRides = v; }
        public long getRecordsScheduledForDeletion() { return recordsScheduledForDeletion; }
        public void setRecordsScheduledForDeletion(long v) { this.recordsScheduledForDeletion = v; }
        public long getRecentlyArchivedCount() { return recentlyArchivedCount; }
        public void setRecentlyArchivedCount(long v) { this.recentlyArchivedCount = v; }
    }
}
