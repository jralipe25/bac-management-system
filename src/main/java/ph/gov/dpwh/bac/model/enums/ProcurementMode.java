package ph.gov.dpwh.bac.model.enums;

public enum ProcurementMode {
    PUBLIC_BIDDING("Public Bidding"),
    SHOPPING("Shopping"),
    DIRECT_CONTRACTING("Direct Contracting"),
    NEGOTIATED_PROCUREMENT("Negotiated Procurement"),
    REPEAT_ORDER("Repeat Order"),
    LIMITED_SOURCE_BIDDING("Limited Source Bidding");

    private final String label;

    ProcurementMode(String label) { this.label = label; }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }
}
