package ph.gov.dpwh.bac.model;

import jakarta.persistence.*;
import lombok.*;
import ph.gov.dpwh.bac.model.enums.BidStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bids")
@Getter @Setter @NoArgsConstructor
public class Bid {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 20)
    private String itbReference;

    @Column(nullable = false)
    private String projectTitle;

    private String philgepsReference;

    @Column(precision = 15, scale = 2, nullable = false)
    private BigDecimal approvedBudgetForContract;

    @Enumerated(EnumType.STRING)
    private BidStatus status = BidStatus.POSTED;

    private LocalDate preBidConferenceDate;

    private LocalDate submissionDeadline;

    private LocalDate bidOpeningDate;

    @OneToOne
    @JoinColumn(name = "purchase_request_id")
    private PurchaseRequest purchaseRequest;

    @OneToMany(mappedBy = "bid", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BidderEntry> bidderEntries = new ArrayList<>();

    // Checklist fields
    private boolean itbPostedPhilgeps;
    private boolean biddingDocsPrepared;
    private boolean preBidConducted;
    private boolean preBidMinutesRecorded;
    private boolean bidBulletinsIssued;
    private boolean bidSecurityFormsProvided;
    private boolean observersNotified;
    private boolean bidOpeningLogPrepared;
}
