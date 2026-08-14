package ph.gov.dpwh.bac.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ph.gov.dpwh.bac.model.SignOffDocument;
import ph.gov.dpwh.bac.repository.SignOffDocumentRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SignOffService {

    private final SignOffDocumentRepository repo;
    private final AuditService audit;

    public List<SignOffDocument> findPending() {
        return repo.findBySignedFalseOrderByDueDateAsc();
    }

    public List<SignOffDocument> findSigned() {
        return repo.findBySignedTrueOrderBySignedAtDesc();
    }

    @Transactional
    public SignOffDocument sign(SignOffDocument doc) {
        String actor = SecurityContextHolder.getContext().getAuthentication().getName();
        doc.setSigned(true);
        doc.setSignedBy(actor);
        doc.setSignedAt(LocalDateTime.now());
        SignOffDocument saved = repo.save(doc);
        audit.log(
            "Digitally signed " + doc.getDocumentType() + " — " + doc.getDocumentReference(),
            "Sign-offs",
            doc.getDocumentReference()
        );
        return saved;
    }

    public long countPending() {
        return repo.findBySignedFalseOrderByDueDateAsc().size();
    }
}
