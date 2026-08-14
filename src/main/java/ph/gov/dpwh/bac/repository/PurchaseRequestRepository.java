package ph.gov.dpwh.bac.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ph.gov.dpwh.bac.model.PurchaseRequest;
import ph.gov.dpwh.bac.model.enums.PRStatus;

import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseRequestRepository extends JpaRepository<PurchaseRequest, Long> {

    Optional<PurchaseRequest> findByPrNumber(String prNumber);

    List<PurchaseRequest> findByStatus(PRStatus status);

    List<PurchaseRequest> findByRequestingDivisionContainingIgnoreCase(String division);

    @Query("SELECT COUNT(pr) FROM PurchaseRequest pr WHERE pr.status = :status")
    long countByStatus(PRStatus status);

    @Query("SELECT pr FROM PurchaseRequest pr ORDER BY pr.dateFiled DESC")
    List<PurchaseRequest> findAllOrderedByDate();
}
