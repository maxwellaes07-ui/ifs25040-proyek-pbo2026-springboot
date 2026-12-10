package org.delcom.ifs25040springbootabsensi.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25040springbootabsensi.adapter.presenter.AbsensiPresenter;
import org.delcom.ifs25040springbootabsensi.domain.entity.*;
import org.delcom.ifs25040springbootabsensi.domain.repository.IFileStorage;
import org.delcom.ifs25040springbootabsensi.framework.auth.SessionManager;
import org.delcom.ifs25040springbootabsensi.usecase.AbsensiUseCase;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Dashboard Sesi Kelas | Absensi PBO")
public class DashboardView extends VerticalLayout {

    private final AbsensiUseCase absensiUseCase;
    private final AbsensiPresenter presenter;
    private final IFileStorage fileStorage;

    private final HorizontalLayout summaryRow = new HorizontalLayout();
    private final Grid<ClassSession> sessionGrid = new Grid<>(ClassSession.class, false);
    private final TextField searchField = new TextField();
    private final ComboBox<String> statusFilter = new ComboBox<>();
    private final ComboBox<String> sortBox = new ComboBox<>();
    private final List<AiSessionSuggestion> previewSuggestions = new ArrayList<>();

    public DashboardView(AbsensiUseCase absensiUseCase,
                         AbsensiPresenter presenter,
                         IFileStorage fileStorage) {
        this.absensiUseCase = absensiUseCase;
        this.presenter = presenter;
        this.fileStorage = fileStorage;

        setSizeFull();
        setPadding(true);
        getStyle().set("background", "#f8fafc");

        summaryRow.setWidthFull();
        add(summaryRow);

        if (SessionManager.isAdmin()) {
            add(buildAiAssistantPanel());
        }

        add(buildToolbar());
        configureGrid();
        add(sessionGrid);

        refreshData();
    }

    private HorizontalLayout buildToolbar() {
        HorizontalLayout bar = new HorizontalLayout();
        bar.setWidthFull();
        bar.setAlignItems(FlexComponent.Alignment.END);
        bar.getStyle()
                .set("background", "#ffffff")
                .set("padding", "12px 16px")
                .set("border-radius", "12px");

        searchField.setPlaceholder("Cari mata kuliah / pertemuan / topik...");
        searchField.setWidth("280px");
        searchField.addValueChangeListener(e -> refreshData());

        statusFilter.setItems("Semua Status", "Dibuka", "Ditutup");
        statusFilter.setValue("Semua Status");
        statusFilter.addValueChangeListener(e -> refreshData());

        sortBox.setItems("Terbaru di Atas", "Terlama di Atas");
        sortBox.setValue("Terbaru di Atas");
        sortBox.addValueChangeListener(e -> refreshData());

        bar.add(searchField, statusFilter, sortBox);

        if (SessionManager.isAdmin()) {
            Button addBtn = new Button("+ Buat Sesi Kelas", e -> openSessionFormDialog(null));
            addBtn.setId("btn-new-session");
            addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            bar.add(addBtn);
        }
        return bar;
    }

    private VerticalLayout buildAiAssistantPanel() {
        VerticalLayout panel = new VerticalLayout();
        panel.setWidthFull();
        panel.getStyle()
                .set("background", "#ffffff")
                .set("padding", "14px 18px")
                .set("border-radius", "12px")
                .set("border-left", "4px solid #2563eb");

        H4 title = new H4("AI Asisten Perencana Sesi Kuliah");
        title.getStyle().set("margin", "0").set("color", "#1e3a8a");

        HorizontalLayout inputRow = new HorizontalLayout();
        inputRow.setWidthFull();
        inputRow.setAlignItems(FlexComponent.Alignment.END);

        TextField promptField = new TextField("Instruksi Topik / Kebutuhan Kelas");
        promptField.setId("ai-prompt-input");
        promptField.setPlaceholder("Contoh: Buatkan 2 sesi klinik kode untuk mahasiswa yang sering absen");
        promptField.setWidth("460px");

        ProgressBar spinner = new ProgressBar();
        spinner.setIndeterminate(true);
        spinner.setWidth("180px");
        spinner.setVisible(false);

        Grid<AiSessionSuggestion> previewGrid = new Grid<>(AiSessionSuggestion.class, false);
        previewGrid.setHeight("165px");
        previewGrid.setVisible(false);
        previewGrid.addColumn(AiSessionSuggestion::courseName).setHeader("Mata Kuliah");
        previewGrid.addColumn(AiSessionSuggestion::meetingTitle).setHeader("Pertemuan");
        previewGrid.addColumn(AiSessionSuggestion::targetAttendance).setHeader("Target Hadir");
        previewGrid.addColumn(AiSessionSuggestion::reason).setHeader("Alasan AI");

        Button applyBtn = new Button("Terapkan ke Jadwal Kelas", e -> {
            int applied = absensiUseCase.applyAiSuggestions(previewSuggestions);
            previewSuggestions.clear();
            previewGrid.setVisible(false);
            e.getSource().setVisible(false);
            refreshData();
            Notification.show(applied + " sesi dari AI berhasil ditambahkan!", 3000, Notification.Position.TOP_CENTER)
                    .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        });
        applyBtn.setId("ai-apply-btn");
        applyBtn.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
        applyBtn.setVisible(false);

        Button generateBtn = new Button("Generate Saran AI", e -> {
            String prompt = promptField.getValue();
            if (prompt == null || prompt.isBlank()) {
                Notification.show("Masukkan instruksi AI terlebih dahulu.", 2500, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
                return;
            }
            UI ui = UI.getCurrent();
            e.getSource().setEnabled(false);
            spinner.setVisible(true);

            CompletableFuture.supplyAsync(() -> absensiUseCase.generateAiSuggestions(prompt))
                    .whenComplete((result, err) -> ui.access(() -> {
                        spinner.setVisible(false);
                        e.getSource().setEnabled(true);
                        if (err != null) {
                            Notification.show("Gagal memanggil AI: " + err.getMessage(), 3000, Notification.Position.TOP_CENTER)
                                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
                        } else {
                            previewSuggestions.clear();
                            previewSuggestions.addAll(result);
                            previewGrid.setItems(previewSuggestions);
                            previewGrid.setVisible(true);
                            applyBtn.setVisible(true);
                        }
                    }));
        });
        generateBtn.setId("ai-generate-btn");
        generateBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        inputRow.add(promptField, generateBtn, spinner, applyBtn);
        panel.add(title, inputRow, previewGrid);
        return panel;
    }

    private void configureGrid() {
        sessionGrid.setSizeFull();
        sessionGrid.addComponentColumn(s -> {
            if (s.getBannerPath() != null && !s.getBannerPath().isBlank()) {
                Image thumb = new Image(s.getBannerPath(), "Materi");
                thumb.setWidth("42px");
                thumb.setHeight("42px");
                thumb.getStyle().set("border-radius", "6px").set("object-fit", "cover").set("cursor", "pointer");
                thumb.addClickListener(e -> MainLayout.openZoomModal(s.getBannerPath(), s.getMeetingTitle()));
                return thumb;
            }
            return new Span("-");
        }).setHeader("Lampiran").setAutoWidth(true);

        sessionGrid.addColumn(ClassSession::getCourseName).setHeader("Mata Kuliah").setAutoWidth(true);
        sessionGrid.addColumn(ClassSession::getMeetingTitle).setHeader("Pertemuan").setAutoWidth(true);
        sessionGrid.addColumn(s -> s.getSessionDate().toString()).setHeader("Tanggal").setAutoWidth(true);
        sessionGrid.addColumn(presenter::formatSessionStatus).setHeader("Status").setAutoWidth(true);
        sessionGrid.addColumn(s -> presenter.formatSessionAttendanceProgress(s, absensiUseCase.getRecordsBySession(s.getId())))
                .setHeader("Capaian Hadir").setAutoWidth(true);
        sessionGrid.addColumn(ClassSession::getTopic).setHeader("Topik Bahasan").setFlexGrow(1);

        sessionGrid.addComponentColumn(session -> {
            HorizontalLayout actions = new HorizontalLayout();
            if (SessionManager.isAdmin()) {
                Button editBtn = new Button("Edit", e -> openSessionFormDialog(session));
                editBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);

                Button delBtn = new Button("Hapus", e -> {
                    absensiUseCase.deleteSession(session.getId());
                    refreshData();
                });
                delBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);
                actions.add(editBtn, delBtn);
            } else {
                Button absenBtn = new Button("Isi Absensi", e -> openCheckInDialog(session));
                absenBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SMALL);
                absenBtn.setEnabled(session.isOpen());
                actions.add(absenBtn);
            }
            return actions;
        }).setHeader("Aksi").setAutoWidth(true);
    }

    private void openSessionFormDialog(ClassSession existing) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(existing == null ? "Buat Sesi Kelas Baru" : "Ubah Sesi Kelas");

        VerticalLayout form = new VerticalLayout();
        form.setWidth("420px");

        TextField courseField = new TextField("Mata Kuliah");
        courseField.setValue(existing != null ? existing.getCourseName() : "Pemrograman Berorientasi Objek");
        courseField.setWidthFull();

        TextField titleField = new TextField("Judul Pertemuan");
        titleField.setValue(existing != null ? existing.getMeetingTitle() : "");
        titleField.setWidthFull();

        TextArea topicField = new TextArea("Topik Bahasan");
        topicField.setValue(existing != null ? existing.getTopic() : "");
        topicField.setWidthFull();

        DatePicker datePicker = new DatePicker("Tanggal Pertemuan");
        datePicker.setValue(existing != null ? existing.getSessionDate() : LocalDate.now());
        datePicker.setWidthFull();

        IntegerField targetField = new IntegerField("Target Kehadiran Minimal");
        targetField.setValue(existing != null ? existing.getTargetAttendance() : 48);
        targetField.setMin(0);
        targetField.setWidthFull();

        Checkbox openCheck = new Checkbox("Sesi Dibuka untuk Mahasiswa");
        openCheck.setValue(existing == null || existing.isOpen());

        AtomicReference<String> uploadedBanner = new AtomicReference<>(existing != null ? existing.getBannerPath() : null);
        MemoryBuffer buffer = new MemoryBuffer();
        Upload upload = new Upload(buffer);
        upload.setAcceptedFileTypes("image/jpeg", "image/png", "image/webp");
        upload.addSucceededListener(ev -> {
            uploadedBanner.set(fileStorage.store(buffer.getInputStream(), ev.getFileName()));
            Notification.show("Gambar materi terunggah!", 2000, Notification.Position.TOP_CENTER);
        });

        Button saveBtn = new Button("Simpan Sesi", e -> {
            try {
                if (existing == null) {
                    absensiUseCase.createSession(
                            courseField.getValue(), titleField.getValue(), topicField.getValue(),
                            datePicker.getValue(), targetField.getValue() != null ? targetField.getValue() : 0,
                            openCheck.getValue(), uploadedBanner.get()
                    );
                } else {
                    absensiUseCase.updateSession(
                            existing.getId(), courseField.getValue(), titleField.getValue(), topicField.getValue(),
                            datePicker.getValue(), targetField.getValue() != null ? targetField.getValue() : 0,
                            openCheck.getValue(), uploadedBanner.get()
                    );
                }
                dialog.close();
                refreshData();
                Notification.show("Sesi kelas tersimpan!", 2500, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            } catch (Exception ex) {
                Notification.show(ex.getMessage(), 3000, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        form.add(courseField, titleField, topicField, datePicker, targetField, openCheck, new Span("Unggah Poster/Materi (Opsional):"), upload);
        dialog.add(form);
        dialog.getFooter().add(new Button("Batal", e -> dialog.close()), saveBtn);
        dialog.open();
    }

    private void openCheckInDialog(ClassSession session) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Absensi: " + session.getMeetingTitle());

        VerticalLayout form = new VerticalLayout();
        form.setWidth("400px");

        ComboBox<AttendanceStatus> statusCombo = new ComboBox<>("Status Kehadiran");
        statusCombo.setItems(AttendanceStatus.HADIR, AttendanceStatus.IZIN, AttendanceStatus.SAKIT);
        statusCombo.setValue(AttendanceStatus.HADIR);
        statusCombo.setWidthFull();

        TextArea noteArea = new TextArea("Catatan / Keterangan");
        noteArea.setWidthFull();

        AtomicReference<String> proofUrl = new AtomicReference<>(null);
        MemoryBuffer buffer = new MemoryBuffer();
        Upload upload = new Upload(buffer);
        upload.setAcceptedFileTypes("image/jpeg", "image/png", "image/webp");
        upload.addSucceededListener(ev -> {
            proofUrl.set(fileStorage.store(buffer.getInputStream(), ev.getFileName()));
            Notification.show("Bukti foto berhasil diunggah!", 2000, Notification.Position.TOP_CENTER);
        });

        Button submitBtn = new Button("Kirim Kehadiran", e -> {
            try {
                User current = SessionManager.getCurrentUser();
                absensiUseCase.submitAttendance(
                        session.getId(), current.getId(), statusCombo.getValue(),
                        noteArea.getValue(), proofUrl.get(), false
                );
                dialog.close();
                refreshData();
                Notification.show("Kehadiran tercatat!", 2500, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            } catch (Exception ex) {
                Notification.show(ex.getMessage(), 3000, Notification.Position.TOP_CENTER)
                        .addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        });
        submitBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        form.add(statusCombo, noteArea, new Span("Unggah Bukti Foto/Surat (Opsional):"), upload);
        dialog.add(form);
        dialog.getFooter().add(new Button("Batal", e -> dialog.close()), submitBtn);
        dialog.open();
    }

    private void refreshData() {
        AttendanceSummary summary = absensiUseCase.getSummary();
        summaryRow.removeAll();
        summaryRow.add(
                createMetricCard("Total Sesi Kelas", String.valueOf(summary.totalSessions()), "#1e3a8a"),
                createMetricCard("Sesi Dibuka", String.valueOf(summary.openSessions()), "#15803d"),
                createMetricCard("Total Rekam Absensi", String.valueOf(summary.totalRecords()), "#0369a1"),
                createMetricCard("Sesi Di Bawah Target", String.valueOf(summary.lowAttendanceSessions()), "#b91c1c")
        );

        Boolean openFilter = switch (statusFilter.getValue() != null ? statusFilter.getValue() : "Semua Status") {
            case "Dibuka" -> Boolean.TRUE;
            case "Ditutup" -> Boolean.FALSE;
            default -> null;
        };
        boolean newestFirst = !"Terlama di Atas".equals(sortBox.getValue());
        sessionGrid.setItems(absensiUseCase.listSessions(searchField.getValue(), openFilter, newestFirst));
    }

    private VerticalLayout createMetricCard(String label, String value, String color) {
        VerticalLayout card = new VerticalLayout();
        card.setPadding(true);
        card.setSpacing(false);
        card.getStyle()
                .set("background", "#ffffff")
                .set("border-radius", "12px")
                .set("box-shadow", "0 2px 6px rgba(15,23,42,0.05)");
        Span lbl = new Span(label);
        lbl.getStyle().set("font-size", "0.85rem").set("color", "#64748b");
        H2 val = new H2(value);
        val.getStyle().set("margin", "4px 0 0 0").set("color", color);
        card.add(lbl, val);
        return card;
    }
}
