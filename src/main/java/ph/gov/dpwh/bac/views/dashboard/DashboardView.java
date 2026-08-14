package ph.gov.dpwh.bac.views.dashboard;

import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.RolesAllowed;
import ph.gov.dpwh.bac.model.enums.PRStatus;
import ph.gov.dpwh.bac.service.BidService;
import ph.gov.dpwh.bac.service.PurchaseRequestService;
import ph.gov.dpwh.bac.service.SignOffService;
import ph.gov.dpwh.bac.views.MainLayout;

@PageTitle("Dashboard")
@Route(value = "", layout = MainLayout.class)
@RouteAlias(value = "dashboard", layout = MainLayout.class)
@RolesAllowed({"BAC_CHAIR", "BAC_MEMBER", "BAC_SECRETARIAT", "HOPE", "OBSERVER"})
public class DashboardView extends VerticalLayout {

    public DashboardView(PurchaseRequestService prService,
                         BidService bidService,
                         SignOffService signOffService) {
        addClassNames(LumoUtility.Padding.LARGE);
        setSpacing(false);

        // Title
        H2 title = new H2("Procurement Overview");
        Span subtitle = new Span("FY 2025 · DPWH — NCR Regional Office");
        subtitle.addClassNames(LumoUtility.TextColor.SECONDARY, LumoUtility.FontSize.SMALL);
        add(title, subtitle);
        add(new Hr());

        // KPI row
        long totalPr    = prService.findAll().size();
        long activeBids = bidService.countActive();
        long pendingSig = signOffService.countPending();
        long forBac     = prService.countByStatus(PRStatus.FOR_BAC);

        HorizontalLayout kpiRow = new HorizontalLayout(
            kpiCard("Total Purchase Requests", String.valueOf(totalPr),    "Active this period"),
            kpiCard("Active Bids (ITBs)",      String.valueOf(activeBids), "Open for submission"),
            kpiCard("For BAC Processing",      String.valueOf(forBac),     "Awaiting BAC action"),
            kpiCard("Pending Sign-offs",       String.valueOf(pendingSig), "Requires signature")
        );
        kpiRow.setWidthFull();
        kpiRow.setSpacing(true);
        add(kpiRow);

        // Compliance checklist section
        H3 compTitle = new H3("NGPA / IRR Compliance Status");
        compTitle.addClassNames(LumoUtility.Margin.Top.LARGE);
        add(compTitle);

        Div compGrid = new Div();
        compGrid.addClassNames(LumoUtility.Display.GRID,
                LumoUtility.Grid.Column.COLUMNS_4,
                LumoUtility.Gap.MEDIUM);

        String[][] checks = {
            {"Annual Procurement Plan (APP)", "true"},
            {"PhilGEPS Posting — All ITBs",  "true"},
            {"BAC Composition & Quorum",      "true"},
            {"Procurement Monitoring Report", "false"},
            {"3-Quotation Rule (Shopping)",   "true"},
            {"Post-Qualification Conducted",  "true"},
            {"GPPB Submission — Q4 2024",     "false"},
            {"Observers Invited (CSO/COA)",   "true"},
        };

        for (String[] check : checks) {
            boolean ok = Boolean.parseBoolean(check[1]);
            Span icon  = new Span(ok ? "✓" : "○");
            icon.getStyle().set("color", ok ? "var(--lumo-success-color)" : "var(--lumo-warning-color)");
            Span label = new Span(check[0]);
            label.addClassNames(LumoUtility.FontSize.SMALL);
            Div item = new Div(icon, new Span(" "), label);
            compGrid.add(item);
        }
        add(compGrid);
    }

    private Div kpiCard(String label, String value, String sub) {
        Div card = new Div();
        card.addClassNames(
            LumoUtility.Background.BASE,
            LumoUtility.BorderColor.CONTRAST_10,
            LumoUtility.Border.ALL,
            LumoUtility.BorderRadius.MEDIUM,
            LumoUtility.Padding.MEDIUM
        );
        card.getStyle().set("flex", "1");

        Span l = new Span(label);
        l.addClassNames(LumoUtility.FontSize.XSMALL, LumoUtility.TextColor.SECONDARY);

        H3 v = new H3(value);
        v.addClassNames(LumoUtility.Margin.NONE, LumoUtility.TextColor.PRIMARY);

        Span s = new Span(sub);
        s.addClassNames(LumoUtility.FontSize.XSMALL, LumoUtility.TextColor.SECONDARY);

        card.add(l, v, s);
        return card;
    }
}
