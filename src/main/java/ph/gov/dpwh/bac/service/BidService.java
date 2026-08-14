package ph.gov.dpwh.bac.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ph.gov.dpwh.bac.model.Bid;
import ph.gov.dpwh.bac.model.BidderEntry;
import ph.gov.dpwh.bac.model.enums.BidStatus;
import ph.gov.dpwh.bac.repository.BidRepository;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
public class BidService {

    private final BidRepository repo;
    private final AuditService audit;

    public List<Bid> findAll() {
        return repo.findAll();
    }

    @Transactional
    public Bid save(Bid bid) {
        Bid saved = repo.save(bid);
        audit.log("Saved Bid " + saved.getItbReference(), "Bidding", saved.getItbReference());
        return saved;
    }

    @Transactional
    public Bid openBidding(Bid bid) {
        bid.setStatus(BidStatus.OPEN_FOR_SUBMISSION);
        Bid saved = repo.save(bid);
        audit.log("Opened bidding for " + bid.getItbReference(), "Bidding", bid.getItbReference());
        return saved;
    }

    @Transactional
    public Bid recordBidOpening(Bid bid) {
        bid.setStatus(BidStatus.BID_OPENING_DONE);
        // Rank technically compliant bidders by financial bid ascending
        List<BidderEntry> compliant = bid.getBidderEntries().stream()
                .filter(BidderEntry::isTechnicallyCompliant)
                .sorted(Comparator.comparing(BidderEntry::getFinancialBid))
                .toList();
        AtomicInteger rank = new AtomicInteger(1);
        compliant.forEach(b -> {
            b.setRank(rank.getAndIncrement());
            b.setLcrb(b.getRank() == 1);
        });
        Bid saved = repo.save(bid);
        audit.log("Recorded bid opening for " + bid.getItbReference(), "Bidding", bid.getItbReference());
        return saved;
    }

    public long countActive() {
        return repo.findAll().stream()
                .filter(b -> b.getStatus() != BidStatus.AWARDED && b.getStatus() != BidStatus.FAILED)
                .count();
    }
}
