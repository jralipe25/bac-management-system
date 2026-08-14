package ph.gov.dpwh.bac.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "contract_awards")
@Getter @Setter @NoArgsConstructor
public class ContractAward {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String noaReference;

    @OneToOne
    @JoinColumn(name = "bid_id", nullable = false)
    private Bid bid;

    @Column(nullable = false)
    private String awardeeName;

    @Column(precision = 15, scale = 2, nullable = false)
    private BigDecimal contractAmount;

    private LocalDate noaDate;

    private LocalDate contractSigningDate;

    private LocalDate noticeToProceeedDate;

    private LocalDate implementationStartDate;

    private Integer contractDurationDays;

    // Performance security
    private boolean performanceBondReceived;
    private LocalDate performanceBondDate;
    private BigDecimal performanceBondAmount;

    private boolean insuranceCertificateReceived;

    private boolean contractUploaded;

    private boolean ntpIssued;
}
