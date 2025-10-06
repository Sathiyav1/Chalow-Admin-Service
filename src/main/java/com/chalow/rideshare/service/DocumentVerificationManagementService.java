package com.chalow.rideshare.service;

import com.chalow.rideshare.dto.DriverDTO;
import com.chalow.rideshare.dto.UserDTO;
import com.chalow.rideshare.entity.DocumentStorage;
import com.chalow.rideshare.entity.DocumentUpload;
import com.chalow.rideshare.repository.DocumentUploadRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class DocumentVerificationManagementService {

    private static final Logger LOG = LoggerFactory.getLogger(DocumentVerificationManagementService.class);

    private final DocumentUploadRepository documentUploadRepository;
    private final DocumentVerificationService documentVerificationService;
    private final SecureDocumentService secureDocumentService;
    private final DriverService driverService;
    private final UserService userService;

    public DocumentVerificationManagementService(
            DocumentUploadRepository documentUploadRepository,
            DocumentVerificationService documentVerificationService,
            SecureDocumentService secureDocumentService,
            DriverService driverService,
            UserService userService) {
        this.documentUploadRepository = documentUploadRepository;
        this.documentVerificationService = documentVerificationService;
        this.secureDocumentService = secureDocumentService;
        this.driverService = driverService;
        this.userService = userService;
    }

    public DocumentVerificationResult retryUserDocumentVerification(Long userId, String documentType) {
        Optional<DocumentUpload> documentUploadOpt = documentUploadRepository.findByUserIdAndDocumentType(userId, documentType).stream().findFirst();
        if (documentUploadOpt.isEmpty()) {
            return new DocumentVerificationResult(false, "Document not found", null, 0.0);
        }
        DocumentUpload documentUpload = documentUploadOpt.get();
        if (documentUpload.getValidationStatus() == DocumentUpload.ValidationStatus.VALIDATED) {
            return new DocumentVerificationResult(false, "Document is already validated and cannot be retried", null, documentUpload.getValidationConfidence());
        }
        try {
            DocumentStorage document = secureDocumentService.retrieveDocument(documentUpload.getDocumentId(), userId);
            DriverDTO.DriverProfileResponse driverProfile = driverService.getDriverProfile(userId);
            UserDTO.UserResponse userResponse = userService.findById(documentUpload.getUserId());
            String expectedNumber = getExpectedNumberForDocumentType(driverProfile, documentType);
            String expectedName = userResponse.getFirstName() + " " + userResponse.getLastName();
            DocumentVerificationService.DocumentVerificationResult result =
                    documentVerificationService.verifyDocument(documentUpload, document, expectedNumber, expectedName);
            documentUploadRepository.save(documentUpload);
            if ("license".equalsIgnoreCase(documentType)) {
                retryFaceRecognition(userId, document);
            }
            return new DocumentVerificationResult(result.isVerified(), result.getMessage(), result.getExtractedNumber(), result.getConfidencePercentage());
        } catch (Exception e) {
            LOG.error("Error retrying document verification for user {} and document type {}", userId, documentType, e);
            return new DocumentVerificationResult(false, "Internal server error during verification retry", null, 0.0);
        }
    }

    public DocumentVerificationResult retryDriverDocumentVerification(Long driverId, String documentType) {
        Optional<DocumentUpload> documentUploadOpt = documentUploadRepository.findByDriverIdAndDocumentType(driverId, documentType);
        if (documentUploadOpt.isEmpty()) {
            return new DocumentVerificationResult(false, "Document not found", null, 0.0);
        }
        DocumentUpload documentUpload = documentUploadOpt.get();
        try {
            DocumentStorage document = secureDocumentService.retrieveDocument(documentUpload.getDocumentId(), documentUpload.getUserId());
            DriverDTO.DriverProfileResponse driverProfile = driverService.getDriverProfile(documentUpload.getUserId());
            UserDTO.UserResponse userResponse = userService.findById(documentUpload.getUserId());
            String expectedNumber = getExpectedNumberForDocumentType(driverProfile, documentType);
            String expectedName = userResponse.getFirstName() + " " + userResponse.getLastName();
            DocumentVerificationService.DocumentVerificationResult result =
                    documentVerificationService.verifyDocument(documentUpload, document, expectedNumber, expectedName);
            documentUploadRepository.save(documentUpload);
            if ("license".equalsIgnoreCase(documentType)) {
                retryFaceRecognition(documentUpload.getUserId(), document);
            }
            return new DocumentVerificationResult(result.isVerified(), result.getMessage(), result.getExtractedNumber(), result.getConfidencePercentage());
        } catch (Exception e) {
            LOG.error("Error in admin retry document verification for driver {} and document type {}", driverId, documentType, e);
            return new DocumentVerificationResult(false, "Internal server error during verification retry", null, 0.0);
        }
    }

    public DocumentVerificationResult updateUserDocumentAndRetry(Long userId, String documentType, MultipartFile file) {
        try {
            if (file.isEmpty() || isInValidDocumentFile(file)) {
                return new DocumentVerificationResult(false, "Invalid file. Please upload a valid image file.", null, 0.0);
            }
            var updatedProfile = driverService.uploadDriverDocument(userId, documentType, file);
            Optional<DocumentUpload> documentUploadOpt = documentUploadRepository.findByUserIdAndDocumentType(userId, documentType).stream().findFirst();
            if (documentUploadOpt.isEmpty()) {
                return new DocumentVerificationResult(false, "Document upload failed", null, 0.0);
            }
            DocumentUpload documentUpload = documentUploadOpt.get();
            return new DocumentVerificationResult(documentUpload.getValidationStatus() == DocumentUpload.ValidationStatus.VALIDATED, documentUpload.getValidationMessage(), null, documentUpload.getValidationConfidence());
        } catch (Exception e) {
            LOG.error("Error updating document and retrying verification for user {} and document type {}", userId, documentType, e);
            return new DocumentVerificationResult(false, "Internal server error during document update and verification", null, 0.0);
        }
    }

    public DocumentVerificationResult updateDriverDocumentAndRetry(Long driverId, String documentType, MultipartFile file) {
        try {
            if (file.isEmpty() || isInValidDocumentFile(file)) {
                return new DocumentVerificationResult(false, "Invalid file. Please upload a valid image file.", null, 0.0);
            }
            var updatedProfile = driverService.uploadDriverDocument(driverId, documentType, file);
            Optional<DocumentUpload> documentUploadOpt = documentUploadRepository.findByDriverIdAndDocumentType(driverId, documentType);
            if (documentUploadOpt.isEmpty()) {
                return new DocumentVerificationResult(false, "Document upload failed", null, 0.0);
            }
            DocumentUpload documentUpload = documentUploadOpt.get();
            return new DocumentVerificationResult(documentUpload.getValidationStatus() == DocumentUpload.ValidationStatus.VALIDATED, documentUpload.getValidationMessage(), null, documentUpload.getValidationConfidence());
        } catch (Exception e) {
            LOG.error("Error in admin update document and retry verification for driver {} and document type {}", driverId, documentType, e);
            return new DocumentVerificationResult(false, "Internal server error during document update and verification", null, 0.0);
        }
    }

    public DocumentVerificationStatusResponse getUserDocumentVerificationStatus(Long userId, String documentType) {
        try {
            Optional<DocumentUpload> documentUploadOpt = documentUploadRepository.findByUserIdAndDocumentType(userId, documentType).stream().findFirst();
            if (documentUploadOpt.isEmpty()) { return null; }
            DocumentUpload documentUpload = documentUploadOpt.get();
            return new DocumentVerificationStatusResponse(documentUpload.getValidationStatus(), documentUpload.getValidationMessage(), documentUpload.getValidationConfidence(), documentUpload.getValidatedAt(), documentUpload.getUploadedAt(), canRetryVerification(documentUpload));
        } catch (Exception e) {
            LOG.error("Error getting document verification status for user {} and document type {}", userId, documentType, e);
            return null;
        }
    }

    public DocumentVerificationResult adminManualVerificationOverride(Long driverId, String documentType, boolean approved, String reason) {
        try {
            Optional<DocumentUpload> documentUploadOpt = documentUploadRepository.findByDriverIdAndDocumentType(driverId, documentType);
            if (documentUploadOpt.isEmpty()) { return new DocumentVerificationResult(false, "Document not found", null, 0.0); }
            DocumentUpload documentUpload = documentUploadOpt.get();
            documentUpload.setValidationStatus(approved ? DocumentUpload.ValidationStatus.VALIDATED : DocumentUpload.ValidationStatus.REJECTED);
            documentUpload.setValidationMessage("Manual override by admin: " + reason);
            documentUpload.setValidationConfidence(approved ? 100.0 : 0.0);
            if (approved) { documentUpload.setValidatedAt(LocalDateTime.now()); }
            documentUploadRepository.save(documentUpload);
            return new DocumentVerificationResult(approved, documentUpload.getValidationMessage(), null, documentUpload.getValidationConfidence());
        } catch (Exception e) {
            LOG.error("Error in admin manual verification override for driver {} and document type {}", driverId, documentType, e);
            return new DocumentVerificationResult(false, "Internal server error during manual override", null, 0.0);
        }
    }

    public List<FailedVerificationResponse> getFailedVerifications() {
        try {
            List<DocumentUpload> rejectedDocuments = documentUploadRepository.findAll().stream().filter(doc -> doc.getValidationStatus() == DocumentUpload.ValidationStatus.REJECTED).toList();
            return rejectedDocuments.stream().map(doc -> {
                try {
                    UserDTO.UserResponse user = userService.findById(doc.getUserId());
                    return new FailedVerificationResponse(doc.getId(), doc.getUserId(), user.getFirstName() + " " + user.getLastName(), doc.getDocumentType(), doc.getValidationMessage(), doc.getValidationConfidence(), doc.getUploadedAt());
                } catch (Exception e) {
                    LOG.error("Error getting user info for document {}", doc.getId(), e);
                    return null;
                }
            }).filter(Objects::nonNull).collect(Collectors.toList());
        } catch (Exception e) {
            LOG.error("Error getting failed verifications", e);
            return List.of();
        }
    }

    private String getExpectedNumberForDocumentType(DriverDTO.DriverProfileResponse driverProfile, String documentType) {
        switch (documentType.toLowerCase()) {
            case "license": return driverProfile.getLicenseNumber();
            case "insurance": return driverProfile.getInsurancePolicyNumber();
            case "registration": return driverProfile.getVehicleRegistrationNumber();
            default: return null;
        }
    }

    private void retryFaceRecognition(Long userId, DocumentStorage licenseDocument) {
        try {
            LOG.info("Face recognition retry triggered for user {}", userId);
        } catch (Exception e) {
            LOG.error("Error during face recognition retry for user {}", userId, e);
        }
    }

    private boolean isInValidDocumentFile(MultipartFile file) {
        String contentType = file.getContentType();
        return contentType == null || (!contentType.startsWith("image/") && !contentType.equals("application/pdf"));
    }

    private boolean canRetryVerification(DocumentUpload documentUpload) {
        return documentUpload.getValidationStatus() != DocumentUpload.ValidationStatus.VALIDATED;
    }

    public record DocumentVerificationResult(boolean verified, String message, String extractedNumber, Double confidence) {}
    public record DocumentVerificationStatusResponse(DocumentUpload.ValidationStatus status, String message, Double confidence, LocalDateTime validatedAt, LocalDateTime uploadedAt, boolean canRetry) {}
    public record FailedVerificationResponse(Long documentId, Long userId, String userName, String documentType, String failureReason, Double confidence, LocalDateTime uploadedAt) {}
}
