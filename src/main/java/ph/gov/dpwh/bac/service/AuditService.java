package ph.gov.dpwh.bac.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import ph.gov.dpwh.bac.model.AuditLog;
import ph.gov.dpwh.bac.repository.AuditLogRepository;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository repo;

    public void log(String action, String module, String documentReference) {
        String actor = resolveActor();
        String role  = resolveRole();

        AuditLog entry = new AuditLog();
        entry.setTimestamp(LocalDateTime.now());
        entry.setActor(actor);
        entry.setRole(role);
        entry.setAction(action);
        entry.setModule(module);
        entry.setDocumentReference(documentReference);
        repo.save(entry);
    }

    private String resolveActor() {
        try {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (Exception e) {
            return "System";
        }
    }

    private String resolveRole() {
        try {
            return SecurityContextHolder.getContext()
                    .getAuthentication()
                    .getAuthorities()
                    .stream()
                    .findFirst()
                    .map(Object::toString)
                    .orElse("UNKNOWN")
                    .replace("ROLE_", "");
        } catch (Exception e) {
            return "SYSTEM";
        }
    }
}
