package ph.gov.dpwh.bac.views.evaluation;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.RolesAllowed;
import ph.gov.dpwh.bac.model.Bid;
import ph.gov.dpwh.bac.model.BidderEntry;
import ph.gov.dpwh.bac.service.BidService;
import ph.gov.dpwh.bac.views.MainLayout;

import java.util.Comparator;
import java.util.List;

@PageTitle("Evaluation & Scoring")
@Route(value = "evaluation", layout = MainLayout.class)
@RolesAllowed({"BAC_CHAIR", "BAC_MEMBER", "BAC_SECRETARIAT", "HOPE", "OBSERVER"})
public class EvaluationView extends VerticalLayout {

    private final BidService bidService;

    public EvaluationView(BidService bidService) {
        this.bidService = bidService;
        addClassNames(LumoUtility.Padding.LARGE);
        setSizeFull();

        add(new H2("Evaluation & Scoring"));
        add(new Span("Technical and financial bid evaluation — NGPA IRR Rule IX"));

        List<Bid> bids = bidService.findAll().stream()
                .filter(b -> !b.getBidderEntries().isEmpty())
                .toList();

        if (bids.isEmpty()) {
            add(new Paragraph("No bids with bidder entries are available for evaluation."));
            return;
        }

        TabSheet tabs = new TabSheet();
        tabs.setWidthFull();

        for (Bid bid : bids) {
            VerticalLayout content = buildEvaluationContent(bid);
            tabs.add(new Tab(bid.getItbReference()), content);
        }

        add(tabs);
    }

    private VerticalLayout buildEvaluationContent(Bid bid) {
        VerticalLayout layout = new VerticalLayout();
        layout.addClassNames(LumoUtility.Padding.NONE);

        // Project info
        H3 title = new H3(bid.getProjectTitle());
        Span meta = new Span("ABC: ₱" + String.format("%,.2f", bid.getApprovedBudgetForContract())
            + " · " + bid.getItbReference());
        meta.addClassNames(LumoUtility.TextColor.SECONDARY, LumoUtility.FontSize.SMALL);
        layout.add(title, meta);

        // Criteria header
        layout.add(new H4("Technical Evaluation Matrix"));
        String[] criteria = {
            "Legal Documents Complete",
            "Technical Specifications Met",
            "Financial Capacity Demonstrated",
            "Track Record / SLCC Compliance",
            "Bid Security Valid"
        };

        record EvalRow(String criterion, int weight) {}
        List<EvalRow> rows = List.of(
            new EvalRow("Legal Documents Complete",       15),
            new EvalRow("Technical Specifications Met",   30),
            new EvalRow("Financial Capacity Demonstrated",25),
            new EvalRow("Track Record / SLCC Compliance", 20),
            new EvalRow("Bid Security Valid",             10)
        );

        Grid<BidderEntry> techGrid = new Grid<>(BidderEntry.class, false);
        techGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_NO_BORDER);
        techGrid.setItems(bid.getBidderEntries());
        techGrid.setAllRowsVisible(true);

        techGrid.addColumn(BidderEntry::getCompanyName).setHeader("Bidder").setFlexGrow(2);
        techGrid.addColumn(b -> b.isTechnicallyCompliant() ? "PASS" : "FAIL")
                .setHeader("Technical Result").setWidth("130px");
        techGrid.addColumn(b -> b.getFinancialBid() != null ? String.format("₱%,.2f", b.getFinancialBid()) : "—")
                .setHeader("Financial Bid").setWidth("140px");
        techGrid.addColumn(b -> b.getRank() != null ? "#" + b.getRank() : "—")
                .setHeader("Rank").setWidth("70px");
        techGrid.addColumn(b -> b.isLcrb() ? "✓ LCRB" : "—")
                .setHeader("LCRB").setWidth("80px");
        layout.add(techGrid);

        // LCRB summary
        bid.getBidderEntries().stream()
                .filter(BidderEntry::isLcrb)
                .findFirst()
                .ifPresent(lcrb -> {
                    Div box = new Div();
                    box.addClassNames(
                        LumoUtility.Background.SUCCESS_10,
                        LumoUtility.BorderRadius.MEDIUM,
                        LumoUtility.Padding.MEDIUM
                    );
                    box.add(new Span("LCRB: " + lcrb.getCompanyName()
                        + " — ₱" + String.format("%,.2f", lcrb.getFinancialBid())
                        + ". Recommended for post-qualification per NGPA Section 34."));
                    layout.add(box);
                });

        // BAC Resolution draft
        layout.add(new H4("BAC Resolution Draft"));
        TextArea resolution = new TextArea();
        resolution.setWidthFull();
        resolution.setMinRows(6);
        resolution.setReadOnly(true);
        resolution.setValue(buildResolutionText(bid));
        layout.add(resolution);

        return layout;
    }

    private String buildResolutionText(Bid bid) {
        String lcrb = bid.getBidderEntries().stream()
                .filter(BidderEntry::isLcrb)
                .findFirst()
                .map(b -> b.getCompanyName() + " (₱" + String.format("%,.2f", b.getFinancialBid()) + ")")
                .orElse("[LCRB not yet determined]");

        return """
            RESOLUTION NO. RES-%d-001

            WHEREAS, the Bids and Awards Committee of the Department of Public Works and Highways — \
            NCR Regional Office conducted the bidding for %s with an ABC of ₱%,.2f;

            WHEREAS, %d bid(s) were received and evaluated in accordance with Republic Act No. 12009 \
            (New Government Procurement Act) and its IRR;

            WHEREAS, %s submitted the Lowest Calculated Responsive Bid;

            NOW THEREFORE, the BAC hereby resolves to recommend to the HOPE the award of the contract \
            to %s.
            """.formatted(
                java.time.LocalDate.now().getYear(),
                bid.getProjectTitle(),
                bid.getApprovedBudgetForContract(),
                bid.getBidderEntries().size(),
                lcrb,
                lcrb
            );
    }
}
