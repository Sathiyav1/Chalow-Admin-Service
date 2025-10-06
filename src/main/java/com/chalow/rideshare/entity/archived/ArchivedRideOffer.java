package com.chalow.rideshare.entity.archived;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "archived_ride_offers")
public class ArchivedRideOffer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String offerId;
    private Long originalId;
    private Long driverId;
    private LocalDateTime archivedAt;
    private String archiveReason;

    public ArchivedRideOffer() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOfferId() {
        return offerId;
    }

    public void setOfferId(String offerId) {
        this.offerId = offerId;
    }

    public Long getOriginalId() {
        return originalId;
    }

    public void setOriginalId(Long originalId) {
        this.originalId = originalId;
    }

    public Long getDriverId() {
        return driverId;
    }

    public void setDriverId(Long driverId) {
        this.driverId = driverId;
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
    private Double offerPrice;
    private String status;
    private String message;
    private LocalDateTime estimatedPickupTime;
    private LocalDateTime originalCreatedAt;
    private LocalDateTime originalUpdatedAt;

    public void setRideRequestTripId(String rideRequestTripId) { this.rideRequestTripId = rideRequestTripId; }
    public void setOfferPrice(Double offerPrice) { this.offerPrice = offerPrice; }
    public void setStatus(String status) { this.status = status; }
    public void setMessage(String message) { this.message = message; }
    public void setEstimatedPickupTime(LocalDateTime estimatedPickupTime) { this.estimatedPickupTime = estimatedPickupTime; }
    public void setOriginalCreatedAt(LocalDateTime originalCreatedAt) { this.originalCreatedAt = originalCreatedAt; }
    public void setOriginalUpdatedAt(LocalDateTime originalUpdatedAt) { this.originalUpdatedAt = originalUpdatedAt; }
}
