package pl.piomin.services.employee.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.piomin.services.employee.dto.DocumentUploadRequestDTO;
import pl.piomin.services.employee.dto.DocumentUploadResponseDTO;
import pl.piomin.services.employee.service.DocumentStorageService;

@RestController
@RequestMapping("/employees/{employeeId}/documents")
public class EmployeeDocumentController {
private final DocumentStorageService documentStorageService;
public EmployeeDocumentController(DocumentStorageService documentStorageService){
    this.documentStorageService = documentStorageService;
}
@PostMapping("/upload-url")
public ResponseEntity<DocumentUploadResponseDTO> generateUploadUrl(
        @PathVariable Long employeeId, @Valid @RequestBody DocumentUploadRequestDTO documentUploadRequestDTO
){
    DocumentUploadResponseDTO response = documentStorageService.generateDocumentUploadUrl(
            employeeId, documentUploadRequestDTO
    );
    return ResponseEntity.status(HttpStatus.CREATED).body(response);

}
}
