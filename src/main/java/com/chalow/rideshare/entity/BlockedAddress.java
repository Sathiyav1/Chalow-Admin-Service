package com.chalow.rideshare.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "blocked_addresses")
public class BlockedAddress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String address;

    @Column(name = "normalized_address", length = 500)
    private String normalizedAddress;

    @Column(name = "block_reason", length = 1000)
    private String blockReason;

    @Column(name = "blocked_at", nullable = false, columnDefinition = "TIMESTAMP")
    private LocalDateTime blockedAt;

    @Column(name = "blocked_by", length = 100)
    private String blockedBy;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "block_type", nullable = false)
    private BlockType blockType;

    public BlockedAddress() {}

    public BlockedAddress(String address, String normalizedAddress, String blockReason, String blockedBy, BlockType blockType) {
        this.address = address;
        this.normalizedAddress = normalizedAddress;
        this.blockReason = blockReason;
        this.blockedBy = blockedBy;
        this.blockType = blockType;
        this.blockedAt = LocalDateTime.now();
        this.isActive = true;
    }

    // Getters and setters omitted for brevity (same as monolith)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getNormalizedAddress() { return normalizedAddress; }
    public void setNormalizedAddress(String normalizedAddress) { this.normalizedAddress = normalizedAddress; }
    public String getBlockReason() { return blockReason; }
    public void setBlockReason(String blockReason) { this.blockReason = blockReason; }
    public LocalDateTime getBlockedAt() { return blockedAt; }
    public void setBlockedAt(LocalDateTime blockedAt) { this.blockedAt = blockedAt; }
    public String getBlockedBy() { return blockedBy; }
    public void setBlockedBy(String blockedBy) { this.blockedBy = blockedBy; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    public BlockType getBlockType() { return blockType; }
    public void setBlockType(BlockType blockType) { this.blockType = blockType; }

    public enum BlockType {
        EXACT_MATCH,
        PARTIAL_MATCH,
        AREA_BLOCK
    }
}
