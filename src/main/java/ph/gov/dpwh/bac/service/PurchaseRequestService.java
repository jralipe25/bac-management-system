package ph.gov.dpwh.bac.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ph.gov.dpwh.bac.model.PurchaseRequest;
import ph.gov.dpwh.bac.model.enums.PRStatus;
import ph.gov.dpwh.bac.repository.PurchaseRequestRepository;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PurchaseRequestService {

    private final PurchaseRequestRepository repo;
    private final AuditService audit;

    public List<PurchaseRequest> findAll() {
        return repo.findAllOrderedByDate();
    }

    public List<PurchaseRequest> findByStatus(PRStatus status) {
        return repo.findByStatus(status);
    }

    @Transactional
    public PurchaseRequest save(PurchaseRequest pr) {
        boolean isNew = pr.getId() == null;
        if (isNew) {
            pr.setPrNumber(generatePrNumber());
        }
        PurchaseRequest saved = repo.save(pr);
        audit.log(
            isNew ? "Filed Purchase Request " + saved.getPrNumber() : "Updated Purchase Request " + saved.getPrNumber(),
            "Purchase Requests",
            saved.getPrNumber()
        );
        return saved;
    }

    @Transactional
    public PurchaseRequest approve(PurchaseRequest pr, String authority) {
        pr.setStatus(PRStatus.APPROVED);
        pr.setDateApproved(LocalDate.now());
        pr.setApprovingAuthority(authority);
        PurchaseRequest saved = repo.save(pr);
        audit.log("Approved Purchase Request " + pr.getPrNumber(), "Purchase Requests", pr.getPrNumber());
        return saved;
    }

    @Transactional
    public PurchaseRequest forwardToBAC(PurchaseRequest pr) {
        pr.setStatus(PRStatus.FOR_BAC);
        PurchaseRequest saved = repo.save(pr);
        audit.log("Forwarded " + pr.getPrNumber() + " to BAC", "Purchase Requests", pr.getPrNumber());
        return saved;
    }

    @Transactional
    public void delete(PurchaseRequest pr) {
        audit.log("Deleted Purchase Request " + pr.getPrNumber(), "Purchase Requests", pr.getPrNumber());
        repo.delete(pr);
    }

    public long countByStatus(PRStatus status) {
        return repo.countByStatus(status);
    }

    private String generatePrNumber() {
        int year = LocalDate.now().getYear();
        long count = repo.count() + 1;
        return String.format("PR-%d-%03d", year, count);
    }
}
