package pl.piomin.services.employee.service;

import pl.piomin.services.employee.dto.DocumentUploadRequestDTO;
import pl.piomin.services.employee.dto.DocumentUploadResponseDTO;

public interface DocumentStorageService {
    public DocumentUploadResponseDTO generateDocumentUploadUrl(
            Long employeeId,
            DocumentUploadRequestDTO request
    );
}
