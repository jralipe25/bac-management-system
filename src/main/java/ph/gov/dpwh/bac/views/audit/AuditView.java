package ph.gov.dpwh.bac.views.audit;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.provider.DataProvider;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import ph.gov.dpwh.bac.model.AuditLog;
import ph.gov.dpwh.bac.repository.AuditLogRepository;
import ph.gov.dpwh.bac.views.MainLayout;

import java.util.List;

@PageTitle("Reports & Audit Trail")
@Route(value = "audit", layout = MainLayout.class)
@RolesAllowed({"BAC_CHAIR", "HOPE", "OBSERVER"})
public class AuditView extends VerticalLayout {

    private final AuditLogRepository repo;
    private final Grid<AuditLog> grid = new Grid<>(AuditLog.class, false);
    private final ComboBox<String> moduleFilter = new ComboBox<>("Filter by Module");

    public AuditView(AuditLogRepository repo) {
        this.repo = repo;
        addClassNames(LumoUtility.Padding.LARGE);
        setSizeFull();

        add(new H2("Reports & Audit Trail"));
        add(new Span("Complete procurement audit log — NGPA Section 63 transparency requirements"));

        add(buildSummaryRow());
        add(buildFilterRow());
        configureGrid();
        add(grid);
        refreshGrid(null);
    }

    private HorizontalLayout buildSummaryRow() {
        HorizontalLayout row = new HorizontalLayout(
            summaryCard("PMR Submissions",          "2",   "Semi-annual",           true),
            summaryCard("PhilGEPS Postings",        "3/3", "All ITBs posted",       true),
            summaryCard("GPPB Reports Pending",     "1",   "Q4 2024 overdue",       false),
            summaryCard("COA Audit Findings FY2025","0",   "Clean record",          true)
        );
        row.setWidthFull();
        row.setSpacing(true);
        row.addClassNames(LumoUtility.Margin.Bottom.MEDIUM);
        return row;
    }

    private HorizontalLayout buildFilterRow() {
        moduleFilter.setItems("", "Purchase Requests", "Bidding", "Evaluation", "Sign-offs", "Automated");
        moduleFilter.setPlaceholder("All modules");
        moduleFilter.setClearButtonVisible(true);
        moduleFilter.addValueChangeListener(e -> refreshGrid(e.getValue()));

        Button exportCsv = new Button("Export CSV");
        Button exportPdf = new Button("Export PDF (PMR)");

        HorizontalLayout row = new HorizontalLayout(moduleFilter, exportCsv, exportPdf);
        row.setDefaultVerticalComponentAlignment(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.END);
        row.setWidthFull();
        return row;
    }

    private void configureGrid() {
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_NO_BORDER);
        grid.setSizeFull();

        grid.addColumn(l -> l.getTimestamp().toString().replace("T", " ").substring(0, 19))
                .setHeader("Timestamp").setWidth("170px").setFlexGrow(0);
        grid.addColumn(AuditLog::getActor).setHeader("Actor").setWidth("170px").setFlexGrow(0);
        grid.addColumn(AuditLog::getRole).setHeader("Role").setWidth("150px").setFlexGrow(0);
        grid.addColumn(AuditLog::getAction).setHeader("Action").setFlexGrow(3);
        grid.addColumn(AuditLog::getModule).setHeader("Module").setWidth("140px").setFlexGrow(0);
        grid.addColumn(AuditLog::getDocumentReference).setHeader("Reference").setWidth("130px").setFlexGrow(0);
    }

    private void refreshGrid(String module) {
        PageRequest page = PageRequest.of(0, 200, Sort.by(Sort.Direction.DESC, "timestamp"));
        List<AuditLog> logs = (module == null || module.isBlank())
            ? repo.findAllByOrderByTimestampDesc(page).getContent()
            : repo.findByModuleOrderByTimestampDesc(module, page).getContent();
        grid.setItems(logs);
    }

    private Div summaryCard(String label, String value, String sub, boolean ok) {
        Div card = new Div();
        card.addClassNames(
            LumoUtility.Background.BASE,
            LumoUtility.BorderColor.CONTRAST_10,
            LumoUtility.Border.ALL,
            LumoUtility.BorderRadius.MEDIUM,
            LumoUtility.Padding.MEDIUM
        );
        card.getStyle().set("flex", "1");
        Span l = new Span(label); l.addClassNames(LumoUtility.FontSize.XSMALL, LumoUtility.TextColor.SECONDARY);
        H3 v = new H3(value); v.addClassNames(LumoUtility.Margin.NONE);
        if (!ok) v.getStyle().set("color", "var(--lumo-warning-color)");
        Span s = new Span(sub); s.addClassNames(LumoUtility.FontSize.XSMALL,
            ok ? LumoUtility.TextColor.SECONDARY : LumoUtility.TextColor.ERROR);
        card.add(l, v, s);
        return card;
    }
}
