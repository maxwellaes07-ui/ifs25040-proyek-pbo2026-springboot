package org.delcom.ifs25040springbootabsensi.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25040springbootabsensi.adapter.presenter.AbsensiPresenter;
import org.delcom.ifs25040springbootabsensi.domain.entity.AttendanceRecord;
import org.delcom.ifs25040springbootabsensi.domain.entity.User;
import org.delcom.ifs25040springbootabsensi.framework.auth.SessionManager;
import org.delcom.ifs25040springbootabsensi.usecase.AbsensiUseCase;

@Route(value = "user-movements", layout = MainLayout.class)
@PageTitle("Rekap Kehadiran | Absensi PBO")
public class UserMovementsView extends VerticalLayout {

    public UserMovementsView(AbsensiUseCase absensiUseCase, AbsensiPresenter presenter) {
        setSizeFull();
        setPadding(true);
        getStyle().set("background", "#f8fafc");

        User current = SessionManager.getCurrentUser();
        boolean isAdmin = SessionManager.isAdmin();

        H3 heading = new H3(isAdmin ? "Rekapitulasi Kehadiran Seluruh Mahasiswa" : "Riwayat Kehadiran Saya");
        heading.getStyle().set("color", "#1e3a8a").set("margin", "0");

        Grid<AttendanceRecord> grid = new Grid<>(AttendanceRecord.class, false);
        grid.setSizeFull();
        grid.addColumn(AttendanceRecord::getStudentNim).setHeader("NIM").setAutoWidth(true);
        grid.addColumn(AttendanceRecord::getStudentName).setHeader("Nama Mahasiswa").setAutoWidth(true);
        grid.addColumn(AttendanceRecord::getCourseName).setHeader("Mata Kuliah").setAutoWidth(true);
        grid.addColumn(AttendanceRecord::getMeetingTitle).setHeader("Pertemuan").setAutoWidth(true);
        grid.addColumn(r -> presenter.formatStatusBadge(r.getStatus())).setHeader("Status").setAutoWidth(true);
        grid.addColumn(AttendanceRecord::getNote).setHeader("Catatan").setFlexGrow(1);

        grid.addComponentColumn(rec -> {
            if (rec.getProofPath() != null && !rec.getProofPath().isBlank()) {
                Image thumb = new Image(rec.getProofPath(), "Bukti");
                thumb.setWidth("42px");
                thumb.setHeight("42px");
                thumb.getStyle().set("border-radius", "6px").set("object-fit", "cover").set("cursor", "pointer");
                thumb.addClickListener(e -> MainLayout.openZoomModal(rec.getProofPath(), "Bukti: " + rec.getStudentName()));
                return thumb;
            }
            return new Span("-");
        }).setHeader("Bukti").setAutoWidth(true);

        if (isAdmin) {
            grid.addComponentColumn(rec -> {
                Button delBtn = new Button("Hapus", e -> {
                    absensiUseCase.deleteRecord(rec.getId());
                    grid.setItems(absensiUseCase.getAllRecords());
                });
                delBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);
                return delBtn;
            }).setHeader("Aksi").setAutoWidth(true);
        }

        if (current != null) {
            grid.setItems(isAdmin ? absensiUseCase.getAllRecords() : absensiUseCase.getRecordsByUser(current.getId()));
        }

        add(heading, grid);
    }
}
