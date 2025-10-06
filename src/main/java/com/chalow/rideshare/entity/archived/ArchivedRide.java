package com.chalow.rideshare.entity.archived;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "archived_rides")
public class ArchivedRide {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String confirmationId;
    private Long originalId;
    private LocalDateTime archivedAt;
    private String archiveReason;

    public ArchivedRide() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getConfirmationId() {
        return confirmationId;
    }

    public void setConfirmationId(String confirmationId) {
        this.confirmationId = confirmationId;
    }

    public Long getOriginalId() {
        return originalId;
    }

    public void setOriginalId(Long originalId) {
        this.originalId = originalId;
    }

    public LocalDateTime getArchivedAt() {
        return archivedAt;
    }

    public void setArchivedAt(LocalDateTime archivedAt) {
        this.archivedAt = archivedAt;
    }

    public String getArchiveReason() {
        return archiveReason;
    }

    public void setArchiveReason(String archiveReason) {
        this.archiveReason = archiveReason;
    }

    // Additional fields and setters used by archival service
    private String rideRequestTripId;
    private String rideOfferOfferId;
    private Double finalPrice;
    private String status;
    private LocalDateTime scheduledPickupTime;
    private LocalDateTime actualPickupTime;
    private LocalDateTime dropoffTime;
    private String driverCurrentLocation;
    private LocalDateTime driverArrivalTime;
    private String cancellationReason;
    private String completionNotes;
    private LocalDateTime originalCreatedAt;
    private LocalDateTime originalUpdatedAt;

    public void setRideRequestTripId(String rideRequestTripId) { this.rideRequestTripId = rideRequestTripId; }
    public void setRideOfferOfferId(String rideOfferOfferId) { this.rideOfferOfferId = rideOfferOfferId; }
    public void setFinalPrice(Double finalPrice) { this.finalPrice = finalPrice; }
    public void setStatus(String status) { this.status = status; }
    public void setScheduledPickupTime(LocalDateTime scheduledPickupTime) { this.scheduledPickupTime = scheduledPickupTime; }
    public void setActualPickupTime(LocalDateTime actualPickupTime) { this.actualPickupTime = actualPickupTime; }
    public void setDropoffTime(LocalDateTime dropoffTime) { this.dropoffTime = dropoffTime; }
    public void setDriverCurrentLocation(String driverCurrentLocation) { this.driverCurrentLocation = driverCurrentLocation; }
    public void setDriverArrivalTime(LocalDateTime driverArrivalTime) { this.driverArrivalTime = driverArrivalTime; }
    public void setCancellationReason(String cancellationReason) { this.cancellationReason = cancellationReason; }
    public void setCompletionNotes(String completionNotes) { this.completionNotes = completionNotes; }
    public void setOriginalCreatedAt(LocalDateTime originalCreatedAt) { this.originalCreatedAt = originalCreatedAt; }
    public void setOriginalUpdatedAt(LocalDateTime originalUpdatedAt) { this.originalUpdatedAt = originalUpdatedAt; }
}
