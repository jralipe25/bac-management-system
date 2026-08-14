package ph.gov.dpwh.bac.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ph.gov.dpwh.bac.model.*;
import ph.gov.dpwh.bac.model.enums.BidStatus;
import ph.gov.dpwh.bac.model.enums.PRStatus;
import ph.gov.dpwh.bac.model.enums.ProcurementMode;
import ph.gov.dpwh.bac.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Seeds the H2 in-memory database with realistic procurement data.
 * Remove this class (or guard with a profile) for production deployments.
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final PurchaseRequestRepository prRepo;
    private final BidRepository bidRepo;
    private final AuditLogRepository auditRepo;
    private final SignOffDocumentRepository signOffRepo;

    @Override
    public void run(String... args) {
        seedPurchaseRequests();
        seedBids();
        seedSignOffs();
        seedAuditLog();
    }

    private void seedPurchaseRequests() {
        PurchaseRequest pr1 = new PurchaseRequest();
        pr1.setPrNumber("PR-2025-001");
        pr1.setProjectTitle("Procurement of IT Equipment (Laptops & Peripherals)");
        pr1.setRequestingDivision("Finance Division");
        pr1.setRequestingOfficer("Ms. Clara Mendoza");
        pr1.setApprovedBudgetForContract(new BigDecimal("2850000.00"));
        pr1.setProcurementMode(ProcurementMode.PUBLIC_BIDDING);
        pr1.setStatus(PRStatus.FOR_BAC);
        pr1.setFundSource("GAA 2025");
        pr1.setAppReference("APP-2025-001");
        pr1.setPhilgepsReference("PG-2025-10234");
        pr1.setDateFiled(LocalDate.of(2025, 1, 8));
        pr1.setHasIndorsementLetter(true);
        pr1.setHasAppInclusion(true);
        pr1.setHasSaro(true);
        pr1.setHasTechnicalSpecs(true);
        prRepo.save(pr1);

        PurchaseRequest pr2 = new PurchaseRequest();
        pr2.setPrNumber("PR-2025-002");
        pr2.setProjectTitle("Office Supplies — Q1 2025");
        pr2.setRequestingDivision("Administrative Division");
        pr2.setRequestingOfficer("Mr. Jose Reyes");
        pr2.setApprovedBudgetForContract(new BigDecimal("185000.00"));
        pr2.setProcurementMode(ProcurementMode.SHOPPING);
        pr2.setStatus(PRStatus.APPROVED);
        pr2.setFundSource("GAA 2025");
        pr2.setAppReference("APP-2025-002");
        pr2.setDateFiled(LocalDate.of(2025, 1, 10));
        pr2.setDateApproved(LocalDate.of(2025, 1, 13));
        pr2.setApprovingAuthority("Dir. Ramon Aquino");
        prRepo.save(pr2);

        PurchaseRequest pr3 = new PurchaseRequest();
        pr3.setPrNumber("PR-2025-003");
        pr3.setProjectTitle("Rehabilitation of District Office Roofing");
        pr3.setRequestingDivision("Maintenance Section");
        pr3.setRequestingOfficer("Engr. Andres Cruz");
        pr3.setApprovedBudgetForContract(new BigDecimal("4750000.00"));
        pr3.setProcurementMode(ProcurementMode.PUBLIC_BIDDING);
        pr3.setStatus(PRStatus.FOR_BAC);
        pr3.setFundSource("DPWH Infrastructure Fund");
        pr3.setAppReference("APP-2025-003");
        pr3.setPhilgepsReference("PG-2025-10311");
        pr3.setDateFiled(LocalDate.of(2025, 1, 12));
        prRepo.save(pr3);

        PurchaseRequest pr4 = new PurchaseRequest();
        pr4.setPrNumber("PR-2025-004");
        pr4.setProjectTitle("Consulting Services — Road Safety Audit");
        pr4.setRequestingDivision("Planning Division");
        pr4.setRequestingOfficer("Ms. Luisa Bautista");
        pr4.setApprovedBudgetForContract(new BigDecimal("980000.00"));
        pr4.setProcurementMode(ProcurementMode.NEGOTIATED_PROCUREMENT);
        pr4.setStatus(PRStatus.DRAFT);
        pr4.setDateFiled(LocalDate.of(2025, 1, 15));
        prRepo.save(pr4);
    }

    private void seedBids() {
        Bid bid1 = new Bid();
        bid1.setItbReference("ITB-2025-001");
        bid1.setProjectTitle("IT Equipment (Laptops & Peripherals)");
        bid1.setPhilgepsReference("PG-2025-10234");
        bid1.setApprovedBudgetForContract(new BigDecimal("2850000.00"));
        bid1.setStatus(BidStatus.BID_OPENING_DONE);
        bid1.setPreBidConferenceDate(LocalDate.of(2025, 1, 22));
        bid1.setSubmissionDeadline(LocalDate.of(2025, 2, 5));
        bid1.setBidOpeningDate(LocalDate.of(2025, 2, 5));
        bid1.setItbPostedPhilgeps(true);
        bid1.setBiddingDocsPrepared(true);
        bid1.setPreBidConducted(true);
        bid1.setPreBidMinutesRecorded(true);
        bid1.setBidSecurityFormsProvided(true);
        bid1.setObserversNotified(true);
        bid1.setBidOpeningLogPrepared(true);

        BidderEntry e1 = new BidderEntry();
        e1.setBid(bid1); e1.setCompanyName("TechStar Solutions, Inc.");
        e1.setFinancialBid(new BigDecimal("2698000")); e1.setTechnicallyCompliant(true);
        e1.setRank(1); e1.setLcrb(true); e1.setEligibilityStatus("Passed");

        BidderEntry e2 = new BidderEntry();
        e2.setBid(bid1); e2.setCompanyName("Digital Hub Corp.");
        e2.setFinancialBid(new BigDecimal("2745000")); e2.setTechnicallyCompliant(true);
        e2.setRank(2); e2.setLcrb(false); e2.setEligibilityStatus("Passed");

        BidderEntry e3 = new BidderEntry();
        e3.setBid(bid1); e3.setCompanyName("ProCompute Trading");
        e3.setFinancialBid(new BigDecimal("2610000")); e3.setTechnicallyCompliant(false);
        e3.setEligibilityStatus("Passed");

        BidderEntry e4 = new BidderEntry();
        e4.setBid(bid1); e4.setCompanyName("Apex IT Supplies");
        e4.setFinancialBid(new BigDecimal("2810000")); e4.setTechnicallyCompliant(true);
        e4.setRank(3); e4.setLcrb(false); e4.setEligibilityStatus("Passed");

        bid1.getBidderEntries().addAll(java.util.List.of(e1, e2, e3, e4));
        bidRepo.save(bid1);

        Bid bid2 = new Bid();
        bid2.setItbReference("ITB-2025-002");
        bid2.setProjectTitle("Rehabilitation of District Office Roofing");
        bid2.setPhilgepsReference("PG-2025-10311");
        bid2.setApprovedBudgetForContract(new BigDecimal("4750000.00"));
        bid2.setStatus(BidStatus.OPEN_FOR_SUBMISSION);
        bid2.setPreBidConferenceDate(LocalDate.of(2025, 1, 28));
        bid2.setSubmissionDeadline(LocalDate.of(2025, 2, 12));
        bid2.setItbPostedPhilgeps(true);
        bid2.setBiddingDocsPrepared(true);
        bid2.setPreBidConducted(true);
        bidRepo.save(bid2);

        Bid bid3 = new Bid();
        bid3.setItbReference("ITB-2025-003");
        bid3.setProjectTitle("Construction of Drainage Canal, Brgy. Mabini");
        bid3.setPhilgepsReference("PG-2025-10415");
        bid3.setApprovedBudgetForContract(new BigDecimal("12400000.00"));
        bid3.setStatus(BidStatus.POSTED);
        bid3.setPreBidConferenceDate(LocalDate.of(2025, 2, 3));
        bid3.setSubmissionDeadline(LocalDate.of(2025, 2, 20));
        bid3.setItbPostedPhilgeps(true);
        bidRepo.save(bid3);
    }

    private void seedSignOffs() {
        String[][] docs = {
            {"DOC-2025-001", "BAC Resolution", "RES-2025-001", "Award of Contract — IT Equipment",         "BAC Chair",       "2025-02-10", "High"},
            {"DOC-2025-002", "Notice of Award", "NOA-2025-002", "Roofing Rehabilitation Award",             "HOPE",            "2025-02-12", "High"},
            {"DOC-2025-003", "Pre-Bid Minutes", "MIN-2025-001", "Pre-bid Conference Minutes — ITB-2025-001","BAC Secretariat", "2025-02-08", "Medium"},
            {"DOC-2025-004", "BAC Resolution",  "RES-2025-002", "Post-Qualification Approval — Drainage",  "BAC Member 2",    "2025-02-18", "Medium"},
        };
        for (String[] d : docs) {
            SignOffDocument doc = new SignOffDocument();
            doc.setDocumentId(d[0]);
            doc.setDocumentType(d[1]);
            doc.setDocumentReference(d[2]);
            doc.setDescription(d[3]);
            doc.setPendingFrom(d[4]);
            doc.setDueDate(LocalDate.parse(d[5]));
            doc.setPriority(d[6]);
            doc.setSigned(false);
            signOffRepo.save(doc);
        }
    }

    private void seedAuditLog() {
        Object[][] entries = {
            {"Engr. Maria Santos", "BAC Chair",      "Approved BAC Resolution RES-2025-001",               "Sign-offs",         "RES-2025-001", "2025-02-07T09:14:32"},
            {"Mr. Jose Reyes",     "BAC Secretariat","Uploaded Bid Opening Log for ITB-2025-001",           "Bidding",           "ITB-2025-001", "2025-02-06T16:02:11"},
            {"Ms. Ana Lim",        "BAC Member",     "Submitted Technical Evaluation — TechStar Solutions", "Evaluation",        "ITB-2025-001", "2025-02-06T14:30:00"},
            {"System",             "Automated",      "Bid submission deadline reached — ITB-2025-001",      "Bidding",           "ITB-2025-001", "2025-02-05T10:00:00"},
            {"Mr. Jose Reyes",     "BAC Secretariat","Posted ITB-2025-003 to PhilGEPS",                    "Bidding",           "ITB-2025-003", "2025-02-03T08:45:20"},
            {"Engr. Maria Santos", "BAC Chair",      "Conducted Pre-Bid Conference — ITB-2025-001",         "Bidding",           "ITB-2025-001", "2025-01-22T13:15:00"},
            {"Mr. Andres Cruz",    "Requesting Officer","Filed Purchase Request PR-2025-006",               "Purchase Requests", "PR-2025-006",  "2025-01-20T09:00:00"},
            {"Ms. Clara Mendoza",  "Budget Officer", "Approved Purchase Request PR-2025-004",               "Purchase Requests", "PR-2025-004",  "2025-01-15T11:20:45"},
        };
        for (Object[] e : entries) {
            AuditLog log = new AuditLog();
            log.setActor((String) e[0]);
            log.setRole((String) e[1]);
            log.setAction((String) e[2]);
            log.setModule((String) e[3]);
            log.setDocumentReference((String) e[4]);
            log.setTimestamp(LocalDateTime.parse((String) e[5]));
            auditRepo.save(log);
        }
    }
}
