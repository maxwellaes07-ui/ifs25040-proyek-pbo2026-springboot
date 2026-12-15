package org.delcom.ifs25040springbootabsensi.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.RouterLink;
import org.delcom.ifs25040springbootabsensi.domain.entity.User;
import org.delcom.ifs25040springbootabsensi.framework.auth.SessionManager;

public class MainLayout extends AppLayout implements BeforeEnterObserver {

    public MainLayout() {
        UI.getCurrent().getPage().executeJs(
                "document.documentElement.lang = $0; "
                        + "document.querySelector('vaadin-connection-indicator')?.setAttribute('role', 'status')",
                "id");

        User user = SessionManager.getCurrentUser();
        if (user == null) {
            return;
        }

        HorizontalLayout navbar = new HorizontalLayout();
        navbar.setWidthFull();
        navbar.setPadding(true);
        navbar.setAlignItems(FlexComponent.Alignment.CENTER);
        navbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        navbar.getStyle()
                .set("background", "#ffffff")
                .set("border-bottom", "1px solid #e2e8f0");

        HorizontalLayout left = new HorizontalLayout();
        left.setAlignItems(FlexComponent.Alignment.CENTER);

        String avatarSrc = (user.getPhotoPath() != null && !user.getPhotoPath().isBlank())
                ? user.getPhotoPath()
                : "https://ui-avatars.com/api/?name=" + user.getFullName().replace(" ", "+");
        Image avatar = new Image(avatarSrc, "Profil");
        avatar.setWidth("38px");
        avatar.setHeight("38px");
        avatar.getStyle().set("border-radius", "50%").set("object-fit", "cover").set("cursor", "pointer");
        avatar.addClickListener(e -> openZoomModal(avatarSrc, "Foto Profil: " + user.getFullName()));

        H4 brand = new H4("Absensi Kelas PBO");
        brand.getStyle().set("margin", "0").set("color", "#1e3a8a");

        RouterLink dashboardLink = new RouterLink("Sesi Kelas", DashboardView.class);
        RouterLink movementsLink = new RouterLink("Rekap Kehadiran", UserMovementsView.class);
        RouterLink profileLink = new RouterLink("Profil", ProfileView.class);

        left.add(avatar, brand, dashboardLink, movementsLink);
        if (SessionManager.isAdmin()) {
            RouterLink usersLink = new RouterLink("Daftar Mahasiswa", UsersView.class);
            left.add(usersLink);
        }
        left.add(profileLink);

        HorizontalLayout right = new HorizontalLayout();
        right.setAlignItems(FlexComponent.Alignment.CENTER);
        Span badge = new Span(user.getFullName() + " (" + user.getNim() + " • " + user.getRole() + ")");
        badge.getStyle().set("font-size", "0.85rem").set("color", "#475569");

        Button logoutBtn = new Button("Keluar", e -> {
            SessionManager.logout();
            UI.getCurrent().navigate("login");
        });
        logoutBtn.setId("nav-logout");
        logoutBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);

        right.add(badge, logoutBtn);
        navbar.add(left, right);
        addToNavbar(navbar);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!SessionManager.isLoggedIn()) {
            event.forwardTo("login");
        }
    }

    public static void openZoomModal(String imageUrl, String caption) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(caption);

        Image img = new Image(imageUrl, caption);
        img.getStyle()
                .set("max-width", "75vw")
                .set("max-height", "65vh")
                .set("transition", "transform 0.2s ease")
                .set("transform", "scale(1.0)");

        final boolean[] zoomed = {false};
        Button zoomBtn = new Button("Zoom 1.8x", e -> {
            zoomed[0] = !zoomed[0];
            img.getStyle().set("transform", zoomed[0] ? "scale(1.8)" : "scale(1.0)");
            e.getSource().setText(zoomed[0] ? "Reset 1.0x" : "Zoom 1.8x");
        });
        Button closeBtn = new Button("Tutup", e -> dialog.close());

        dialog.add(img);
        dialog.getFooter().add(zoomBtn, closeBtn);
        dialog.open();
    }
}
