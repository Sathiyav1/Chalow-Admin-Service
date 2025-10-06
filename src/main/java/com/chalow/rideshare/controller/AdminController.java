package com.chalow.rideshare.controller;

import com.chalow.rideshare.dto.DriverDTO;
import com.chalow.rideshare.dto.UserDTO;
import com.chalow.rideshare.entity.BlockedAddress;
import com.chalow.rideshare.entity.DocumentUpload;
import com.chalow.rideshare.service.AddressBlockingService;
import com.chalow.rideshare.service.DataArchivalService;
import com.chalow.rideshare.service.DocumentVerificationManagementService;
import com.chalow.rideshare.service.DriverService;
import com.chalow.rideshare.service.KeycloakAdminService;
import com.chalow.rideshare.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final DataArchivalService archivalService;
    private final AddressBlockingService addressBlockingService;
    private final DocumentVerificationManagementService documentVerificationManagementService;
    private final KeycloakAdminService keycloakAdminService;
    private final UserService userService;
    private final DriverService driverService;

    public AdminController(DataArchivalService archivalService, AddressBlockingService addressBlockingService,
                           DocumentVerificationManagementService documentVerificationManagementService,
                           KeycloakAdminService keycloakAdminService, UserService userService, DriverService driverService) {
        this.archivalService = archivalService;
        this.addressBlockingService = addressBlockingService;
        this.documentVerificationManagementService = documentVerificationManagementService;
        this.keycloakAdminService = keycloakAdminService;
        this.userService = userService;
        this.driverService = driverService;
    }

    @GetMapping("/archival/stats")
    public ResponseEntity<DataArchivalService.ArchivalStats> getArchivalStats() {
        return ResponseEntity.ok(archivalService.getArchivalStats());
    }

    @PostMapping("/archival/run")
    public ResponseEntity<Void> runArchivalNow() {
        archivalService.archiveOldCompletedRides();
        return ResponseEntity.accepted().build();
    }

    @DeleteMapping("/archival/cleanup")
    public ResponseEntity<Void> cleanupArchivedData() {
        archivalService.deleteExpiredArchivedRecords();
        return ResponseEntity.accepted().build();
    }

    @GetMapping("/blocked-addresses")
    public ResponseEntity<?> getBlockedAddresses(@RequestParam(defaultValue = "0") int page,
                                                                     @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(addressBlockingService.getAllBlockedAddresses(page, size));
    }

    @PostMapping("/blocked-addresses")
    public ResponseEntity<?> blockAddress(@RequestBody BlockedAddress request) {
        return ResponseEntity.ok(addressBlockingService.blockAddress(request.getAddress(), request.getBlockReason(), request.getBlockedBy()));
    }

    @DeleteMapping("/blocked-addresses/{id}")
    public ResponseEntity<Void> unblockAddress(@PathVariable Long id) {
        addressBlockingService.unblockAddress(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/drivers/pending")
    public ResponseEntity<List<DriverDTO.PendingDriverResponse>> getPendingDrivers() {
        return ResponseEntity.ok(driverService.getPendingDrivers());
    }

    @PostMapping("/drivers/{id}/approve")
    public ResponseEntity<Void> approveDriver(@PathVariable Long id) {
        driverService.approveDriver(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/drivers/{id}/document/{type}")
    public ResponseEntity<DocumentUpload> getDriverDocument(@PathVariable Long id, @PathVariable String type) {
        // in real system, would stream bytes; return metadata for admin UI
        return ResponseEntity.ok(documentVerificationManagementService.getUserDocumentVerificationStatus(id, type) == null ? null : null);
    }

    @PostMapping("/drivers/{id}/document/{type}/retry")
    public ResponseEntity<DocumentVerificationManagementService.DocumentVerificationResult> retryDriverDocument(@PathVariable Long id, @PathVariable String type) {
        return ResponseEntity.ok(documentVerificationManagementService.retryDriverDocumentVerification(id, type));
    }

    @PostMapping("/drivers/{id}/document/{type}/update")
    public ResponseEntity<DocumentVerificationManagementService.DocumentVerificationResult> updateDriverDocument(@PathVariable Long id, @PathVariable String type, @RequestParam("file") MultipartFile file) {
        try {
            return ResponseEntity.ok(documentVerificationManagementService.updateDriverDocumentAndRetry(id, type, file));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/documents/failed")
    public ResponseEntity<List<DocumentVerificationManagementService.FailedVerificationResponse>> getFailedVerifications() {
        return ResponseEntity.ok(documentVerificationManagementService.getFailedVerifications());
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserDTO.UserResponse> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.findById(id));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        keycloakAdminService.deleteUser(id.toString());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/users/{id}/password")
    public ResponseEntity<Void> changeUserPassword(@PathVariable Long id, @RequestParam("password") String password) {
        keycloakAdminService.changeUserPasswordByEmail(id.toString(), password);
        return ResponseEntity.noContent().build();
    }
}