package ph.gov.dpwh.bac.views.award;

import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.RolesAllowed;
import ph.gov.dpwh.bac.model.ContractAward;
import ph.gov.dpwh.bac.views.MainLayout;

import java.math.BigDecimal;
import java.time.LocalDate;

@PageTitle("Contract Award")
@Route(value = "contract-award", layout = MainLayout.class)
@RolesAllowed({"BAC_CHAIR", "BAC_MEMBER", "BAC_SECRETARIAT", "HOPE"})
public class ContractAwardView extends VerticalLayout {

    public ContractAwardView() {
        addClassNames(LumoUtility.Padding.LARGE);

        add(new H2("Contract Award"));
        add(new Span("Award, contracting, and notice to proceed — NGPA IRR Rule X"));

        // Progress stepper
        add(new H3("Award Progress"));
        add(buildProgressStepper());

        // NOA details
        add(new H3("Notice of Award — NOA-2025-001"));
        add(buildNoaForm());

        // Document tracker
        add(new H3("Performance Bond & Contract Documents"));
        add(buildDocumentTracker());
    }

    private HorizontalLayout buildProgressStepper() {
        String[] steps = {
            "BAC Resolution", "Notice of Award", "Performance Bond",
            "Contract Signing", "Notice to Proceed", "Implementation"
        };
        String[] dates = {
            "2025-02-07", "2025-02-15", "2025-02-18",
            "2025-02-25", "2025-03-01", "2025-03-01 →"
        };
        boolean[] done = { true, true, true, true, true, false };

        HorizontalLayout row = new HorizontalLayout();
        row.setSpacing(false);
        row.setDefaultVerticalComponentAlignment(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.START);

        for (int i = 0; i < steps.length; i++) {
            Div circle = new Div(new Span(done[i] ? "✓" : String.valueOf(i + 1)));
            circle.getStyle()
                .set("width", "28px").set("height", "28px")
                .set("border-radius", "50%")
                .set("background", done[i] ? "var(--lumo-primary-color)" : "var(--lumo-contrast-10pct)")
                .set("color", done[i] ? "white" : "var(--lumo-secondary-text-color)")
                .set("display", "flex").set("align-items", "center").set("justify-content", "center")
                .set("font-size", "var(--lumo-font-size-xs)").set("flex-shrink", "0");

            Span label = new Span(steps[i]);
            label.addClassNames(LumoUtility.FontSize.XSMALL, LumoUtility.FontWeight.SEMIBOLD);

            Span date = new Span(dates[i]);
            date.addClassNames(LumoUtility.FontSize.XSMALL, LumoUtility.TextColor.SECONDARY);

            VerticalLayout step = new VerticalLayout(circle, label, date);
            step.setSpacing(false);
            step.setPadding(false);
            step.setAlignItems(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.CENTER);
            step.setWidth("120px");
            row.add(step);

            if (i < steps.length - 1) {
                Div connector = new Div();
                connector.getStyle()
                    .set("height", "2px")
                    .set("width", "40px")
                    .set("background", done[i] ? "var(--lumo-primary-color)" : "var(--lumo-contrast-10pct)")
                    .set("margin-top", "13px")
                    .set("flex-shrink", "0");
                row.add(connector);
            }
        }

        return row;
    }

    private Div buildNoaForm() {
        Div form = new Div();
        form.addClassNames(
            LumoUtility.Background.BASE,
            LumoUtility.BorderColor.CONTRAST_10,
            LumoUtility.Border.ALL,
            LumoUtility.BorderRadius.MEDIUM,
            LumoUtility.Padding.MEDIUM
        );

        TextField awardee = new TextField("Awardee");
        awardee.setValue("TechStar Solutions, Inc.");
        awardee.setReadOnly(true);

        BigDecimalField amount = new BigDecimalField("Contract Amount");
        amount.setValue(new BigDecimal("2698000.00"));
        amount.setReadOnly(true);

        DatePicker noaDate = new DatePicker("NOA Date");
        noaDate.setValue(LocalDate.of(2025, 2, 15));
        noaDate.setReadOnly(true);

        DatePicker ntpDate = new DatePicker("NTP Date");
        ntpDate.setValue(LocalDate.of(2025, 3, 1));
        ntpDate.setReadOnly(true);

        HorizontalLayout row1 = new HorizontalLayout(awardee, amount);
        HorizontalLayout row2 = new HorizontalLayout(noaDate, ntpDate);
        row1.setWidthFull(); row2.setWidthFull();
        row1.setSpacing(true); row2.setSpacing(true);

        form.add(row1, row2);
        return form;
    }

    private Div buildDocumentTracker() {
        Div tracker = new Div();
        tracker.addClassNames(
            LumoUtility.Background.BASE,
            LumoUtility.BorderColor.CONTRAST_10,
            LumoUtility.Border.ALL,
            LumoUtility.BorderRadius.MEDIUM,
            LumoUtility.Padding.MEDIUM
        );

        String[][] docs = {
            {"Performance Security Bond",  "true",  "2025-02-18"},
            {"Signed Contract",            "true",  "2025-02-25"},
            {"Notice to Proceed",          "true",  "2025-03-01"},
            {"Insurance Certificate",      "true",  "2025-02-20"},
        };

        for (String[] d : docs) {
            Checkbox cb = new Checkbox(d[0] + "  (" + d[2] + ")", Boolean.parseBoolean(d[1]));
            cb.setReadOnly(true);
            tracker.add(cb);
        }

        return tracker;
    }
}
