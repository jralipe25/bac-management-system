package ph.gov.dpwh.bac.model.enums;

public enum PRStatus {
    DRAFT, APPROVED, FOR_BAC, CANCELLED;

    @Override
    public String toString() {
        return name().replace('_', '-');
    }
}
