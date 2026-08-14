package ph.gov.dpwh.bac.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "signoff_documents")
@Getter @Setter @NoArgsConstructor
public class SignOffDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String documentId;

    @Column(nullable = false)
    private String documentType;

    @Column(nullable = false)
    private String documentReference;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private String pendingFrom;

    private LocalDate dueDate;

    private String priority;

    private boolean signed;

    private String signedBy;

    private String signatoryRole;

    private LocalDateTime signedAt;

    private String ipAddress;
}
