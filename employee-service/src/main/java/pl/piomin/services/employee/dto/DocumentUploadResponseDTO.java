package pl.piomin.services.employee.dto;

import java.time.LocalDateTime;

public class DocumentUploadResponseDTO {

    private Long documentId;

    private String uploadUrl;

    private LocalDateTime expiresAt;

    public DocumentUploadResponseDTO() {
    }

    public DocumentUploadResponseDTO(
            Long documentId,
            String uploadUrl,
            LocalDateTime expiresAt
    ) {
        this.documentId = documentId;
        this.uploadUrl = uploadUrl;
        this.expiresAt = expiresAt;
    }

    public Long getDocumentId() {
        return documentId;
    }

    public void setDocumentId(Long documentId) {
        this.documentId = documentId;
    }

    public String getUploadUrl() {
        return uploadUrl;
    }

    public void setUploadUrl(String uploadUrl) {
        this.uploadUrl = uploadUrl;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }
}