package ph.gov.dpwh.bac.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import ph.gov.dpwh.bac.model.enums.PRStatus;
import ph.gov.dpwh.bac.model.enums.ProcurementMode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "purchase_requests")
@Getter @Setter @NoArgsConstructor
public class PurchaseRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 20)
    private String prNumber;

    @NotBlank
    @Column(nullable = false)
    private String projectTitle;

    @Column(columnDefinition = "TEXT")
    private String technicalSpecifications;

    @NotBlank
    private String requestingDivision;

    @NotBlank
    private String requestingOfficer;

    @NotNull
    @DecimalMin("0.01")
    @Column(precision = 15, scale = 2)
    private BigDecimal approvedBudgetForContract;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProcurementMode procurementMode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PRStatus status = PRStatus.DRAFT;

    private String fundSource;

    private String appReference;

    private String philgepsReference;

    @Column(nullable = false)
    private LocalDate dateFiled = LocalDate.now();

    private LocalDate dateApproved;

    private String approvingAuthority;

    // Document checklist flags
    private boolean hasIndorsementLetter;
    private boolean hasAppInclusion;
    private boolean hasSaro;
    private boolean hasTechnicalSpecs;
    private boolean hasAuthorityToPurchase;
    private boolean hasPpmpExtract;
}
