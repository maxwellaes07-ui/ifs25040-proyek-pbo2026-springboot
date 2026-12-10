package org.delcom.ifs25040springbootabsensi.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import org.delcom.ifs25040springbootabsensi.domain.entity.Role;
import org.delcom.ifs25040springbootabsensi.domain.entity.User;
import org.delcom.ifs25040springbootabsensi.framework.auth.SessionManager;
import org.delcom.ifs25040springbootabsensi.usecase.AuthUseCase;

@Route("register")
@PageTitle("Registrasi | Sistem Absensi Kelas PBO")
public class RegisterView extends VerticalLayout {

    public RegisterView(AuthUseCase authUseCase) {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        getStyle().set("background", "linear-gradient(135deg, #f8fafc 0%, #e0e7ff 100%)");

        VerticalLayout card = new VerticalLayout();
        card.setWidth("420px");
        card.setPadding(true);
        card.getStyle()
                .set("background", "#ffffff")
                .set("border-radius", "14px")
                .set("box-shadow", "0 10px 25px rgba(15, 23, 42, 0.08)");

        H2 title = new H2("Registrasi Mahasiswa");
        title.getStyle().set("margin", "0").set("color", "#1e3a8a");
        Paragraph subtitle = new Paragraph("Buat akun baru untuk mencatat kehadiran kelas");
        subtitle.getStyle().set("margin-top", "4px").set("color", "#64748b");

        TextField nimField = new TextField("NIM");
        nimField.setId("reg-nim");
        nimField.setWidthFull();

        TextField fullNameField = new TextField("Nama Lengkap");
        fullNameField.setId("reg-fullname");
        fullNameField.setWidthFull();

        TextField usernameField = new TextField("Username");
        usernameField.setId("reg-username");
        usernameField.setWidthFull();

        PasswordField passwordField = new PasswordField("Password (min. 8 karakter)");
        passwordField.setId("reg-password");
        passwordField.setWidthFull();

        Button regButton = new Button("Daftar Akun", e -> {
            try {
                User created = authUseCase.register(
                        usernameField.getValue(),
                        nimField.getValue(),
                        fullNameField.getValue(),
                        passwordField.getValue(),
                        Role.USER
                );
                SessionManager.setCurrentUser(created);
                UI.getCurrent().navigate("");
            } catch (Exception ex) {
                Notification.show(ex.getMessage(), 3000, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        regButton.setId("reg-submit");
        regButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        regButton.setWidthFull();

        RouterLink loginLink = new RouterLink("Sudah memiliki akun? Masuk di sini", LoginView.class);

        card.add(title, subtitle, nimField, fullNameField, usernameField, passwordField, regButton, loginLink);
        add(card);
    }
}
