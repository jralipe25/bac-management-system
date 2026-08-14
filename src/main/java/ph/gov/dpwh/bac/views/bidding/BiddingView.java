package ph.gov.dpwh.bac.views.bidding;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.RolesAllowed;
import ph.gov.dpwh.bac.model.Bid;
import ph.gov.dpwh.bac.model.BidderEntry;
import ph.gov.dpwh.bac.service.BidService;
import ph.gov.dpwh.bac.views.MainLayout;

import java.util.List;
import java.util.Optional;

@PageTitle("Bidding")
@Route(value = "bidding", layout = MainLayout.class)
@RolesAllowed({"BAC_CHAIR", "BAC_MEMBER", "BAC_SECRETARIAT", "HOPE", "OBSERVER"})
public class BiddingView extends SplitLayout {

    private final BidService service;
    private final Grid<Bid> bidGrid = new Grid<>(Bid.class, false);
    private final Grid<BidderEntry> bidderGrid = new Grid<>(BidderEntry.class, false);

    private final Div detailPanel = new Div();

    public BiddingView(BidService service) {
        this.service = service;
        setOrientation(SplitLayout.Orientation.HORIZONTAL);
        add(buildListPanel(), buildDetailPanel());
        refreshGrid();
    }

    private VerticalLayout buildListPanel() {
        bidGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_NO_BORDER);
        bidGrid.setSizeFull();

        bidGrid.addColumn(Bid::getItbReference).setHeader("ITB Ref").setWidth("140px").setFlexGrow(0);
        bidGrid.addColumn(Bid::getProjectTitle).setHeader("Project").setFlexGrow(2);
        bidGrid.addColumn(b -> String.format("₱%,.2f", b.getApprovedBudgetForContract())).setHeader("ABC").setWidth("130px").setFlexGrow(0);
        bidGrid.addColumn(b -> b.getStatus().toString()).setHeader("Status").setWidth("160px").setFlexGrow(0);

        bidGrid.asSingleSelect().addValueChangeListener(e -> {
            if (e.getValue() != null) renderDetail(e.getValue());
        });

        VerticalLayout layout = new VerticalLayout(new H3("Invitations to Bid"), bidGrid);
        layout.addClassNames(LumoUtility.Padding.MEDIUM);
        layout.setSizeFull();
        return layout;
    }

    private Div buildDetailPanel() {
        detailPanel.addClassNames(LumoUtility.Padding.MEDIUM);
        detailPanel.setWidth("50%");
        detailPanel.add(new Span("Select an ITB from the list to view details."));
        return detailPanel;
    }

    private void renderDetail(Bid bid) {
        detailPanel.removeAll();

        // Header
        Span ref = new Span(bid.getItbReference() + " · PhilGEPS: " + Optional.ofNullable(bid.getPhilgepsReference()).orElse("—"));
        ref.addClassNames(LumoUtility.FontSize.XSMALL, LumoUtility.TextColor.SECONDARY);
        H3 title = new H3(bid.getProjectTitle());
        Span status = new Span(bid.getStatus().toString());
        status.addClassNames(LumoUtility.Background.SUCCESS_10, LumoUtility.Padding.Horizontal.SMALL, LumoUtility.BorderRadius.SMALL, LumoUtility.FontSize.XSMALL);
        detailPanel.add(ref, title, status);

        // Metadata
        Div meta = new Div();
        meta.addClassNames(LumoUtility.Display.GRID, LumoUtility.Gap.SMALL);
        meta.getStyle().set("grid-template-columns", "1fr 1fr");
        addMetaRow(meta, "ABC",                    String.format("₱%,.2f", bid.getApprovedBudgetForContract()));
        addMetaRow(meta, "Pre-Bid Conference",     String.valueOf(bid.getPreBidConferenceDate()));
        addMetaRow(meta, "Submission Deadline",    String.valueOf(bid.getSubmissionDeadline()));
        addMetaRow(meta, "Registered Bidders",     String.valueOf(bid.getBidderEntries().size()));
        detailPanel.add(meta);

        // Bid opening log
        if (!bid.getBidderEntries().isEmpty()) {
            detailPanel.add(new H4("Bid Opening Log"));
            bidderGrid.setItems(bid.getBidderEntries());
            bidderGrid.getColumns().forEach(bidderGrid::removeColumn);
            bidderGrid.addColumn(BidderEntry::getCompanyName).setHeader("Bidder").setFlexGrow(2);
            bidderGrid.addColumn(b -> String.format("₱%,.2f", b.getFinancialBid())).setHeader("Financial Bid").setWidth("140px");
            bidderGrid.addColumn(b -> b.isTechnicallyCompliant() ? "PASS" : "FAIL").setHeader("Technical").setWidth("90px");
            bidderGrid.addColumn(b -> b.getRank() != null ? "#" + b.getRank() : "—").setHeader("Rank").setWidth("70px");
            bidderGrid.setAllRowsVisible(true);
            bidderGrid.addThemeVariants(GridVariant.LUMO_NO_BORDER, GridVariant.LUMO_ROW_STRIPES);
            detailPanel.add(bidderGrid);
        }

        // Compliance checklist
        detailPanel.add(new H4("Compliance Checklist"));
        String[][] checks = {
            {"ITB Posted to PhilGEPS",          String.valueOf(bid.isItbPostedPhilgeps())},
            {"Bidding Documents Prepared",       String.valueOf(bid.isBiddingDocsPrepared())},
            {"Pre-Bid Conference Conducted",     String.valueOf(bid.isPreBidConducted())},
            {"Pre-Bid Minutes Recorded",         String.valueOf(bid.isPreBidMinutesRecorded())},
            {"Bid Security Forms Provided",      String.valueOf(bid.isBidSecurityFormsProvided())},
            {"COA / CSO Observers Notified",     String.valueOf(bid.isObserversNotified())},
            {"Bid Opening Log Prepared",         String.valueOf(bid.isBidOpeningLogPrepared())},
        };

        for (String[] c : checks) {
            Checkbox cb = new Checkbox(c[0], Boolean.parseBoolean(c[1]));
            cb.setReadOnly(true);
            detailPanel.add(cb);
        }

        // Action buttons
        Button openBidding = new Button("Open for Submission", e -> {
            service.openBidding(bid);
            Notification.show("Bidding opened.", 2500, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            refreshGrid();
        });
        openBidding.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button recordOpening = new Button("Record Bid Opening", e -> {
            service.recordBidOpening(bid);
            Notification.show("Bid opening recorded. LCRB determined.", 3000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            refreshGrid();
        });
        recordOpening.addThemeVariants(ButtonVariant.LUMO_CONTRAST);

        detailPanel.add(new HorizontalLayout(openBidding, recordOpening));
    }

    private void addMetaRow(Div container, String label, String value) {
        Div row = new Div();
        Span l = new Span(label); l.addClassNames(LumoUtility.FontSize.XSMALL, LumoUtility.TextColor.SECONDARY);
        Span v = new Span(value); v.addClassNames(LumoUtility.FontWeight.SEMIBOLD, LumoUtility.FontSize.SMALL);
        row.add(l, new Br(), v);
        row.addClassNames(LumoUtility.Margin.Bottom.SMALL);
        container.add(row);
    }

    private void refreshGrid() {
        bidGrid.setItems(service.findAll());
    }
}
