package pl.piomin.services.employee.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import pl.piomin.services.employee.dto.DocumentUploadRequestDTO;
import pl.piomin.services.employee.exception.ErrorResponse;
import pl.piomin.services.employee.repository.EmployeeRepository;
import pl.piomin.services.employee.repository.EmployeeDocumentRepository;

import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.util.Set;

@Service
public class DocumentStorageServiceImplementation implements DocumentStorageService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeDocumentRepository employeeDocumentRepository;
    private final S3Presigner s3Presigner;
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf",
            "image/jpeg",
            "image/png"
    );
    @Value("${app.aws.s3.bucket}")
    private String bucketName;
    private static final long MAX_FILE_SIZE_BYTES = 5*1024*1024;

    private void validateFile(DocumentUploadRequestDTO documentUploadRequestDTO){
        if (!ALLOWED_CONTENT_TYPES.contains(request.getContentType())) {
            throw new IllegalArgumentException("Unsupported file type");
        }

        if (request.getSizeBytes() > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("File size exceeds 5 MB");
        }
    }

    public DocumentStorageServiceImplementation(
            EmployeeRepository employeeRepository,
            EmployeeDocumentRepository employeeDocumentRepository,
            S3Presigner s3Presigner
    ) {
        this.employeeRepository = employeeRepository;
        this.employeeDocumentRepository = employeeDocumentRepository;
        this.s3Presigner = s3Presigner;
    }
    private void validateEmployee(Long employeeId) {

      if(!employeeRepository.existsById(employeeId)){
          throw new EmployeeNotFoundException("Employee not found with that id");
      }
    }
}