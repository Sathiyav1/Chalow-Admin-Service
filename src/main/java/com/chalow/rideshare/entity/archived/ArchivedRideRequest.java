package com.chalow.rideshare.entity.archived;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "archived_ride_requests")
public class ArchivedRideRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String tripId;
    private Long originalId;
    private LocalDateTime archivedAt;
    private String archiveReason;

    public ArchivedRideRequest() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTripId() {
        return tripId;
    }

    public void setTripId(String tripId) {
        this.tripId = tripId;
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

    // Additional setters used by archival service
    private Long riderId;
    private String startLocation;
    private String startAddress;
    private String endLocation;
    private String endAddress;
    private LocalDateTime requestedPickupTime;
    private Integer numberOfPassengers;
    private Double offerPrice;
    private String status;
    private String notes;
    private LocalDateTime originalCreatedAt;
    private LocalDateTime originalUpdatedAt;

    public void setRiderId(Long riderId) { this.riderId = riderId; }
    public void setStartLocation(String startLocation) { this.startLocation = startLocation; }
    public void setStartAddress(String startAddress) { this.startAddress = startAddress; }
    public void setEndLocation(String endLocation) { this.endLocation = endLocation; }
    public void setEndAddress(String endAddress) { this.endAddress = endAddress; }
    public void setRequestedPickupTime(LocalDateTime requestedPickupTime) { this.requestedPickupTime = requestedPickupTime; }
    public void setNumberOfPassengers(Integer numberOfPassengers) { this.numberOfPassengers = numberOfPassengers; }
    public void setOfferPrice(Double offerPrice) { this.offerPrice = offerPrice; }
    public void setStatus(String status) { this.status = status; }
    public void setNotes(String notes) { this.notes = notes; }
    public void setOriginalCreatedAt(LocalDateTime originalCreatedAt) { this.originalCreatedAt = originalCreatedAt; }
    public void setOriginalUpdatedAt(LocalDateTime originalUpdatedAt) { this.originalUpdatedAt = originalUpdatedAt; }
}
