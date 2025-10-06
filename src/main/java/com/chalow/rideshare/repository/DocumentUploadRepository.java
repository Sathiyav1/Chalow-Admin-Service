package com.chalow.rideshare.repository;

import com.chalow.rideshare.entity.DocumentUpload;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DocumentUploadRepository extends JpaRepository<DocumentUpload, Long> {

  @Modifying
  @Query("DELETE FROM DocumentUpload du WHERE du.userId = :userId")
  int deleteByUserId(@Param("userId") Long userId);

  List<DocumentUpload> findByUserId(Long userId);

  Optional<DocumentUpload> findByDocumentId(Long documentId);

  List<DocumentUpload> findByValidationStatus(DocumentUpload.ValidationStatus validationStatus);

  List<DocumentUpload> findByDocumentType(String documentType);

  List<DocumentUpload> findByUserIdAndDocumentType(Long userId, String documentType);

  @Query(
      "SELECT du FROM DocumentUpload du "
          + "WHERE du.linkedToDriverProfile = false "
          + "AND du.validationStatus != 'VALIDATED' "
          + "AND du.expiresAt < :currentTime")
  List<DocumentUpload> findExpiredUnlinkedDocuments(@Param("currentTime") LocalDateTime currentTime);

  @Query("SELECT du FROM DocumentUpload du WHERE du.userId = :userId ORDER BY du.uploadedAt DESC")
  List<DocumentUpload> findByUserIdOrderByUploadedAtDesc(@Param("userId") Long userId);

  @Query("SELECT d FROM DocumentUpload d WHERE d.driverId = ?1 AND d.documentType = ?2")
  Optional<DocumentUpload> findByDriverIdAndDocumentType(Long driverId, String documentType);

  // Additional convenience queries used by admin workflows
  @Query("SELECT d FROM DocumentUpload d WHERE d.originalFilename LIKE %:searchText%")
  List<DocumentUpload> findByOriginalFilenameContaining(@Param("searchText") String searchText);

  @Query("SELECT du FROM DocumentUpload du WHERE du.markedForDeletion = true")
  List<DocumentUpload> findDocumentsMarkedForDeletion();

  long countByUserId(Long userId);
}
