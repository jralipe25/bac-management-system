package ph.gov.dpwh.bac.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ph.gov.dpwh.bac.model.SignOffDocument;

import java.util.List;

@Repository
public interface SignOffDocumentRepository extends JpaRepository<SignOffDocument, Long> {

    List<SignOffDocument> findBySignedFalseOrderByDueDateAsc();

    List<SignOffDocument> findByPendingFromOrderByDueDateAsc(String pendingFrom);

    List<SignOffDocument> findBySignedTrueOrderBySignedAtDesc();
}
