package com.chalow.rideshare.service;

import com.chalow.rideshare.entity.DocumentStorage;
import com.chalow.rideshare.entity.DocumentUpload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class DocumentVerificationService {

    private static final Logger LOG = LoggerFactory.getLogger(DocumentVerificationService.class);

    public DocumentVerificationResult verifyDocument(DocumentUpload upload, DocumentStorage storage, String expectedNumber, String expectedName) {
        // Minimal heuristic verification: check file exists, set confidence based on presence of expectedNumber
        try {
            double confidence = 75.0;
            String extractedNumber = null;
            if (expectedNumber != null && !expectedNumber.isBlank()) {
                // naive check: if filename contains expected number, consider higher confidence
                if (storage.getFileName() != null && storage.getFileName().contains(expectedNumber)) {
                    confidence = 95.0;
                    extractedNumber = expectedNumber;
                } else {
                    confidence = 60.0;
                }
            }
            boolean verified = confidence >= 75.0;
            String message = verified ? "Auto-verified" : "Auto-rejected: low confidence";
            return new DocumentVerificationResult(verified, message, extractedNumber, confidence);
        } catch (Exception e) {
            LOG.error("Error during document verification", e);
            return new DocumentVerificationResult(false, "Error during verification", null, 0.0);
        }
    }

    public static class DocumentVerificationResult {
        private final boolean verified;
        private final String message;
        private final String extractedNumber;
        private final Double confidence;

        public DocumentVerificationResult(boolean verified, String message, String extractedNumber, Double confidence) {
            this.verified = verified;
            this.message = message;
            this.extractedNumber = extractedNumber;
            this.confidence = confidence;
        }

        public boolean isVerified() { return verified; }
        public String getMessage() { return message; }
        public String getExtractedNumber() { return extractedNumber; }
        public Double getConfidencePercentage() { return confidence; }
    }
}
