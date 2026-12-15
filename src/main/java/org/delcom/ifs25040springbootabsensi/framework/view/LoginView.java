package org.delcom.ifs25040springbootabsensi.framework.view;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import org.delcom.ifs25040springbootabsensi.domain.entity.User;
import org.delcom.ifs25040springbootabsensi.framework.auth.SessionManager;
import org.delcom.ifs25040springbootabsensi.usecase.AuthUseCase;

@Route("login")
@PageTitle("Login | Sistem Absensi Kelas PBO")
public class LoginView extends VerticalLayout {

    public LoginView(AuthUseCase authUseCase) {
        UI.getCurrent().getPage().executeJs(
                "document.documentElement.lang = $0; "
                        + "document.querySelector('vaadin-connection-indicator')?.setAttribute('role', 'status')",
                "id");
        getElement().setAttribute("role", "main");
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        getStyle().set("background", "linear-gradient(135deg, #f8fafc 0%, #e0e7ff 100%)");

        VerticalLayout card = new VerticalLayout();
        card.setWidth("min(420px, calc(100vw - 32px))");
        card.setPadding(true);
        card.getStyle()
                .set("background", "#ffffff")
                .set("border-radius", "14px")
                .set("box-shadow", "0 10px 25px rgba(15, 23, 42, 0.08)");

        H1 title = new H1("Sistem Absensi Kelas");
        title.getStyle().set("margin", "0").set("color", "#1e3a8a");
        Paragraph subtitle = new Paragraph("Masuk untuk mengelola atau mengisi kehadiran perkuliahan");
        subtitle.getStyle().set("margin-top", "4px").set("color", "#64748b");

        TextField usernameField = new TextField("Username");
        usernameField.setId("login-username");
        usernameField.setPlaceholder("admin atau 11s25040");
        usernameField.setWidthFull();

        PasswordField passwordField = new PasswordField("Password");
        passwordField.setId("login-password");
        passwordField.setPlaceholder("Minimal 8 karakter");
        passwordField.setWidthFull();

        Button submitButton = new Button("Masuk", e -> {
            try {
                User user = authUseCase.login(usernameField.getValue(), passwordField.getValue());
                SessionManager.setCurrentUser(user);
                UI.getCurrent().navigate("");
            } catch (Exception ex) {
                Notification.show(ex.getMessage(), 3000, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        submitButton.setId("login-submit");
        submitButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submitButton.setWidthFull();
        usernameField.addKeyPressListener(Key.ENTER, event -> submitButton.click());
        passwordField.addKeyPressListener(Key.ENTER, event -> submitButton.click());
        submitButton.addClickShortcut(Key.ENTER);

        Span hint = new Span("Akun Dosen: admin / admin12345 • Mahasiswa IF25: <nim> / mhs12345");
        hint.getStyle().set("font-size", "0.8rem").set("color", "#64748b");

        RouterLink registerLink = new RouterLink("Belum punya akun? Daftar Mahasiswa Baru", RegisterView.class);

        card.add(title, subtitle, usernameField, passwordField, submitButton, hint, registerLink);
        add(card);
    }
}
