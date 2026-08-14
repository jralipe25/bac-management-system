package ph.gov.dpwh.bac.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "bidder_entries")
@Getter @Setter @NoArgsConstructor
public class BidderEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bid_id", nullable = false)
    private Bid bid;

    @Column(nullable = false)
    private String companyName;

    @Column(precision = 15, scale = 2)
    private BigDecimal financialBid;

    private boolean technicallyCompliant;

    private boolean postQualificationPassed;

    private Integer rank;

    // LCRB = Lowest Calculated Responsive Bid
    private boolean isLcrb;

    private String eligibilityStatus;

    private String notes;
}
