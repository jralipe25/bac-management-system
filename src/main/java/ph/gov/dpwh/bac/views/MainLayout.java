package ph.gov.dpwh.bac.views;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.theme.lumo.LumoUtility;
import org.springframework.security.core.context.SecurityContextHolder;
import ph.gov.dpwh.bac.views.audit.AuditView;
import ph.gov.dpwh.bac.views.award.ContractAwardView;
import ph.gov.dpwh.bac.views.bidding.BiddingView;
import ph.gov.dpwh.bac.views.dashboard.DashboardView;
import ph.gov.dpwh.bac.views.evaluation.EvaluationView;
import ph.gov.dpwh.bac.views.market.MarketScopingView;
import ph.gov.dpwh.bac.views.pr.PurchaseRequestView;
import ph.gov.dpwh.bac.views.signoff.SignOffView;

@PageTitle("BAC Management System")
public class MainLayout extends AppLayout {

    public MainLayout() {
        setPrimarySection(Section.DRAWER);
        addDrawerContent();
        addHeaderContent();
    }

    private void addHeaderContent() {
        DrawerToggle toggle = new DrawerToggle();
        toggle.setAriaLabel("Menu toggle");

        Span agency = new Span("DPWH — NCR Regional Office");
        agency.addClassNames(LumoUtility.FontSize.SMALL, LumoUtility.TextColor.SECONDARY);

        String userName = resolveUserName();
        Avatar avatar = new Avatar(userName);
        avatar.setColorIndex(1);

        Span name = new Span(userName);
        name.addClassNames(LumoUtility.FontSize.SMALL, LumoUtility.FontWeight.SEMIBOLD);

        Span role = new Span(resolveUserRole());
        role.addClassNames(LumoUtility.FontSize.XSMALL, LumoUtility.TextColor.SECONDARY);

        Div userInfo = new Div(name, new Br(), role);

        HorizontalLayout header = new HorizontalLayout(toggle, agency);
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.expand(agency);
        header.setWidth("100%");
        header.addClassNames(LumoUtility.Padding.Vertical.NONE, LumoUtility.Padding.Horizontal.MEDIUM);

        HorizontalLayout userPanel = new HorizontalLayout(avatar, userInfo);
        userPanel.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        userPanel.addClassNames(LumoUtility.Padding.Horizontal.MEDIUM);

        header.add(userPanel);
        addToNavbar(true, header);
    }

    private void addDrawerContent() {
        // Brand
        Span brand = new Span("BAC");
        brand.addClassNames(LumoUtility.FontWeight.BOLD, LumoUtility.FontSize.LARGE);

        Span tagline = new Span("RA 12009 · NGPA");
        tagline.addClassNames(LumoUtility.FontSize.XSMALL, LumoUtility.TextColor.SECONDARY);

        Div logo = new Div(brand, new Br(), tagline);
        logo.addClassNames(LumoUtility.Padding.MEDIUM, LumoUtility.BorderColor.CONTRAST_10, LumoUtility.Border.BOTTOM);

        SideNav nav = createSideNav();

        Scroller scroller = new Scroller(nav);
        scroller.setClassName(LumoUtility.Padding.SMALL);

        addToDrawer(logo, scroller);
    }

    private SideNav createSideNav() {
        SideNav nav = new SideNav();

        nav.addItem(new SideNavItem("Dashboard",        DashboardView.class,        "vaadin:dashboard"));
        nav.addItem(new SideNavItem("Purchase Requests",PurchaseRequestView.class,  "vaadin:clipboard-text"));
        nav.addItem(new SideNavItem("Market Scoping",   MarketScopingView.class,    "vaadin:search"));
        nav.addItem(new SideNavItem("Bidding",          BiddingView.class,          "vaadin:hammer"));
        nav.addItem(new SideNavItem("Evaluation",       EvaluationView.class,       "vaadin:chart"));
        nav.addItem(new SideNavItem("Contract Award",   ContractAwardView.class,    "vaadin:trophy"));
        nav.addItem(new SideNavItem("Digital Sign-offs",SignOffView.class,          "vaadin:edit"));
        nav.addItem(new SideNavItem("Reports & Audit",  AuditView.class,            "vaadin:file-text"));

        return nav;
    }

    private String resolveUserName() {
        try {
            return SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (Exception e) {
            return "Engr. Maria Santos";
        }
    }

    private String resolveUserRole() {
        try {
            return SecurityContextHolder.getContext()
                    .getAuthentication().getAuthorities()
                    .stream().findFirst()
                    .map(a -> a.toString().replace("ROLE_", ""))
                    .orElse("BAC Chair");
        } catch (Exception e) {
            return "BAC Chair";
        }
    }
}
