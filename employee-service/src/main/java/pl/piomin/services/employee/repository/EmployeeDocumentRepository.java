package pl.piomin.services.employee.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.piomin.services.employee.entity.EmployeeDocument;
import pl.piomin.services.employee.enums.DocumentStatus;
import pl.piomin.services.employee.enums.DocumentType;

import java.util.List;
import java.util.Optional;

public interface EmployeeDocumentRepository extends JpaRepository<EmployeeDocument, Long> {

    List<EmployeeDocument> findByEmployeeIdAndStatus(
            Long employeeId,
            DocumentStatus status
    );

    Optional<EmployeeDocument> findByIdAndEmployeeId(
            Long documentId,
            Long employeeId
    );

    boolean existsByEmployeeIdAndDocumentTypeAndStatusNot(
            Long employeeId,
            DocumentType documentType,
            DocumentStatus status
    );

    boolean existsByEmployeeIdAndDocumentTypeAndStatusIn(
            Long employeeId,
            DocumentType documentType,
            List<DocumentStatus> statuses
    );

}