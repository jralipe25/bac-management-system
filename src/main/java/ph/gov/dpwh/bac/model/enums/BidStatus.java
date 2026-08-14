package ph.gov.dpwh.bac.model.enums;

public enum BidStatus {
    POSTED("Posted"),
    PRE_BID_SCHEDULED("Pre-Bid Scheduled"),
    OPEN_FOR_SUBMISSION("Open for Submission"),
    BID_OPENING_DONE("Bid Opening Done"),
    UNDER_EVALUATION("Under Evaluation"),
    AWARDED("Awarded"),
    FAILED("Failed Bidding");

    private final String label;

    BidStatus(String label) { this.label = label; }

    @Override
    public String toString() { return label; }
}
