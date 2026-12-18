package org.delcom.ifs25040springbootabsensi.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.server.streams.UploadHandler;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25040springbootabsensi.domain.entity.User;
import org.delcom.ifs25040springbootabsensi.domain.repository.IFileStorage;
import org.delcom.ifs25040springbootabsensi.framework.auth.SessionManager;
import org.delcom.ifs25040springbootabsensi.usecase.AuthUseCase;

import java.io.ByteArrayInputStream;
import java.util.concurrent.atomic.AtomicReference;

@Route(value = ProfileView.ROUTE_PATH, layout = MainLayout.class)
@PageTitle("Profil Pengguna | Absensi PBO")
public class ProfileView extends VerticalLayout {
    public static final String ROUTE_PATH = "profile";

    public ProfileView(AuthUseCase authUseCase, IFileStorage fileStorage) {
        setPadding(true);
        getStyle().set("background", "#f8fafc");

        User current = SessionManager.getCurrentUser();
        if (current == null) {
            return;
        }

        VerticalLayout card = new VerticalLayout();
        card.setWidth("480px");
        card.getStyle().set("background", "#ffffff").set("padding", "20px").set("border-radius", "12px");

        H3 heading = new H3("Pengaturan Profil & Keamanan Akun");
        heading.getStyle().set("color", "#1e3a8a").set("margin-top", "0");

        TextField nameField = new TextField("Nama Lengkap");
        nameField.setValue(current.getFullName());
        nameField.setWidthFull();

        TextField nimField = new TextField("NIM / Kode Dosen");
        nimField.setValue(current.getNim() != null ? current.getNim() : "");
        nimField.setWidthFull();

        PasswordField newPassField = new PasswordField("Password Baru (kosongkan jika tidak diubah)");
        newPassField.setWidthFull();

        AtomicReference<String> photoPath = new AtomicReference<>(current.getPhotoPath());
        UI uploadUi = UI.getCurrent();
        Upload upload = new Upload(UploadHandler.inMemory((metadata, content) -> {
            photoPath.set(fileStorage.store(new ByteArrayInputStream(content), metadata.fileName()));
            uploadUi.access(() -> Notification.show("Foto profil siap disimpan!", 2000, Notification.Position.TOP_CENTER));
        }));
        upload.setAcceptedMimeTypes("image/jpeg", "image/png", "image/webp");

        Button saveBtn = new Button("Simpan Profil", e -> {
            try {
                User updated = authUseCase.updateProfile(
                        current.getId(),
                        nameField.getValue(),
                        nimField.getValue(),
                        newPassField.getValue(),
                        photoPath.get()
                );
                SessionManager.setCurrentUser(updated);
                Notification.show("Profil diperbarui!", 2500, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                UI.getCurrent().getPage().reload();
            } catch (Exception ex) {
                Notification.show(ex.getMessage(), 3000, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        card.add(heading, nameField, nimField, newPassField, new Span("Foto Profil:"), upload, saveBtn);
        add(card);
    }
}
