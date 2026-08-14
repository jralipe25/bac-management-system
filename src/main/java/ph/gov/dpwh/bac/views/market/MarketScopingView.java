package ph.gov.dpwh.bac.views.market;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.RolesAllowed;
import ph.gov.dpwh.bac.views.MainLayout;

import java.util.List;

@PageTitle("Market Scoping")
@Route(value = "market-scoping", layout = MainLayout.class)
@RolesAllowed({"BAC_CHAIR", "BAC_MEMBER", "BAC_SECRETARIAT", "HOPE"})
public class MarketScopingView extends VerticalLayout {

    public MarketScopingView() {
        addClassNames(LumoUtility.Padding.LARGE);

        add(new H2("Market Scoping"));
        add(new Span("Initial market survey and supplier identification — NGPA IRR Rule IV"));

        TabSheet tabs = new TabSheet();
        tabs.setWidthFull();
        tabs.add(new Tab("Price Canvass"), buildPriceCanvassTab());
        tabs.add(new Tab("Supplier Registry"), buildSupplierRegistryTab());
        tabs.add(new Tab("APP Alignment"), buildAppAlignmentTab());

        add(tabs);
        setSizeFull();
    }

    private VerticalLayout buildPriceCanvassTab() {
        VerticalLayout layout = new VerticalLayout();
        layout.addClassNames(LumoUtility.Padding.NONE);

        H3 heading = new H3("Price Canvass — IT Equipment (PR-2025-001)");
        Span rule = new Span("3-Quotation Rule — NGPA Section 53.2");
        rule.addClassNames(LumoUtility.TextColor.SECONDARY, LumoUtility.FontSize.SMALL);
        layout.add(heading, rule);

        record CanvassRow(String item, String unit, int qty, double q1, double q2, double q3) {
            double lowest() { return Math.min(q1, Math.min(q2, q3)); }
        }

        List<CanvassRow> rows = List.of(
            new CanvassRow("Laptop, 16GB RAM, 512GB SSD",     "unit",   20, 68000, 71500, 69800),
            new CanvassRow("External Hard Drive, 2TB",         "piece",  20,  3200,  3450,  3100),
            new CanvassRow("Wireless Mouse & Keyboard Set",    "set",    20,  2100,  1950,  2250)
        );

        Grid<CanvassRow> grid = new Grid<>();
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_NO_BORDER);
        grid.setItems(rows);
        grid.setAllRowsVisible(true);

        grid.addColumn(CanvassRow::item).setHeader("Item Description").setFlexGrow(3);
        grid.addColumn(CanvassRow::unit).setHeader("Unit").setWidth("80px").setFlexGrow(0);
        grid.addColumn(CanvassRow::qty).setHeader("Qty").setWidth("70px").setFlexGrow(0);
        grid.addColumn(r -> String.format("₱%,.2f", r.q1())).setHeader("Quotation 1").setWidth("130px").setFlexGrow(0);
        grid.addColumn(r -> String.format("₱%,.2f", r.q2())).setHeader("Quotation 2").setWidth("130px").setFlexGrow(0);
        grid.addColumn(r -> String.format("₱%,.2f", r.q3())).setHeader("Quotation 3").setWidth("130px").setFlexGrow(0);
        grid.addColumn(r -> String.format("₱%,.2f", r.lowest())).setHeader("Lowest").setWidth("130px").setFlexGrow(0);

        layout.add(grid);
        return layout;
    }

    private VerticalLayout buildSupplierRegistryTab() {
        VerticalLayout layout = new VerticalLayout();
        layout.addClassNames(LumoUtility.Padding.NONE);

        record Supplier(String name, String items, String contact, boolean accredited, String philgeps) {}

        List<Supplier> suppliers = List.of(
            new Supplier("TechStar Solutions, Inc.",  "IT Equipment, Peripherals",       "Ms. Reyes · 0917-123-4567",   true,  "PS-2024-089"),
            new Supplier("Digital Hub Corp.",          "Laptops, Servers, Networking",    "Mr. Tan · 0918-234-5678",     true,  "PS-2024-102"),
            new Supplier("BuildRight Construction",    "Civil Works, Roofing",            "Engr. Mira · 0919-345-6789",  true,  "PS-2024-077"),
            new Supplier("FastDrain Co.",              "Drainage, Irrigation Works",      "Mr. Delos Reyes · 0920-456",  false, "")
        );

        Grid<Supplier> grid = new Grid<>();
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_NO_BORDER);
        grid.setItems(suppliers);
        grid.setAllRowsVisible(true);

        grid.addColumn(Supplier::name).setHeader("Supplier Name").setFlexGrow(2);
        grid.addColumn(Supplier::items).setHeader("Items/Services").setFlexGrow(2);
        grid.addColumn(Supplier::contact).setHeader("Contact").setFlexGrow(1);
        grid.addColumn(s -> s.accredited() ? "Accredited" : "Pending").setHeader("Status").setWidth("110px").setFlexGrow(0);
        grid.addColumn(Supplier::philgeps).setHeader("PhilGEPS Ref").setWidth("120px").setFlexGrow(0);

        layout.add(new H3("Registered Suppliers"), grid);
        return layout;
    }

    private VerticalLayout buildAppAlignmentTab() {
        VerticalLayout layout = new VerticalLayout();
        layout.addClassNames(LumoUtility.Padding.NONE);
        layout.add(new H3("Annual Procurement Plan — Budget Alignment"));

        HorizontalLayout stats = new HorizontalLayout(
            statCard("Total APP Budget",     "₱42,800,000", "Approved FY 2025"),
            statCard("Obligated to Date",    "₱17,283,000", "40.4% of APP"),
            statCard("Remaining Balance",    "₱25,517,000", "Available for procurement")
        );
        stats.setWidthFull();
        stats.setSpacing(true);

        layout.add(stats);
        return layout;
    }

    private Div statCard(String label, String value, String sub) {
        Div card = new Div();
        card.addClassNames(
            LumoUtility.Background.BASE,
            LumoUtility.BorderColor.CONTRAST_10,
            LumoUtility.Border.ALL,
            LumoUtility.BorderRadius.MEDIUM,
            LumoUtility.Padding.MEDIUM
        );
        card.getStyle().set("flex", "1").set("text-align", "center");
        Span l = new Span(label); l.addClassNames(LumoUtility.FontSize.XSMALL, LumoUtility.TextColor.SECONDARY);
        H3 v = new H3(value); v.addClassNames(LumoUtility.Margin.NONE, LumoUtility.TextColor.PRIMARY);
        Span s = new Span(sub); s.addClassNames(LumoUtility.FontSize.XSMALL, LumoUtility.TextColor.SECONDARY);
        card.add(l, v, s);
        return card;
    }
}
