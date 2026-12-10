package org.delcom.ifs25040springbootabsensi.framework.view;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25040springbootabsensi.domain.entity.User;
import org.delcom.ifs25040springbootabsensi.framework.auth.SessionManager;
import org.delcom.ifs25040springbootabsensi.usecase.AuthUseCase;

@Route(value = "users", layout = MainLayout.class)
@PageTitle("Daftar Mahasiswa | Absensi PBO")
public class UsersView extends VerticalLayout implements BeforeEnterObserver {

    public UsersView(AuthUseCase authUseCase) {
        setSizeFull();
        setPadding(true);
        getStyle().set("background", "#f8fafc");

        H3 heading = new H3("Daftar Pengguna & Mahasiswa Terdaftar (IF 2025)");
        heading.getStyle().set("color", "#1e3a8a").set("margin", "0");

        Grid<User> grid = new Grid<>(User.class, false);
        grid.setSizeFull();
        grid.addColumn(User::getNim).setHeader("NIM / Kode").setAutoWidth(true);
        grid.addColumn(User::getFullName).setHeader("Nama Lengkap").setFlexGrow(1);
        grid.addColumn(User::getUsername).setHeader("Username").setAutoWidth(true);
        grid.addColumn(u -> u.getRole().name()).setHeader("Role").setAutoWidth(true);
        grid.setItems(authUseCase.getAllUsers());

        add(heading, grid);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!SessionManager.isAdmin()) {
            event.forwardTo("");
        }
    }
}
