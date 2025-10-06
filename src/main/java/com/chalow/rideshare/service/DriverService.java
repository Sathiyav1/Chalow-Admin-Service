package com.chalow.rideshare.service;

import com.chalow.rideshare.dto.DriverDTO;
import com.chalow.rideshare.entity.DocumentUpload;
import com.chalow.rideshare.repository.DocumentUploadRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;
import java.util.Optional;

@Service
public class DriverService {

    private static final Logger LOG = LoggerFactory.getLogger(DriverService.class);

    private final DocumentUploadRepository documentUploadRepository;
    private final SecureDocumentService secureDocumentService;

    public DriverService(DocumentUploadRepository documentUploadRepository, SecureDocumentService secureDocumentService) {
        this.documentUploadRepository = documentUploadRepository;
        this.secureDocumentService = secureDocumentService;
    }

    public List<DriverDTO.PendingDriverResponse> getPendingDrivers() {
        // simplified stub: in real implementation, query users with driver pending status
        return List.of();
    }

    public DriverDTO.DriverProfileResponse getDriverProfile(Long userId) {
        // simplified stub: return minimal profile
        return new DriverDTO.DriverProfileResponse(userId, "", "", "", "", "", "");
    }

    public DriverDTO.DriverDetailsResponse getDriverDetailsForApproval(Long driverId) {
        // simplified stub
        return new DriverDTO.DriverDetailsResponse(driverId, "", "", "", "", "");
    }

    public boolean approveDriver(Long driverId) {
        // simplified: set driver approved flag
        LOG.info("Driver {} approved", driverId);
        return true;
    }

    public DocumentUpload uploadDriverDocument(Long driverId, String documentType, MultipartFile file) throws Exception {
        // store file through secureDocumentService and create DocumentUpload entry
        try (InputStream in = file.getInputStream()) {
            var ds = secureDocumentService.storeDocument(in, file.getOriginalFilename(), file.getContentType(), file.getSize());
            DocumentUpload upload = new DocumentUpload();
            upload.setDriverId(driverId);
            upload.setUserId(driverId);
            upload.setDocumentType(documentType);
            upload.setDocumentId(ds.getDocumentId());
            upload.setValidationStatus(DocumentUpload.ValidationStatus.PENDING);
            documentUploadRepository.save(upload);
            return upload;
        }
    }
}
