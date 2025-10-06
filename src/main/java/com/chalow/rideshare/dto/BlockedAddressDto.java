package com.chalow.rideshare.dto;

import com.chalow.rideshare.entity.BlockedAddress;

import java.time.LocalDateTime;

public class BlockedAddressDto {
    private Long id;
    private String address;
    private String normalizedAddress;
    private String reason;
    private String blockedBy;
    private BlockedAddress.BlockType blockType;
    private LocalDateTime blockedAt;
    private boolean isActive;

    public BlockedAddressDto() {
    }

    public BlockedAddressDto(BlockedAddress entity) {
        this.id = entity.getId();
        this.address = entity.getAddress();
        this.normalizedAddress = entity.getNormalizedAddress();
        this.reason = entity.getBlockReason();
        this.blockedBy = entity.getBlockedBy();
        this.blockType = entity.getBlockType();
        this.blockedAt = entity.getBlockedAt();
        this.isActive = entity.getIsActive() != null && entity.getIsActive();
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getNormalizedAddress() {
        return normalizedAddress;
    }

    public void setNormalizedAddress(String normalizedAddress) {
        this.normalizedAddress = normalizedAddress;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getBlockedBy() {
        return blockedBy;
    }

    public void setBlockedBy(String blockedBy) {
        this.blockedBy = blockedBy;
    }

    public BlockedAddress.BlockType getBlockType() {
        return blockType;
    }

    public void setBlockType(BlockedAddress.BlockType blockType) {
        this.blockType = blockType;
    }

    public LocalDateTime getBlockedAt() {
        return blockedAt;
    }

    public void setBlockedAt(LocalDateTime blockedAt) {
        this.blockedAt = blockedAt;
    }

    public boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(boolean isActive) {
        this.isActive = isActive;
    }
}
