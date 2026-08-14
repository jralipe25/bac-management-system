package ph.gov.dpwh.bac.views.pr;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.RolesAllowed;
import ph.gov.dpwh.bac.model.PurchaseRequest;
import ph.gov.dpwh.bac.model.enums.PRStatus;
import ph.gov.dpwh.bac.model.enums.ProcurementMode;
import ph.gov.dpwh.bac.service.PurchaseRequestService;
import ph.gov.dpwh.bac.views.MainLayout;

import java.util.Optional;

@PageTitle("Purchase Requests")
@Route(value = "purchase-requests", layout = MainLayout.class)
@RolesAllowed({"BAC_CHAIR", "BAC_MEMBER", "BAC_SECRETARIAT", "HOPE"})
public class PurchaseRequestView extends SplitLayout {

    private final PurchaseRequestService service;
    private final Grid<PurchaseRequest> grid = new Grid<>(PurchaseRequest.class, false);
    private final BeanValidationBinder<PurchaseRequest> binder = new BeanValidationBinder<>(PurchaseRequest.class);

    private PurchaseRequest currentPr;

    // Form fields
    private final TextField prNumber           = new TextField("PR Number");
    private final TextField projectTitle       = new TextField("Project Title / Description");
    private final TextField requestingDivision = new TextField("Requesting Division");
    private final TextField requestingOfficer  = new TextField("Requesting Officer");
    private final BigDecimalField abc          = new BigDecimalField("Approved Budget for Contract (ABC)");
    private final ComboBox<ProcurementMode> procurementMode = new ComboBox<>("Procurement Mode");
    private final TextField fundSource         = new TextField("Fund Source");
    private final TextField appReference       = new TextField("APP Reference");
    private final TextField philgepsRef        = new TextField("PhilGEPS Reference");
    private final TextArea technicalSpecs      = new TextArea("Technical Specifications");
    private final DatePicker dateFiled         = new DatePicker("Date Filed");

    private final Button save     = new Button("Save");
    private final Button approve  = new Button("Approve");
    private final Button forwardBAC = new Button("Forward to BAC");
    private final Button cancel   = new Button("Cancel");
    private final Button delete   = new Button("Delete");

    public PurchaseRequestView(PurchaseRequestService service) {
        this.service = service;
        addClassNames("purchase-request-view");
        setOrientation(SplitLayout.Orientation.HORIZONTAL);

        add(buildGridLayout(), buildFormLayout());
        configureGrid();
        configureBinder();
        configureButtons();
        refreshGrid();
        clearForm();
    }

    // ── Grid ─────────────────────────────────────────────────────────────────

    private VerticalLayout buildGridLayout() {
        Button newPr = new Button("+ New PR");
        newPr.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        newPr.addClickListener(e -> newPurchaseRequest());

        H3 heading = new H3("Purchase Requests");
        HorizontalLayout header = new HorizontalLayout(heading, newPr);
        header.setDefaultVerticalComponentAlignment(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.CENTER);
        header.expand(heading);
        header.setWidthFull();

        VerticalLayout layout = new VerticalLayout(header, grid);
        layout.addClassNames(LumoUtility.Padding.MEDIUM);
        layout.setSizeFull();
        return layout;
    }

    private void configureGrid() {
        grid.addThemeVariants(GridVariant.LUMO_NO_BORDER, GridVariant.LUMO_ROW_STRIPES);
        grid.setSizeFull();

        grid.addColumn(PurchaseRequest::getPrNumber)
            .setHeader("PR No.").setWidth("130px").setFlexGrow(0);
        grid.addColumn(PurchaseRequest::getProjectTitle)
            .setHeader("Project Title").setFlexGrow(2);
        grid.addColumn(PurchaseRequest::getRequestingDivision)
            .setHeader("Division").setFlexGrow(1);
        grid.addColumn(pr -> "₱" + String.format("%,.2f", pr.getApprovedBudgetForContract()))
            .setHeader("ABC").setWidth("140px").setFlexGrow(0);
        grid.addColumn(pr -> pr.getProcurementMode().getLabel())
            .setHeader("Mode").setFlexGrow(1);
        grid.addColumn(pr -> pr.getStatus().toString())
            .setHeader("Status").setWidth("110px").setFlexGrow(0);
        grid.addColumn(pr -> pr.getDateFiled().toString())
            .setHeader("Filed").setWidth("110px").setFlexGrow(0);

        grid.asSingleSelect().addValueChangeListener(event -> {
            if (event.getValue() != null) {
                populateForm(event.getValue());
            } else {
                clearForm();
            }
        });
    }

    // ── Form ─────────────────────────────────────────────────────────────────

    private VerticalLayout buildFormLayout() {
        prNumber.setReadOnly(true);
        prNumber.setPlaceholder("Auto-generated");

        procurementMode.setItems(ProcurementMode.values());
        procurementMode.setItemLabelGenerator(ProcurementMode::getLabel);

        abc.setPrefixComponent(new Span("₱"));

        technicalSpecs.setMinRows(4);
        technicalSpecs.setWidthFull();

        FormLayout form = new FormLayout(
            prNumber, dateFiled,
            requestingDivision, requestingOfficer,
            projectTitle, abc,
            procurementMode, fundSource,
            appReference, philgepsRef,
            technicalSpecs
        );
        form.setColspan(projectTitle, 2);
        form.setColspan(technicalSpecs, 2);
        form.setResponsiveSteps(
            new FormLayout.ResponsiveStep("0", 1),
            new FormLayout.ResponsiveStep("500px", 2)
        );

        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        approve.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
        forwardBAC.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);

        HorizontalLayout buttons = new HorizontalLayout(save, approve, forwardBAC, cancel, delete);
        buttons.addClassNames(LumoUtility.Padding.Top.MEDIUM);

        VerticalLayout layout = new VerticalLayout(new H3("Details"), form, buttons);
        layout.addClassNames(LumoUtility.Padding.MEDIUM);
        layout.setWidth("40%");
        return layout;
    }

    private void configureBinder() {
        binder.bindInstanceFields(this);
    }

    private void configureButtons() {
        save.addClickListener(e -> savePr());
        cancel.addClickListener(e -> { clearForm(); refreshGrid(); });
        approve.addClickListener(e -> {
            if (currentPr != null && currentPr.getId() != null) {
                service.approve(currentPr, "HOPE — Dir. Ramon Aquino");
                refreshGrid();
                notify("Purchase Request approved.", NotificationVariant.LUMO_SUCCESS);
            }
        });
        forwardBAC.addClickListener(e -> {
            if (currentPr != null && currentPr.getId() != null) {
                service.forwardToBAC(currentPr);
                refreshGrid();
                notify("Forwarded to BAC.", NotificationVariant.LUMO_CONTRAST);
            }
        });
        delete.addClickListener(e -> {
            if (currentPr != null && currentPr.getId() != null) {
                ConfirmDialog dialog = new ConfirmDialog(
                    "Delete Purchase Request",
                    "Are you sure you want to delete " + currentPr.getPrNumber() + "? This action cannot be undone.",
                    "Delete", ev -> {
                        service.delete(currentPr);
                        clearForm();
                        refreshGrid();
                        notify("Deleted.", NotificationVariant.LUMO_ERROR);
                    },
                    "Cancel", ev -> {}
                );
                dialog.open();
            }
        });
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void savePr() {
        try {
            if (currentPr == null) currentPr = new PurchaseRequest();
            binder.writeBean(currentPr);
            service.save(currentPr);
            clearForm();
            refreshGrid();
            notify("Purchase Request saved.", NotificationVariant.LUMO_SUCCESS);
        } catch (ValidationException ex) {
            notify("Please fill in all required fields.", NotificationVariant.LUMO_ERROR);
        }
    }

    private void newPurchaseRequest() {
        grid.asSingleSelect().clear();
        populateForm(new PurchaseRequest());
    }

    private void populateForm(PurchaseRequest pr) {
        this.currentPr = pr;
        binder.readBean(pr);
    }

    private void clearForm() {
        this.currentPr = null;
        binder.readBean(null);
    }

    private void refreshGrid() {
        grid.setItems(service.findAll());
    }

    private void notify(String msg, NotificationVariant variant) {
        Notification n = Notification.show(msg, 3000, Notification.Position.BOTTOM_END);
        n.addThemeVariants(variant);
    }
}
