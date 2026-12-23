package pl.piomin.services.employee.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import pl.piomin.services.employee.dto.DocumentUploadRequestDTO;
import pl.piomin.services.employee.dto.DocumentUploadResponseDTO;
import pl.piomin.services.employee.entity.EmployeeDocument;
import pl.piomin.services.employee.enums.DocumentStatus;
import pl.piomin.services.employee.enums.DocumentType;
import pl.piomin.services.employee.exception.DocumentException;
import pl.piomin.services.employee.exception.EmployeeNotFoundException;
import pl.piomin.services.employee.repository.EmployeeDocumentRepository;
import pl.piomin.services.employee.repository.EmployeeRepository;

import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class DocumentStorageServiceImplementation
        implements DocumentStorageService {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf",
            "image/jpeg",
            "image/png"
    );

    private static final long MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024;

    private final EmployeeRepository employeeRepository;
    private final EmployeeDocumentRepository employeeDocumentRepository;
    private final S3Presigner s3Presigner;

    @Value("${app.aws.s3.bucket}")
    private String bucketName;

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

        if (!employeeRepository.existsById(employeeId)) {
            throw new EmployeeNotFoundException(
                    "Employee not found with that id"
            );
        }
    }

    private void validateFile(DocumentUploadRequestDTO request) {

        if (!ALLOWED_CONTENT_TYPES.contains(request.getContentType())) {
            throw new DocumentException(
                    HttpStatus.BAD_REQUEST,
                    "UNSUPPORTED_FILE_TYPE",
                    "Unsupported file type"
            );
        }

        if (request.getSizeBytes() > MAX_FILE_SIZE_BYTES) {
            throw new DocumentException(
                    HttpStatus.BAD_REQUEST,
                    "FILE_TOO_LARGE",
                    "File size exceeds 5 MB"
            );
        }
    }

    private void validateDuplicateDocument(
            Long employeeId,
            DocumentType documentType
    ) {
        if (documentType == DocumentType.OTHER) {
            return;
        }

        boolean alreadyExists =
                employeeDocumentRepository
                        .existsByEmployeeIdAndDocumentTypeAndStatusIn(
                                employeeId,
                                documentType,
                                List.of(
                                        DocumentStatus.PENDING_UPLOAD,
                                        DocumentStatus.UPLOADED
                                )
                        );

        if (alreadyExists) {
            throw new DocumentException(
                    HttpStatus.CONFLICT,
                    "DOCUMENT_ALREADY_EXISTS",
                    "A document of this type already exists or is being uploaded"
            );
        }
    }

    private String generateS3Key(
            Long employeeId,
            DocumentType documentType,
            String fileName
    ) {
        String sanitizedFileName =
                fileName.replaceAll("[^a-zA-Z0-9._-]", "_");

        String uniqueFileName = UUID.randomUUID()
                + "-" + sanitizedFileName;

        return "employees/" + employeeId
                + "/" + documentType
                + "/" + uniqueFileName;
    }

    private EmployeeDocument savePendingDocument(
            Long employeeId,
            DocumentUploadRequestDTO request,
            String s3Key
    ) {
        EmployeeDocument document = new EmployeeDocument(
                employeeId,
                request.getDocumentType(),
                s3Key,
                request.getContentType(),
                request.getSizeBytes(),
                DocumentStatus.PENDING_UPLOAD,
                LocalDateTime.now()
        );

        return employeeDocumentRepository.save(document);
    }

    private String generateUploadUrl(
            String s3Key,
            String contentType
    ) {
        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(s3Key)
                .contentType(contentType)
                .build();

        PutObjectPresignRequest presignRequest =
                PutObjectPresignRequest.builder()
                        .signatureDuration(Duration.ofMinutes(10))
                        .putObjectRequest(putObjectRequest)
                        .build();

        return s3Presigner.presignPutObject(presignRequest)
                .url()
                .toString();
    }

    @Override
    public DocumentUploadResponseDTO generateDocumentUploadUrl(
            Long employeeId,
            DocumentUploadRequestDTO request
    ) {
        // 1. Validate employee
        validateEmployee(employeeId);

        // 2. Validate file type and size
        validateFile(request);

        // 3. Validate duplicate document
        validateDuplicateDocument(employeeId, request.getDocumentType());

        // 4. Generate S3 key
        String s3Key = generateS3Key(
                employeeId,
                request.getDocumentType(),
                request.getFileName()
        );

        // 5. Save document metadata
        EmployeeDocument document = savePendingDocument(
                employeeId,
                request,
                s3Key
        );

        // 6. Generate presigned upload URL
        String uploadUrl = generateUploadUrl(
                s3Key,
                request.getContentType()
        );

        // 7. Calculate expiration time
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(10);

        // 8. Return response
        return new DocumentUploadResponseDTO(
                document.getId(),
                uploadUrl,
                expiresAt
        );
    }
}