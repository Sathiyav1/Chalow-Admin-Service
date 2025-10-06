package com.chalow.rideshare.service;

import com.chalow.rideshare.dto.BlockedAddressDto;
import com.chalow.rideshare.entity.BlockedAddress;
import com.chalow.rideshare.repository.BlockedAddressRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AddressBlockingService {

    private static final Logger LOG = LoggerFactory.getLogger(AddressBlockingService.class);

    private final BlockedAddressRepository blockedAddressRepository;

    public AddressBlockingService(BlockedAddressRepository blockedAddressRepository) {
        this.blockedAddressRepository = blockedAddressRepository;
    }

    public AddressBlockResult isAddressBlocked(String address) {
        if (address == null || address.trim().isEmpty()) {
            return new AddressBlockResult(false, null, null);
        }

        String cleanAddress = address.trim();
        Optional<BlockedAddress> exactMatch = blockedAddressRepository.findExactMatch(cleanAddress);
        if (exactMatch.isPresent()) {
            LOG.warn("Address blocked (exact match): {}", cleanAddress);
            return new AddressBlockResult(true, new BlockedAddressDto(exactMatch.get()), "Address is blocked");
        }

        List<BlockedAddress> partialMatches = blockedAddressRepository.findPartialMatches(cleanAddress);
        if (!partialMatches.isEmpty()) {
            BlockedAddress match = partialMatches.get(0);
            LOG.warn("Address blocked (partial match): {} matched {}", cleanAddress, match.getAddress());
            return new AddressBlockResult(true, new BlockedAddressDto(match), "Address contains blocked location");
        }

        return new AddressBlockResult(false, null, null);
    }

    public BlockedAddressDto blockAddress(String address, String normalizedAddress, String reason, String blockedBy, BlockedAddress.BlockType blockType) {
        if (blockedAddressRepository.existsByAddressIgnoreCaseAndIsActiveTrue(address)) {
            throw new IllegalArgumentException("Address is already blocked: " + address);
        }

        BlockedAddress blockedAddress = new BlockedAddress(address, normalizedAddress, reason, blockedBy, blockType);
        BlockedAddress saved = blockedAddressRepository.save(blockedAddress);
        LOG.info("Blocked address: {} by {} - Reason: {}", address, blockedBy, reason);
        return new BlockedAddressDto(saved);
    }

    // Backwards-compatible wrapper used by controller: (address, reason, blockedBy)
    public BlockedAddressDto blockAddress(String address, String reason, String blockedBy) {
        // normalizedAddress = address, use EXACT_MATCH as default block type for this wrapper
        return blockAddress(address, address, reason, blockedBy, BlockedAddress.BlockType.EXACT_MATCH);
    }

    public void unblockAddress(Long id) {
        Optional<BlockedAddress> blockedAddress = blockedAddressRepository.findById(id);
        if (blockedAddress.isPresent()) {
            BlockedAddress address = blockedAddress.get();
            address.setIsActive(false);
            blockedAddressRepository.save(address);
            LOG.info("Unblocked address: {}", address.getAddress());
        } else {
            throw new IllegalArgumentException("Blocked address not found: " + id);
        }
    }

    public List<BlockedAddressDto> getAllBlockedAddresses() {
        return blockedAddressRepository.findByIsActiveTrue().stream().map(BlockedAddressDto::new).toList();
    }

    public Page<BlockedAddressDto> getAllBlockedAddresses(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return blockedAddressRepository.findByIsActiveTrueOrderByBlockedAtDesc(pageable).map(BlockedAddressDto::new);
    }

    public static class AddressBlockResult {
        private final boolean blocked;
        private final BlockedAddressDto blockedAddress;
        private final String reason;

        public AddressBlockResult(boolean blocked, BlockedAddressDto blockedAddress, String reason) {
            this.blocked = blocked;
            this.blockedAddress = blockedAddress;
            this.reason = reason;
        }

        public boolean isBlocked() { return blocked; }
        public BlockedAddressDto getBlockedAddress() { return blockedAddress; }
        public String getReason() { return reason; }
    }
}
