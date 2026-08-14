package ph.gov.dpwh.bac.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ph.gov.dpwh.bac.model.Bid;
import ph.gov.dpwh.bac.model.enums.BidStatus;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BidRepository extends JpaRepository<Bid, Long> {

    List<Bid> findByStatus(BidStatus status);

    List<Bid> findBySubmissionDeadlineBefore(LocalDate date);

    List<Bid> findBySubmissionDeadlineBetween(LocalDate from, LocalDate to);
}
