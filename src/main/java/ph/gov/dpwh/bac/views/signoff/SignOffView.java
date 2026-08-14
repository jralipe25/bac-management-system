package ph.gov.dpwh.bac.views.signoff;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.RolesAllowed;
import ph.gov.dpwh.bac.model.SignOffDocument;
import ph.gov.dpwh.bac.service.SignOffService;
import ph.gov.dpwh.bac.views.MainLayout;

@PageTitle("Digital Sign-offs")
@Route(value = "sign-offs", layout = MainLayout.class)
@RolesAllowed({"BAC_CHAIR", "BAC_MEMBER", "BAC_SECRETARIAT", "HOPE"})
public class SignOffView extends VerticalLayout {

    private final SignOffService service;
    private final Grid<SignOffDocument> pendingGrid   = new Grid<>(SignOffDocument.class, false);
    private final Grid<SignOffDocument> completedGrid = new Grid<>(SignOffDocument.class, false);

    public SignOffView(SignOffService service) {
        this.service = service;
        addClassNames(LumoUtility.Padding.LARGE);
        setSizeFull();

        add(new H2("Digital Sign-offs"));
        add(new Span("Approval queue and digital signature tracking"));

        add(new H3("Pending Approvals"));
        configurePendingGrid();
        add(pendingGrid);

        add(new H3("Signed Documents — Audit Trail"));
        configureCompletedGrid();
        add(completedGrid);

        refreshGrids();
    }

    private void configurePendingGrid() {
        pendingGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_NO_BORDER);
        pendingGrid.setAllRowsVisible(true);

        pendingGrid.addColumn(SignOffDocument::getDocumentId).setHeader("Doc ID").setWidth("120px").setFlexGrow(0);
        pendingGrid.addColumn(SignOffDocument::getDocumentType).setHeader("Type").setWidth("160px").setFlexGrow(0);
        pendingGrid.addColumn(SignOffDocument::getDescription).setHeader("Description").setFlexGrow(2);
        pendingGrid.addColumn(SignOffDocument::getPendingFrom).setHeader("Pending From").setFlexGrow(1);
        pendingGrid.addColumn(d -> d.getDueDate() != null ? d.getDueDate().toString() : "—").setHeader("Due Date").setWidth("110px").setFlexGrow(0);
        pendingGrid.addColumn(SignOffDocument::getPriority).setHeader("Priority").setWidth("90px").setFlexGrow(0);

        pendingGrid.addComponentColumn(doc -> {
            Button sign = new Button("Sign");
            sign.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
            sign.addClickListener(e -> {
                ConfirmDialog dialog = new ConfirmDialog(
                    "Confirm Digital Signature",
                    "You are about to digitally sign: " + doc.getDescription()
                        + "\n\nThis action is irreversible and will be recorded in the audit trail.",
                    "Sign Document",
                    ev -> {
                        service.sign(doc);
                        refreshGrids();
                        Notification n = Notification.show(
                            "Document signed. Recorded in audit trail.",
                            3000, Notification.Position.BOTTOM_END
                        );
                        n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                    },
                    "Cancel", ev -> {}
                );
                dialog.open();
            });
            return sign;
        }).setHeader("Action").setWidth("100px").setFlexGrow(0);
    }

    private void configureCompletedGrid() {
        completedGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_NO_BORDER);
        completedGrid.setAllRowsVisible(true);

        completedGrid.addColumn(SignOffDocument::getDocumentReference).setHeader("Reference").setWidth("140px").setFlexGrow(0);
        completedGrid.addColumn(SignOffDocument::getDocumentType).setHeader("Type").setWidth("160px").setFlexGrow(0);
        completedGrid.addColumn(SignOffDocument::getDescription).setHeader("Description").setFlexGrow(2);
        completedGrid.addColumn(SignOffDocument::getSignedBy).setHeader("Signed By").setFlexGrow(1);
        completedGrid.addColumn(SignOffDocument::getSignatoryRole).setHeader("Role").setWidth("130px").setFlexGrow(0);
        completedGrid.addColumn(d -> d.getSignedAt() != null ? d.getSignedAt().toString() : "—")
                .setHeader("Signed At").setWidth("170px").setFlexGrow(0);
    }

    private void refreshGrids() {
        pendingGrid.setItems(service.findPending());
        completedGrid.setItems(service.findSigned());
    }
}
