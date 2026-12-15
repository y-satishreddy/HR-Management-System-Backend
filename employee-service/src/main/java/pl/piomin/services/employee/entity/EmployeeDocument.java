package pl.piomin.services.employee.entity;

import jakarta.persistence.*;
import pl.piomin.services.employee.enums.DocumentStatus;
import pl.piomin.services.employee.enums.DocumentType;

import java.time.LocalDateTime;

@Entity
@Table(name="employee_documents")
public class EmployeeDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long employeeId;

    @Enumerated(EnumType.STRING)
    private DocumentType documentType;

    private String s3Key;

    private String contentType;

    private Long sizeBytes;

    @Enumerated(EnumType.STRING)
    private DocumentStatus documentStatus;

    private LocalDateTime uploadedAt;

    private LocalDateTime createdAt;

    protected EmployeeDocument() {
    }

    public EmployeeDocument(
            Long employeeId,
            DocumentType documentType,
            String s3Key,
            String contentType,
            Long sizeBytes,
            DocumentStatus status,
            LocalDateTime createdAt
    ) {
        this.employeeId = employeeId;
        this.documentType = documentType;
        this.s3Key = s3Key;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
        this.documentStatus = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public DocumentType getDocumentType() {
        return documentType;
    }

    public String getS3Key() {
        return s3Key;
    }

    public String getContentType() {
        return contentType;
    }

    public Long getSizeBytes() {
        return sizeBytes;
    }

    public DocumentStatus getStatus() {
        return documentStatus;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setStatus(DocumentStatus status) {
        this.documentStatus = status;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }
}
