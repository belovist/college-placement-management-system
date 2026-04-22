package com.placementcell.ui;

import com.placementcell.exception.DataAccessException;
import com.placementcell.exception.DuplicateRecordException;
import com.placementcell.exception.EligibilityException;
import com.placementcell.exception.NotFoundException;
import com.placementcell.exception.ValidationException;
import com.placementcell.model.ApplicationForm;
import com.placementcell.model.ApplicationRecord;
import com.placementcell.model.Company;
import com.placementcell.model.CompanyForm;
import com.placementcell.model.DriveForm;
import com.placementcell.model.PlacementSnapshot;
import com.placementcell.model.PlacementDrive;
import com.placementcell.model.Student;
import com.placementcell.model.StudentEligibility;
import com.placementcell.model.StudentForm;
import com.placementcell.service.PlacementDataService;
import com.placementcell.util.CsvExporter;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

public class PlacementManagementFrame extends JFrame {
    private final PlacementDataService dataService;
    private final CardLayout contentLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(contentLayout);
    private final JLabel headerTitle = new JLabel("Placement Dashboard");
    private final JLabel headerSubtitle = new JLabel("Pure Java Swing frontend with MySQL-backed placement workflows.");
    private final Map<String, JButton> navigationButtons = new LinkedHashMap<>();
    private final Map<String, SnapshotConsumer> snapshotConsumers = new LinkedHashMap<>();
private class CompaniesPanel extends JPanel implements SnapshotConsumer {
        private final DefaultTableModel model = createModel(
                "ID", "Company", "Role", "Location", "Package", "Min CGPA", "Backlogs", "Status");
        private final JTable table = createTable(model);
        private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        private final JTextField searchField   = new JTextField(18);
        private final JComboBox<String> statusFilter = new JComboBox<>(
                new String[]{"All", "ACTIVE", "PAUSED", "CLOSED"});
 
        // Form fields
        private final JLabel    modeLabel        = createCaption("Create mode");
        private final JTextField companyNameField = new JTextField();
        private final JTextField locationField    = new JTextField();
        private final JTextField branchField      = new JTextField();
        private final JTextField roleField        = new JTextField();
        private final JTextField packageField     = new JTextField();
        private final JTextField minCgpaField     = new JTextField();
        private final JTextField maxBacklogsField = new JTextField("0");
        private final JComboBox<String> genderField = new JComboBox<>(
                new String[]{"Any", "Female", "Male"});
        private final JComboBox<String> statusField = new JComboBox<>(
                new String[]{"ACTIVE", "PAUSED", "CLOSED"});
 
        private Long selectedCompanyId;
 
        private CompaniesPanel() {
            setOpaque(false);
            setLayout(new BorderLayout(0, 14));
 
            UiTheme.styleField(searchField);
            UiTheme.styleCombo(statusFilter);
            configureTableFilter(sorter, searchField, statusFilter, 7);
            table.setRowSorter(sorter);
 
            // Load selected row into form when user clicks a table row
            table.getSelectionModel().addListSelectionListener(event -> {
                if (!event.getValueIsAdjusting()) {
                    loadSelectedCompanyIntoForm();
                }
            });
 
            JPanel formCard = buildFormCard("Register / Edit Company",
                    "Create or update recruiter details and eligibility rules.");
            JPanel fields = createFieldGrid();
            GridBagConstraints constraints = new GridBagConstraints();
            constraints.insets = new Insets(0, 0, 10, 10);
 
            List.of(companyNameField, locationField, branchField, roleField,
                    packageField, minCgpaField, maxBacklogsField).forEach(UiTheme::styleField);
            UiTheme.styleCombo(genderField);
            UiTheme.styleCombo(statusField);
 
            addField(fields, constraints, 0, "Company Name",   companyNameField);
            addField(fields, constraints, 1, "Location",       locationField);
            addField(fields, constraints, 2, "Branch",         branchField);
            addField(fields, constraints, 3, "Job Role",       roleField);
            addField(fields, constraints, 4, "Package (LPA)",  packageField);
            addField(fields, constraints, 5, "Min CGPA",       minCgpaField);
            addField(fields, constraints, 6, "Max Backlogs",   maxBacklogsField);
            addField(fields, constraints, 7, "Allowed Gender", genderField);
            addField(fields, constraints, 8, "Status",         statusField);
 
            JButton saveButton   = new JButton("Save Company");
            JButton updateButton = new JButton("Update Selected");
            JButton deleteButton = new JButton("Delete Selected");
            JButton clearButton  = new JButton("Clear");
 
            UiTheme.stylePrimaryButton(saveButton);
            UiTheme.styleSecondaryButton(updateButton);
            UiTheme.styleSecondaryButton(deleteButton);
            UiTheme.styleSecondaryButton(clearButton);
 
            saveButton.addActionListener(event   -> saveCompany());
            updateButton.addActionListener(event -> updateCompany());
            deleteButton.addActionListener(event -> deleteCompany());
            clearButton.addActionListener(event  -> clearCompanyForm());
 
            JPanel footer = new JPanel(new BorderLayout(0, 8));
            footer.setOpaque(false);
            footer.add(modeLabel, BorderLayout.NORTH);
            footer.add(createToolbar(saveButton, updateButton, deleteButton, clearButton),
                    BorderLayout.SOUTH);
 
            formCard.add(fields, BorderLayout.CENTER);
            formCard.add(footer, BorderLayout.SOUTH);
 
            JPanel tableCard = buildFormCard("Company Directory",
                    "Review openings, packages, and active recruiter rules.");
            JButton exportButton  = new JButton("Export CSV");
            JButton refreshButton = new JButton("Refresh");
            UiTheme.styleSecondaryButton(exportButton);
            UiTheme.styleSecondaryButton(refreshButton);
            exportButton.addActionListener(event  -> exportTable(table, "companies.csv"));
            refreshButton.addActionListener(event -> refreshSnapshot(true, "Company data refreshed."));
 
            tableCard.add(createToolbar(
                    createCaption("Search"), searchField,
                    createCaption("Status"), statusFilter,
                    refreshButton, exportButton), BorderLayout.NORTH);
            tableCard.add(createScrollPane(table), BorderLayout.CENTER);
 
            JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formCard, tableCard);
            splitPane.setResizeWeight(0.34);
            splitPane.setBorder(null);
            add(splitPane, BorderLayout.CENTER);
        }
 
        @Override
        public void accept(PlacementSnapshot snapshot) {
            model.setRowCount(0);
            snapshot.companies().forEach(company -> model.addRow(new Object[]{
                    company.id(),
                    company.companyName(),
                    company.jobRole(),
                    company.location(),
                    formatDecimal(company.packageLpa()),
                    formatDecimal(company.minCgpa()),
                    company.maxBacklogs(),
                    company.status()
            }));
        }
 
        // ── Actions ────────────────────────────────────────────────────────
 
        private void saveCompany() {
            if (runMutation("Company saved successfully.",
                    () -> dataService.createCompany(buildForm()))) {
                clearCompanyForm();
            }
        }
 
        private void updateCompany() {
            if (selectedCompanyId == null) {
                JOptionPane.showMessageDialog(this,
                        "Select a company row first to update it.", "CPMS",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            long idToUpdate = selectedCompanyId;
            if (runMutation("Company updated successfully.",
                    () -> dataService.updateCompany(idToUpdate, buildForm()))) {
                clearCompanyForm();
            }
        }
 
        private void deleteCompany() {
            if (selectedCompanyId == null) {
                JOptionPane.showMessageDialog(this,
                        "Select a company row first to delete it.", "CPMS",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete this company? All linked drives and applications will also be removed.",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm != JOptionPane.YES_OPTION) return;
 
            long idToDelete = selectedCompanyId;
            if (runMutation("Company deleted successfully.",
                    () -> dataService.deleteCompany(idToDelete))) {
                clearCompanyForm();
            }
        }
 
        // ── Form helpers ───────────────────────────────────────────────────
 
        private CompanyForm buildForm() {
            return new CompanyForm(
                    text(companyNameField),
                    text(locationField),
                    optionalText(branchField),
                    text(roleField),
                    parseDouble(packageField, "Package"),
                    parseDouble(minCgpaField, "Minimum CGPA"),
                    parseInt(maxBacklogsField, "Max backlogs"),
                    Objects.requireNonNull(genderField.getSelectedItem()).toString(),
                    Objects.requireNonNull(statusField.getSelectedItem()).toString()
            );
        }
 
        private void loadSelectedCompanyIntoForm() {
            int selectedRow = table.getSelectedRow();
            if (selectedRow < 0 || snapshot == null) return;
 
            int modelRow  = table.convertRowIndexToModel(selectedRow);
            long companyId = Long.parseLong(model.getValueAt(modelRow, 0).toString());
 
            Company company = snapshot.companies().stream()
                    .filter(c -> c.id() == companyId)
                    .findFirst().orElse(null);
            if (company == null) return;
 
            selectedCompanyId = company.id();
            companyNameField.setText(company.companyName());
            locationField.setText(company.location());
            branchField.setText(company.branch());
            roleField.setText(company.jobRole());
            packageField.setText(formatDecimal(company.packageLpa()));
            minCgpaField.setText(formatDecimal(company.minCgpa()));
            maxBacklogsField.setText(String.valueOf(company.maxBacklogs()));
            genderField.setSelectedItem(company.allowedGender());
            statusField.setSelectedItem(company.status());
            modeLabel.setText("Edit mode: " + company.companyName());
        }
 
        private void clearCompanyForm() {
            selectedCompanyId = null;
            companyNameField.setText("");
            locationField.setText("");
            branchField.setText("");
            roleField.setText("");
            packageField.setText("");
            minCgpaField.setText("");
            maxBacklogsField.setText("0");
            genderField.setSelectedIndex(0);
            statusField.setSelectedIndex(0);
            modeLabel.setText("Create mode");
            table.clearSelection();
        }
    }
 
 
// ── PASTE THIS BLOCK 2: replaces DrivesPanel ───────────────────────────────
 
    private class DrivesPanel extends JPanel implements SnapshotConsumer {
        private final DefaultTableModel model = createModel(
                "ID", "Title", "Company", "Date", "Mode", "Venue", "Duration", "Status");
        private final JTable table = createTable(model);
        private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        private final JTextField searchField = new JTextField(18);
        private final JComboBox<String> statusFilter = new JComboBox<>(
                new String[]{"All", "OPEN", "SCHEDULED", "ACTIVE", "CLOSED"});
 
        // Form fields
        private final JLabel              modeLabel    = createCaption("Create mode");
        private final JComboBox<IdLabelItem> companyField = new JComboBox<>();
        private final JTextField          titleField   = new JTextField();
        private final JTextField          dateField    = new JTextField(
                LocalDate.now().plusDays(7).toString());
        private final JTextField          durationField = new JTextField("1");
        private final JComboBox<String>   modeField    = new JComboBox<>(
                new String[]{"On Campus", "Hybrid", "Online"});
        private final JTextField          venueField   = new JTextField();
        private final JComboBox<String>   statusField  = new JComboBox<>(
                new String[]{"OPEN", "SCHEDULED", "ACTIVE", "CLOSED"});
        private final JTextArea           rulesPreview = new JTextArea();
 
        private Long selectedDriveId;
 
        private DrivesPanel() {
            setOpaque(false);
            setLayout(new BorderLayout(0, 14));
 
            UiTheme.styleField(searchField);
            UiTheme.styleCombo(statusFilter);
            configureTableFilter(sorter, searchField, statusFilter, 7);
            table.setRowSorter(sorter);
 
            // Load selected row into form when user clicks a table row
            table.getSelectionModel().addListSelectionListener(event -> {
                if (!event.getValueIsAdjusting()) {
                    loadSelectedDriveIntoForm();
                }
            });
 
            JPanel formCard = buildFormCard("Create / Edit Placement Drive",
                    "Schedule a drive and connect it to a registered company.");
            JPanel fields = createFieldGrid();
            GridBagConstraints constraints = new GridBagConstraints();
            constraints.insets = new Insets(0, 0, 10, 10);
 
            List.of(titleField, dateField, durationField, venueField).forEach(UiTheme::styleField);
            UiTheme.styleCombo(companyField);
            UiTheme.styleCombo(modeField);
            UiTheme.styleCombo(statusField);
            UiTheme.styleArea(rulesPreview);
            rulesPreview.setEditable(false);
            rulesPreview.setRows(5);
            rulesPreview.setBackground(java.awt.Color.WHITE);
 
            companyField.addActionListener(event -> updateRulesPreview());
 
            addField(fields, constraints, 0, "Company",               companyField);
            addField(fields, constraints, 1, "Drive Title",           titleField);
            addField(fields, constraints, 2, "Drive Date (YYYY-MM-DD)", dateField);
            addField(fields, constraints, 3, "Duration (Days)",       durationField);
            addField(fields, constraints, 4, "Mode",                  modeField);
            addField(fields, constraints, 5, "Venue",                 venueField);
            addField(fields, constraints, 6, "Status",                statusField);
 
            JButton saveButton   = new JButton("Create Drive");
            JButton updateButton = new JButton("Update Selected");
            JButton deleteButton = new JButton("Delete Selected");
            JButton clearButton  = new JButton("Clear");
 
            UiTheme.stylePrimaryButton(saveButton);
            UiTheme.styleSecondaryButton(updateButton);
            UiTheme.styleSecondaryButton(deleteButton);
            UiTheme.styleSecondaryButton(clearButton);
 
            saveButton.addActionListener(event   -> saveDrive());
            updateButton.addActionListener(event -> updateDrive());
            deleteButton.addActionListener(event -> deleteDrive());
            clearButton.addActionListener(event  -> clearDriveForm());
 
            JPanel bottom = new JPanel(new BorderLayout(0, 10));
            bottom.setOpaque(false);
            bottom.add(createCaption("Selected company eligibility rules"), BorderLayout.NORTH);
            bottom.add(createScrollPane(rulesPreview), BorderLayout.CENTER);
 
            JPanel actionFooter = new JPanel(new BorderLayout(0, 8));
            actionFooter.setOpaque(false);
            actionFooter.add(modeLabel, BorderLayout.NORTH);
            actionFooter.add(createToolbar(saveButton, updateButton, deleteButton, clearButton),
                    BorderLayout.SOUTH);
            bottom.add(actionFooter, BorderLayout.SOUTH);
 
            formCard.add(fields, BorderLayout.CENTER);
            formCard.add(bottom, BorderLayout.SOUTH);
 
            JPanel tableCard = buildFormCard("Drive Calendar",
                    "Monitor every placement drive and its current status.");
            JButton exportButton  = new JButton("Export CSV");
            JButton refreshButton = new JButton("Refresh");
            UiTheme.styleSecondaryButton(exportButton);
            UiTheme.styleSecondaryButton(refreshButton);
            exportButton.addActionListener(event  -> exportTable(table, "drives.csv"));
            refreshButton.addActionListener(event -> refreshSnapshot(true, "Drive data refreshed."));
 
            tableCard.add(createToolbar(
                    createCaption("Search"), searchField,
                    createCaption("Status"), statusFilter,
                    refreshButton, exportButton), BorderLayout.NORTH);
            tableCard.add(createScrollPane(table), BorderLayout.CENTER);
 
            JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formCard, tableCard);
            splitPane.setResizeWeight(0.36);
            splitPane.setBorder(null);
            add(splitPane, BorderLayout.CENTER);
        }
 
        @Override
        public void accept(PlacementSnapshot snapshot) {
            IdLabelItem previous = (IdLabelItem) companyField.getSelectedItem();
            companyField.removeAllItems();
            snapshot.companies().forEach(company -> companyField.addItem(
                    new IdLabelItem(company.id(), company.companyName() + " - " + company.jobRole())));
            restoreSelection(companyField, previous);
 
            model.setRowCount(0);
            snapshot.drives().forEach(drive -> model.addRow(new Object[]{
                    drive.id(),
                    drive.title(),
                    drive.companyName(),
                    drive.driveDate(),
                    drive.mode(),
                    drive.venue(),
                    drive.durationDays(),
                    drive.status()
            }));
            updateRulesPreview();
        }
 
        // ── Actions ────────────────────────────────────────────────────────
 
        private void saveDrive() {
            IdLabelItem selectedCompany = (IdLabelItem) companyField.getSelectedItem();
            if (selectedCompany == null) {
                JOptionPane.showMessageDialog(this, "Register a company first.", "CPMS",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (runMutation("Placement drive created successfully.",
                    () -> dataService.createDrive(buildForm(selectedCompany.id())))) {
                clearDriveForm();
            }
        }
 
        private void updateDrive() {
            if (selectedDriveId == null) {
                JOptionPane.showMessageDialog(this,
                        "Select a drive row first to update it.", "CPMS",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            IdLabelItem selectedCompany = (IdLabelItem) companyField.getSelectedItem();
            if (selectedCompany == null) {
                JOptionPane.showMessageDialog(this, "Select a valid company.", "CPMS",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            long idToUpdate = selectedDriveId;
            if (runMutation("Placement drive updated successfully.",
                    () -> dataService.updateDrive(idToUpdate, buildForm(selectedCompany.id())))) {
                clearDriveForm();
            }
        }
 
        private void deleteDrive() {
            if (selectedDriveId == null) {
                JOptionPane.showMessageDialog(this,
                        "Select a drive row first to delete it.", "CPMS",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete this drive? All linked applications will also be removed.",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm != JOptionPane.YES_OPTION) return;
 
            long idToDelete = selectedDriveId;
            if (runMutation("Placement drive deleted successfully.",
                    () -> dataService.deleteDrive(idToDelete))) {
                clearDriveForm();
            }
        }
 
        // ── Form helpers ───────────────────────────────────────────────────
 
        private DriveForm buildForm(long companyId) {
            return new DriveForm(
                    companyId,
                    text(titleField),
                    LocalDate.parse(text(dateField)),
                    parseInt(durationField, "Duration"),
                    Objects.requireNonNull(modeField.getSelectedItem()).toString(),
                    text(venueField),
                    Objects.requireNonNull(statusField.getSelectedItem()).toString()
            );
        }
 
        private void loadSelectedDriveIntoForm() {
            int selectedRow = table.getSelectedRow();
            if (selectedRow < 0 || snapshot == null) return;
 
            int modelRow = table.convertRowIndexToModel(selectedRow);
            long driveId = Long.parseLong(model.getValueAt(modelRow, 0).toString());
 
            PlacementDrive drive = snapshot.drives().stream()
                    .filter(d -> d.id() == driveId)
                    .findFirst().orElse(null);
            if (drive == null) return;
 
            selectedDriveId = drive.id();
            selectComboItem(companyField, drive.companyId());
            titleField.setText(drive.title());
            dateField.setText(drive.driveDate());
            durationField.setText(String.valueOf(drive.durationDays()));
            modeField.setSelectedItem(drive.mode());
            venueField.setText(drive.venue());
            statusField.setSelectedItem(drive.status());
            modeLabel.setText("Edit mode: " + drive.title());
            updateRulesPreview();
        }
 
        private void updateRulesPreview() {
            if (snapshot == null || companyField.getSelectedItem() == null) {
                rulesPreview.setText("Select a company to view its eligibility rules.");
                return;
            }
            IdLabelItem selected = (IdLabelItem) companyField.getSelectedItem();
            Company company = snapshot.companies().stream()
                    .filter(c -> c.id() == selected.id())
                    .findFirst().orElse(null);
            if (company == null) {
                rulesPreview.setText("Company details unavailable.");
                return;
            }
 
            // Also show DB function result for eligible count if a drive is selected
            String eligibleLine = "";
            if (selectedDriveId != null) {
                try {
                    int count = dataService.fetchEligibleCountFromDb(selectedDriveId);
                    eligibleLine = "Eligible students (DB fn): " + count + "\n";
                } catch (Exception ignored) {
                    // Non-critical — don't crash the panel if function fails
                }
            }
 
            rulesPreview.setText("""
                    Recruiter: %s
                    Role: %s
                    Package: %s LPA
                    Minimum CGPA: %s
                    Maximum Backlogs: %d
                    Allowed Gender: %s
                    Current Status: %s
                    %s""".formatted(
                    company.companyName(),
                    company.jobRole(),
                    formatDecimal(company.packageLpa()),
                    formatDecimal(company.minCgpa()),
                    company.maxBacklogs(),
                    company.allowedGender(),
                    company.status(),
                    eligibleLine
            ));
        }
 
        private void clearDriveForm() {
            selectedDriveId = null;
            titleField.setText("");
            dateField.setText(LocalDate.now().plusDays(7).toString());
            durationField.setText("1");
            modeField.setSelectedIndex(0);
            venueField.setText("");
            statusField.setSelectedIndex(0);
            modeLabel.setText("Create mode");
            table.clearSelection();
            updateRulesPreview();
        }
    }
    private PlacementSnapshot snapshot;

    public PlacementManagementFrame(PlacementDataService dataService) {
        this.dataService = dataService;

        setTitle("College Placement Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1320, 860));
        setLocationRelativeTo(null);

        headerTitle.setFont(UiTheme.TITLE_FONT);
        headerTitle.setForeground(UiTheme.TEXT_PRIMARY);
        headerSubtitle.setFont(UiTheme.BODY_FONT);
        headerSubtitle.setForeground(UiTheme.TEXT_MUTED);

        setContentPane(buildRootPanel());
        switchSection("dashboard", "Placement Dashboard", "Pure Java Swing frontend with MySQL-backed placement workflows.");
        refreshSnapshot(false, null);
    }

    private JPanel buildRootPanel() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.APP_BG);
        root.add(buildSidebar(), BorderLayout.WEST);

        JPanel rightSide = new JPanel(new BorderLayout(0, 16));
        rightSide.setBackground(UiTheme.APP_BG);
        rightSide.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        rightSide.add(buildHeader(), BorderLayout.NORTH);
        rightSide.add(buildContent(), BorderLayout.CENTER);
        root.add(rightSide, BorderLayout.CENTER);
        return root;
    }

    private Component buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UiTheme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(22, 18, 22, 18));

        JLabel appTitle = new JLabel("<html><div style='font-size:18px'>College Placement</div><div style='font-size:26px'><b>Control Room</b></div></html>");
        appTitle.setForeground(Color.WHITE);
        appTitle.setFont(UiTheme.SUBTITLE_FONT);
        sidebar.add(appTitle);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));

        JLabel caption = new JLabel("Pure Java desktop app");
        caption.setForeground(new Color(211, 222, 228));
        caption.setFont(UiTheme.SMALL_FONT);
        sidebar.add(caption);
        sidebar.add(Box.createRigidArea(new Dimension(0, 24)));

        sidebar.add(createNavButton("dashboard", "Dashboard", "Live placement snapshot"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(createNavButton("students", "Students", "Profiles and academic details"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(createNavButton("companies", "Companies", "Recruiters and eligibility rules"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(createNavButton("drives", "Placement Drives", "Schedule and manage drives"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        sidebar.add(createNavButton("applications", "Applications", "Track status and rounds"));

        sidebar.add(Box.createVerticalGlue());

        JButton refreshButton = new JButton("Refresh Entire Workspace");
        UiTheme.styleSecondaryButton(refreshButton);
        refreshButton.addActionListener(event -> refreshSnapshot(true, "All modules refreshed."));
        sidebar.add(refreshButton);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));

        JTextArea footer = new JTextArea("Swing UI only\nMySQL + JDBC backend\nLocal seed data enabled");
        footer.setEditable(false);
        footer.setOpaque(false);
        footer.setForeground(new Color(215, 225, 230));
        footer.setFont(UiTheme.SMALL_FONT);
        footer.setBorder(null);
        sidebar.add(footer);

        return sidebar;
    }

    private JButton createNavButton(String key, String title, String subtitle) {
        JButton button = new JButton("<html><div style='font-size:14px'><b>" + title + "</b></div><div style='font-size:11px'>" + subtitle + "</div></html>");
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBackground(UiTheme.SIDEBAR_BG);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(52, 75, 91)),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(event -> switchSection(key, title, subtitle));
        navigationButtons.put(key, button);
        return button;
    }

    private Component buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiTheme.PANEL_BG);
        header.setBorder(UiTheme.cardBorder());

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(headerTitle);
        textPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        textPanel.add(headerSubtitle);

        JButton quickRefresh = new JButton("Reload Data");
        UiTheme.stylePrimaryButton(quickRefresh);
        quickRefresh.addActionListener(event -> refreshSnapshot(true, "Data reloaded from MySQL."));

        header.add(textPanel, BorderLayout.CENTER);
        header.add(quickRefresh, BorderLayout.EAST);
        return header;
    }

    private Component buildContent() {
        contentPanel.setOpaque(false);
        registerSection("dashboard", new DashboardPanel());
        registerSection("students", new StudentsPanel());
        registerSection("companies", new CompaniesPanel());
        registerSection("drives", new DrivesPanel());
        registerSection("applications", new ApplicationsPanel());
        return contentPanel;
    }

    private void registerSection(String key, SnapshotConsumer consumer) {
        contentPanel.add((Component) consumer, key);
        snapshotConsumers.put(key, consumer);
    }

    private void switchSection(String key, String title, String subtitle) {
        contentLayout.show(contentPanel, key);
        headerTitle.setText(title);
        headerSubtitle.setText(subtitle);

        for (Map.Entry<String, JButton> entry : navigationButtons.entrySet()) {
            JButton button = entry.getValue();
            boolean active = Objects.equals(entry.getKey(), key);
            button.setBackground(active ? UiTheme.SIDEBAR_ACCENT : UiTheme.SIDEBAR_BG);
            button.setForeground(active ? UiTheme.TEXT_PRIMARY : Color.WHITE);
        }
    }

    private void refreshSnapshot(boolean showMessage, String message) {
        setBusy(true);
        try {
            snapshot = dataService.loadSnapshot();
            snapshotConsumers.values().forEach(consumer -> consumer.accept(snapshot));
            if (showMessage && message != null) {
                JOptionPane.showMessageDialog(this, message, "CPMS", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception exception) {
            showError(exception);
        } finally {
            setBusy(false);
        }
    }

    private boolean runMutation(String successMessage, DangerousAction action) {
        setBusy(true);
        try {
            action.run();
            snapshot = dataService.loadSnapshot();
            snapshotConsumers.values().forEach(consumer -> consumer.accept(snapshot));
            JOptionPane.showMessageDialog(this, successMessage, "CPMS", JOptionPane.INFORMATION_MESSAGE);
            return true;
        } catch (Exception exception) {
            showError(exception);
            return false;
        } finally {
            setBusy(false);
        }
    }

    private void setBusy(boolean busy) {
        setCursor(busy ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
    }

    private void showError(Exception exception) {
        String title = "Something went wrong";
        if (exception instanceof ValidationException) {
            title = "Validation Error";
        } else if (exception instanceof DuplicateRecordException) {
            title = "Duplicate Record";
        } else if (exception instanceof EligibilityException) {
            title = "Eligibility Check Failed";
        } else if (exception instanceof NotFoundException) {
            title = "Record Not Found";
        } else if (exception instanceof DataAccessException) {
            title = "Database Error";
        }

        JOptionPane.showMessageDialog(
                this,
                exception.getMessage() == null ? exception.toString() : exception.getMessage(),
                title,
                JOptionPane.ERROR_MESSAGE
        );
    }

    private JPanel buildFormCard(String title, String subtitle) {
        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(UiTheme.PANEL_BG);
        card.setBorder(UiTheme.cardBorder());

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UiTheme.SUBTITLE_FONT);
        titleLabel.setForeground(UiTheme.TEXT_PRIMARY);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(UiTheme.BODY_FONT);
        subtitleLabel.setForeground(UiTheme.TEXT_MUTED);

        header.add(titleLabel);
        header.add(Box.createRigidArea(new Dimension(0, 4)));
        header.add(subtitleLabel);
        card.add(header, BorderLayout.NORTH);
        return card;
    }

    private JLabel createCaption(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UiTheme.SMALL_FONT);
        label.setForeground(UiTheme.TEXT_MUTED);
        return label;
    }

    private JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        table.setRowHeight(28);
        table.setFont(UiTheme.BODY_FONT);
        table.setForeground(UiTheme.TEXT_PRIMARY);
        table.setGridColor(UiTheme.GRID);
        table.setSelectionBackground(new Color(221, 231, 235));
        table.setSelectionForeground(UiTheme.TEXT_PRIMARY);

        JTableHeader header = table.getTableHeader();
        header.setFont(UiTheme.SMALL_FONT.deriveFont(Font.BOLD));
        header.setBackground(new Color(232, 224, 214));
        header.setForeground(UiTheme.TEXT_PRIMARY);
        return table;
    }

    private JScrollPane createScrollPane(Component component) {
        JScrollPane pane = new JScrollPane(component);
        pane.getViewport().setBackground(Color.WHITE);
        pane.setBorder(BorderFactory.createLineBorder(new Color(222, 214, 202)));
        return pane;
    }

    private JPanel createToolbar(JComponent... components) {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setOpaque(false);
        for (JComponent component : components) {
            toolbar.add(component);
        }
        return toolbar;
    }

    private void configureTableFilter(TableRowSorter<DefaultTableModel> sorter, JTextField searchField, JComboBox<String> filterBox, int filterColumn) {
        Runnable refreshFilter = () -> {
            List<RowFilter<Object, Object>> filters = new ArrayList<>();
            String searchText = searchField.getText().trim();
            if (!searchText.isEmpty()) {
                filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(searchText)));
            }
            if (filterBox != null && filterBox.getSelectedIndex() > 0) {
                String selected = Objects.requireNonNull(filterBox.getSelectedItem()).toString();
                filters.add(RowFilter.regexFilter("^" + Pattern.quote(selected) + "$", filterColumn));
            }
            sorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
        };

        searchField.getDocument().addDocumentListener((SimpleDocumentListener) event -> refreshFilter.run());
        if (filterBox != null) {
            filterBox.addActionListener(event -> refreshFilter.run());
        }
    }

    private JPanel createFieldGrid() {
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        return grid;
    }

    private void addField(JPanel panel, GridBagConstraints constraints, int row, String labelText, JComponent field) {
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.weightx = 0;
        constraints.fill = GridBagConstraints.NONE;
        constraints.anchor = GridBagConstraints.WEST;

        JLabel label = new JLabel(labelText);
        label.setFont(UiTheme.BODY_FONT);
        label.setForeground(UiTheme.TEXT_PRIMARY);
        panel.add(label, constraints);

        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, constraints);
    }

    private static DefaultTableModel createModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void restoreSelection(JComboBox<IdLabelItem> comboBox, IdLabelItem previous) {
        if (previous == null) {
            if (comboBox.getItemCount() > 0) {
                comboBox.setSelectedIndex(0);
            }
            return;
        }

        for (int index = 0; index < comboBox.getItemCount(); index++) {
            IdLabelItem item = comboBox.getItemAt(index);
            if (item.id() == previous.id()) {
                comboBox.setSelectedIndex(index);
                return;
            }
        }

        if (comboBox.getItemCount() > 0) {
            comboBox.setSelectedIndex(0);
        }
    }

    private void selectComboItem(JComboBox<IdLabelItem> comboBox, long id) {
        for (int index = 0; index < comboBox.getItemCount(); index++) {
            if (comboBox.getItemAt(index).id() == id) {
                comboBox.setSelectedIndex(index);
                return;
            }
        }
    }

    private void exportTable(JTable table, String defaultFileName) {
        try {
            CsvExporter.exportTable(this, table, defaultFileName);
        } catch (Exception exception) {
            showError(exception);
        }
    }

    private static String text(JTextField field) {
        String value = field.getText().trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Please fill in all required fields.");
        }
        return value;
    }

    private static String optionalText(JTextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private static double parseDouble(JTextField field, String label) {
        try {
            return Double.parseDouble(text(field));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Invalid value for " + label + ".");
        }
    }

    private static int parseInt(JTextField field, String label) {
        try {
            return Integer.parseInt(text(field));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Invalid value for " + label + ".");
        }
    }

    private static String formatDecimal(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    @FunctionalInterface
    private interface DangerousAction {
        void run() throws Exception;
    }

    private interface SnapshotConsumer {
        void accept(PlacementSnapshot snapshot);
    }

    private record IdLabelItem(long id, String label) {
        @Override
        public String toString() {
            return label;
        }
    }

    private static class StatCard extends JPanel {
        private final JLabel valueLabel = new JLabel("0");

        private StatCard(String title, Color color) {
            setBackground(color);
            setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(UiTheme.SMALL_FONT.deriveFont(Font.BOLD));
            titleLabel.setForeground(new Color(250, 248, 244));

            valueLabel.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 30));
            valueLabel.setForeground(Color.WHITE);

            add(titleLabel);
            add(Box.createRigidArea(new Dimension(0, 14)));
            add(valueLabel);
        }

        private void setValue(String value) {
            valueLabel.setText(value);
        }
    }

    private class DashboardPanel extends JPanel implements SnapshotConsumer {
        private final StatCard studentsCard = new StatCard("Students", UiTheme.CARD_BLUE);
        private final StatCard companiesCard = new StatCard("Companies", UiTheme.CARD_TERRACOTTA);
        private final StatCard drivesCard = new StatCard("Active Drives", UiTheme.CARD_GOLD);
        private final StatCard applicationsCard = new StatCard("Applications", UiTheme.CARD_GREEN);
        private final StatCard placedCard = new StatCard("Placed", UiTheme.SIDEBAR_BG);
        private final JTextArea insightArea = new JTextArea();
        private final JComboBox<IdLabelItem> driveSelector = new JComboBox<>();
        private final JLabel eligibilityHeadline = new JLabel("Choose a drive to inspect eligible students.");
        private final JList<String> eligibilityList = new JList<>();
        private final DefaultTableModel recentApplicationsModel = createModel("Student", "Company", "Drive", "Status", "Round");

        private DashboardPanel() {
            setOpaque(false);
            setLayout(new BorderLayout(0, 14));

            JPanel cards = new JPanel(new GridLayout(1, 5, 12, 12));
            cards.setOpaque(false);
            cards.add(studentsCard);
            cards.add(companiesCard);
            cards.add(drivesCard);
            cards.add(applicationsCard);
            cards.add(placedCard);

            UiTheme.styleArea(insightArea);
            insightArea.setEditable(false);
            insightArea.setRows(8);
            insightArea.setBackground(Color.WHITE);

            JPanel insightCard = buildFormCard("Operational Insight", "Auto-generated summary from current database records.");
            insightCard.add(createScrollPane(insightArea), BorderLayout.CENTER);

            JPanel eligibilityCard = buildFormCard("Drive Eligibility Explorer", "Preview who qualifies before recording an application.");
            UiTheme.styleCombo(driveSelector);
            driveSelector.addActionListener(event -> updateEligibilityPreview());
            eligibilityHeadline.setFont(UiTheme.BODY_FONT);
            eligibilityHeadline.setForeground(UiTheme.TEXT_MUTED);
            eligibilityList.setFont(UiTheme.BODY_FONT);
            eligibilityCard.add(createToolbar(new JLabel("Drive:"), driveSelector), BorderLayout.NORTH);

            JPanel eligibilityBody = new JPanel(new BorderLayout(0, 10));
            eligibilityBody.setOpaque(false);
            eligibilityBody.add(eligibilityHeadline, BorderLayout.NORTH);
            eligibilityBody.add(createScrollPane(eligibilityList), BorderLayout.CENTER);
            eligibilityCard.add(eligibilityBody, BorderLayout.CENTER);

            JTable recentApplicationsTable = createTable(recentApplicationsModel);
            JPanel recentCard = buildFormCard("Recent Applications", "Latest application activity flowing through the placement pipeline.");
            recentCard.add(createScrollPane(recentApplicationsTable), BorderLayout.CENTER);

            JSplitPane topSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, insightCard, eligibilityCard);
            topSplit.setResizeWeight(0.5);
            topSplit.setBorder(null);
            topSplit.setOpaque(false);

            JSplitPane verticalSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topSplit, recentCard);
            verticalSplit.setResizeWeight(0.55);
            verticalSplit.setBorder(null);
            verticalSplit.setOpaque(false);

            add(cards, BorderLayout.NORTH);
            add(verticalSplit, BorderLayout.CENTER);
        }

        @Override
        public void accept(PlacementSnapshot snapshot) {
            studentsCard.setValue(String.valueOf(snapshot.summary().totalStudents()));
            companiesCard.setValue(String.valueOf(snapshot.summary().totalCompanies()));
            drivesCard.setValue(String.valueOf(snapshot.summary().activeDrives()));
            applicationsCard.setValue(String.valueOf(snapshot.summary().totalApplications()));
            placedCard.setValue(String.valueOf(snapshot.summary().placedStudents()));

            insightArea.setText(dataService.buildOperationalSummary(snapshot));

            IdLabelItem previous = (IdLabelItem) driveSelector.getSelectedItem();
            driveSelector.removeAllItems();
            snapshot.drives().forEach(drive -> driveSelector.addItem(new IdLabelItem(drive.id(), drive.title() + " - " + drive.companyName())));
            restoreSelection(driveSelector, previous);

            recentApplicationsModel.setRowCount(0);
            snapshot.applications().stream().limit(10).forEach(application -> recentApplicationsModel.addRow(new Object[]{
                    application.studentName(),
                    application.companyName(),
                    application.driveTitle(),
                    application.status(),
                    application.interviewRound()
            }));

            updateEligibilityPreview();
        }

        private void updateEligibilityPreview() {
            if (snapshot == null || driveSelector.getItemCount() == 0 || driveSelector.getSelectedItem() == null) {
                eligibilityHeadline.setText("Choose a drive to inspect eligible students.");
                eligibilityList.setListData(new String[]{"No drive selected."});
                return;
            }

            IdLabelItem selectedDrive = (IdLabelItem) driveSelector.getSelectedItem();
            try {
                List<StudentEligibility> preview = dataService.buildEligibilityPreview(snapshot, selectedDrive.id());
                long eligibleCount = preview.stream().filter(StudentEligibility::eligible).count();

                eligibilityHeadline.setText(eligibleCount + " eligible out of " + preview.size() + " students for this drive.");
                eligibilityList.setListData(preview.stream()
                        .map(item -> (item.eligible() ? "Eligible" : "Blocked") + " - " + item.student().fullName() + " | " + item.message())
                        .toArray(String[]::new));
            } catch (Exception exception) {
                eligibilityHeadline.setText("Unable to load eligibility preview.");
                eligibilityList.setListData(new String[]{exception.getMessage()});
            }
        }
    }

    private class StudentsPanel extends JPanel implements SnapshotConsumer {
        private final DefaultTableModel model = createModel("ID", "Registration", "Name", "Department", "CGPA", "Backlogs", "Status", "Skills");
        private final JTable table = createTable(model);
        private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        private final JTextField searchField = new JTextField(18);
        private final JComboBox<String> statusFilter = new JComboBox<>(new String[]{"All", "AVAILABLE", "IN PROCESS", "PLACED"});
        private final JLabel modeLabel = createCaption("Create mode");
        private final JTextField registrationField = new JTextField();
        private final JTextField nameField = new JTextField();
        private final JTextField emailField = new JTextField();
        private final JTextField phoneField = new JTextField();
        private final JTextField departmentField = new JTextField("Computer Science");
        private final JTextField cgpaField = new JTextField();
        private final JTextField backlogField = new JTextField("0");
        private final JComboBox<String> genderField = new JComboBox<>(new String[]{"Any", "Female", "Male"});
        private final JTextField skillsField = new JTextField();
        private final JTextField resumeField = new JTextField();
        private Long selectedStudentId;

        private StudentsPanel() {
            setOpaque(false);
            setLayout(new BorderLayout(0, 14));

            UiTheme.styleField(searchField);
            UiTheme.styleCombo(statusFilter);
            configureTableFilter(sorter, searchField, statusFilter, 6);
            table.setRowSorter(sorter);
            table.getSelectionModel().addListSelectionListener(event -> {
                if (!event.getValueIsAdjusting()) {
                    loadSelectedStudentIntoForm();
                }
            });

            JPanel formCard = buildFormCard("Add Student", "Create student profiles with academic details and resume links.");
            JPanel fields = createFieldGrid();
            GridBagConstraints constraints = new GridBagConstraints();
            constraints.insets = new Insets(0, 0, 10, 10);

            List<JTextField> textFields = List.of(
                    registrationField, nameField, emailField, phoneField,
                    departmentField, cgpaField, backlogField, skillsField, resumeField
            );
            textFields.forEach(UiTheme::styleField);
            UiTheme.styleCombo(genderField);

            addField(fields, constraints, 0, "Registration No", registrationField);
            addField(fields, constraints, 1, "Full Name", nameField);
            addField(fields, constraints, 2, "Email", emailField);
            addField(fields, constraints, 3, "Phone", phoneField);
            addField(fields, constraints, 4, "Department", departmentField);
            addField(fields, constraints, 5, "CGPA", cgpaField);
            addField(fields, constraints, 6, "Backlogs", backlogField);
            addField(fields, constraints, 7, "Gender", genderField);
            addField(fields, constraints, 8, "Skills", skillsField);
            addField(fields, constraints, 9, "Resume URL", resumeField);

            JButton saveButton = new JButton("Save Student");
            UiTheme.stylePrimaryButton(saveButton);
            saveButton.addActionListener(event -> saveStudent());

            JButton updateButton = new JButton("Update Selected");
            UiTheme.styleSecondaryButton(updateButton);
            updateButton.addActionListener(event -> updateStudent());

            JButton deleteButton = new JButton("Delete Selected");
            UiTheme.styleSecondaryButton(deleteButton);
            deleteButton.addActionListener(event -> deleteStudent());

            JButton clearButton = new JButton("Clear");
            UiTheme.styleSecondaryButton(clearButton);
            clearButton.addActionListener(event -> clearStudentForm());

            JPanel actions = createToolbar(saveButton, updateButton, deleteButton, clearButton);
            formCard.add(fields, BorderLayout.CENTER);
            JPanel footer = new JPanel(new BorderLayout(0, 8));
            footer.setOpaque(false);
            footer.add(modeLabel, BorderLayout.NORTH);
            footer.add(actions, BorderLayout.SOUTH);
            formCard.add(footer, BorderLayout.SOUTH);

            JPanel tableCard = buildFormCard("Student Registry", "Search, filter, refresh, and export student records.");
            JButton exportButton = new JButton("Export CSV");
            UiTheme.styleSecondaryButton(exportButton);
            exportButton.addActionListener(event -> exportTable(table, "students.csv"));

            JButton refreshButton = new JButton("Refresh");
            UiTheme.styleSecondaryButton(refreshButton);
            refreshButton.addActionListener(event -> refreshSnapshot(true, "Student data refreshed."));

            tableCard.add(createToolbar(createCaption("Search"), searchField, createCaption("Status"), statusFilter, refreshButton, exportButton), BorderLayout.NORTH);
            tableCard.add(createScrollPane(table), BorderLayout.CENTER);

            JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formCard, tableCard);
            splitPane.setResizeWeight(0.34);
            splitPane.setBorder(null);
            add(splitPane, BorderLayout.CENTER);
        }

        @Override
        public void accept(PlacementSnapshot snapshot) {
            model.setRowCount(0);
            snapshot.students().forEach(student -> model.addRow(new Object[]{
                    student.id(),
                    student.registrationNo(),
                    student.fullName(),
                    student.department(),
                    formatDecimal(student.cgpa()),
                    student.backlogs(),
                    student.placementStatus(),
                    student.skills()
            }));
        }

        private void saveStudent() {
            if (runMutation("Student saved successfully.", () -> dataService.createStudent(new StudentForm(
                    text(registrationField),
                    text(nameField),
                    text(emailField),
                    text(phoneField),
                    text(departmentField),
                    parseDouble(cgpaField, "CGPA"),
                    parseInt(backlogField, "Backlogs"),
                    Objects.requireNonNull(genderField.getSelectedItem()).toString(),
                    text(skillsField),
                    optionalText(resumeField)
            )))) {
                clearStudentForm();
            }
        }

        private void updateStudent() {
            if (selectedStudentId == null) {
                JOptionPane.showMessageDialog(this, "Select a student row first to update it.", "CPMS", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (runMutation("Student updated successfully.", () -> dataService.updateStudent(selectedStudentId, new StudentForm(
                    text(registrationField),
                    text(nameField),
                    text(emailField),
                    text(phoneField),
                    text(departmentField),
                    parseDouble(cgpaField, "CGPA"),
                    parseInt(backlogField, "Backlogs"),
                    Objects.requireNonNull(genderField.getSelectedItem()).toString(),
                    text(skillsField),
                    optionalText(resumeField)
            )))) {
                clearStudentForm();
            }
        }

        private void deleteStudent() {
            if (selectedStudentId == null) {
                JOptionPane.showMessageDialog(this, "Select a student row first to delete it.", "CPMS", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirmation = JOptionPane.showConfirmDialog(
                    this,
                    "Delete this student? Related application records will also be removed.",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (confirmation != JOptionPane.YES_OPTION) {
                return;
            }

            if (runMutation("Student deleted successfully.", () -> dataService.deleteStudent(selectedStudentId))) {
                clearStudentForm();
            }
        }

        private void loadSelectedStudentIntoForm() {
            int selectedRow = table.getSelectedRow();
            if (selectedRow < 0 || snapshot == null) {
                return;
            }

            int modelRow = table.convertRowIndexToModel(selectedRow);
            long studentId = Long.parseLong(model.getValueAt(modelRow, 0).toString());
            Student student = snapshot.students().stream()
                    .filter(item -> item.id() == studentId)
                    .findFirst()
                    .orElse(null);
            if (student == null) {
                return;
            }

            selectedStudentId = student.id();
            registrationField.setText(student.registrationNo());
            nameField.setText(student.fullName());
            emailField.setText(student.email());
            phoneField.setText(student.phone());
            departmentField.setText(student.department());
            cgpaField.setText(formatDecimal(student.cgpa()));
            backlogField.setText(String.valueOf(student.backlogs()));
            genderField.setSelectedItem(student.gender());
            skillsField.setText(student.skills());
            resumeField.setText(student.resumeUrl());
            modeLabel.setText("Edit mode: " + student.fullName());
        }

        private void clearStudentForm() {
            selectedStudentId = null;
            registrationField.setText("");
            nameField.setText("");
            emailField.setText("");
            phoneField.setText("");
            departmentField.setText("Computer Science");
            cgpaField.setText("");
            backlogField.setText("0");
            genderField.setSelectedIndex(0);
            skillsField.setText("");
            resumeField.setText("");
            modeLabel.setText("Create mode");
            table.clearSelection();
        }
    }

    private class CompaniesPanel extends JPanel implements SnapshotConsumer {
        private final DefaultTableModel model = createModel("ID", "Company", "Role", "Location", "Package", "Min CGPA", "Backlogs", "Status");
        private final JTable table = createTable(model);
        private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        private final JTextField searchField = new JTextField(18);
        private final JComboBox<String> statusFilter = new JComboBox<>(new String[]{"All", "ACTIVE", "PAUSED", "CLOSED"});
        private final JTextField companyNameField = new JTextField();
        private final JTextField locationField = new JTextField();
        private final JTextField branchField = new JTextField();
        private final JTextField roleField = new JTextField();
        private final JTextField packageField = new JTextField();
        private final JTextField minCgpaField = new JTextField();
        private final JTextField maxBacklogsField = new JTextField("0");
        private final JComboBox<String> genderField = new JComboBox<>(new String[]{"Any", "Female", "Male"});
        private final JComboBox<String> statusField = new JComboBox<>(new String[]{"ACTIVE", "PAUSED", "CLOSED"});

        private CompaniesPanel() {
            setOpaque(false);
            setLayout(new BorderLayout(0, 14));

            UiTheme.styleField(searchField);
            UiTheme.styleCombo(statusFilter);
            configureTableFilter(sorter, searchField, statusFilter, 7);
            table.setRowSorter(sorter);

            JPanel formCard = buildFormCard("Register Company", "Capture recruiter details and eligibility rules in one place.");
            JPanel fields = createFieldGrid();
            GridBagConstraints constraints = new GridBagConstraints();
            constraints.insets = new Insets(0, 0, 10, 10);

            List<JTextField> textFields = List.of(
                    companyNameField, locationField, branchField, roleField,
                    packageField, minCgpaField, maxBacklogsField
            );
            textFields.forEach(UiTheme::styleField);
            UiTheme.styleCombo(genderField);
            UiTheme.styleCombo(statusField);

            addField(fields, constraints, 0, "Company Name", companyNameField);
            addField(fields, constraints, 1, "Location", locationField);
            addField(fields, constraints, 2, "Branch", branchField);
            addField(fields, constraints, 3, "Job Role", roleField);
            addField(fields, constraints, 4, "Package (LPA)", packageField);
            addField(fields, constraints, 5, "Min CGPA", minCgpaField);
            addField(fields, constraints, 6, "Max Backlogs", maxBacklogsField);
            addField(fields, constraints, 7, "Allowed Gender", genderField);
            addField(fields, constraints, 8, "Status", statusField);

            JButton saveButton = new JButton("Save Company");
            UiTheme.stylePrimaryButton(saveButton);
            saveButton.addActionListener(event -> saveCompany());

            JButton clearButton = new JButton("Clear");
            UiTheme.styleSecondaryButton(clearButton);
            clearButton.addActionListener(event -> clearCompanyForm());

            formCard.add(fields, BorderLayout.CENTER);
            formCard.add(createToolbar(saveButton, clearButton), BorderLayout.SOUTH);

            JPanel tableCard = buildFormCard("Company Directory", "Review openings, packages, and active recruiter rules.");
            JButton exportButton = new JButton("Export CSV");
            UiTheme.styleSecondaryButton(exportButton);
            exportButton.addActionListener(event -> exportTable(table, "companies.csv"));

            JButton refreshButton = new JButton("Refresh");
            UiTheme.styleSecondaryButton(refreshButton);
            refreshButton.addActionListener(event -> refreshSnapshot(true, "Company data refreshed."));

            tableCard.add(createToolbar(createCaption("Search"), searchField, createCaption("Status"), statusFilter, refreshButton, exportButton), BorderLayout.NORTH);
            tableCard.add(createScrollPane(table), BorderLayout.CENTER);

            JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formCard, tableCard);
            splitPane.setResizeWeight(0.34);
            splitPane.setBorder(null);
            add(splitPane, BorderLayout.CENTER);
        }

        @Override
        public void accept(PlacementSnapshot snapshot) {
            model.setRowCount(0);
            snapshot.companies().forEach(company -> model.addRow(new Object[]{
                    company.id(),
                    company.companyName(),
                    company.jobRole(),
                    company.location(),
                    formatDecimal(company.packageLpa()),
                    formatDecimal(company.minCgpa()),
                    company.maxBacklogs(),
                    company.status()
            }));
        }

        private void saveCompany() {
            if (runMutation("Company saved successfully.", () -> dataService.createCompany(new CompanyForm(
                    text(companyNameField),
                    text(locationField),
                    optionalText(branchField),
                    text(roleField),
                    parseDouble(packageField, "Package"),
                    parseDouble(minCgpaField, "Minimum CGPA"),
                    parseInt(maxBacklogsField, "Max backlogs"),
                    Objects.requireNonNull(genderField.getSelectedItem()).toString(),
                    Objects.requireNonNull(statusField.getSelectedItem()).toString()
            )))) {
                clearCompanyForm();
            }
        }

        private void clearCompanyForm() {
            companyNameField.setText("");
            locationField.setText("");
            branchField.setText("");
            roleField.setText("");
            packageField.setText("");
            minCgpaField.setText("");
            maxBacklogsField.setText("0");
            genderField.setSelectedIndex(0);
            statusField.setSelectedIndex(0);
        }
    }

    private class DrivesPanel extends JPanel implements SnapshotConsumer {
        private final DefaultTableModel model = createModel("ID", "Title", "Company", "Date", "Mode", "Venue", "Duration", "Status");
        private final JTable table = createTable(model);
        private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        private final JTextField searchField = new JTextField(18);
        private final JComboBox<String> statusFilter = new JComboBox<>(new String[]{"All", "OPEN", "SCHEDULED", "ACTIVE", "CLOSED"});
        private final JComboBox<IdLabelItem> companyField = new JComboBox<>();
        private final JTextField titleField = new JTextField();
        private final JTextField dateField = new JTextField(LocalDate.now().plusDays(7).toString());
        private final JTextField durationField = new JTextField("1");
        private final JComboBox<String> modeField = new JComboBox<>(new String[]{"On Campus", "Hybrid", "Online"});
        private final JTextField venueField = new JTextField();
        private final JComboBox<String> statusField = new JComboBox<>(new String[]{"OPEN", "SCHEDULED", "ACTIVE", "CLOSED"});
        private final JTextArea rulesPreview = new JTextArea();

        private DrivesPanel() {
            setOpaque(false);
            setLayout(new BorderLayout(0, 14));

            UiTheme.styleField(searchField);
            UiTheme.styleCombo(statusFilter);
            configureTableFilter(sorter, searchField, statusFilter, 7);
            table.setRowSorter(sorter);

            JPanel formCard = buildFormCard("Create Placement Drive", "Schedule a drive and connect it to a registered company.");
            JPanel fields = createFieldGrid();
            GridBagConstraints constraints = new GridBagConstraints();
            constraints.insets = new Insets(0, 0, 10, 10);

            List<JTextField> textFields = List.of(titleField, dateField, durationField, venueField);
            textFields.forEach(UiTheme::styleField);
            UiTheme.styleCombo(companyField);
            UiTheme.styleCombo(modeField);
            UiTheme.styleCombo(statusField);
            UiTheme.styleArea(rulesPreview);
            rulesPreview.setEditable(false);
            rulesPreview.setRows(5);
            rulesPreview.setBackground(Color.WHITE);

            companyField.addActionListener(event -> updateRulesPreview());

            addField(fields, constraints, 0, "Company", companyField);
            addField(fields, constraints, 1, "Drive Title", titleField);
            addField(fields, constraints, 2, "Drive Date (YYYY-MM-DD)", dateField);
            addField(fields, constraints, 3, "Duration (Days)", durationField);
            addField(fields, constraints, 4, "Mode", modeField);
            addField(fields, constraints, 5, "Venue", venueField);
            addField(fields, constraints, 6, "Status", statusField);

            JButton saveButton = new JButton("Create Drive");
            UiTheme.stylePrimaryButton(saveButton);
            saveButton.addActionListener(event -> saveDrive());

            JButton clearButton = new JButton("Clear");
            UiTheme.styleSecondaryButton(clearButton);
            clearButton.addActionListener(event -> clearDriveForm());

            JPanel bottom = new JPanel(new BorderLayout(0, 10));
            bottom.setOpaque(false);
            bottom.add(createCaption("Selected company rules preview"), BorderLayout.NORTH);
            bottom.add(createScrollPane(rulesPreview), BorderLayout.CENTER);
            bottom.add(createToolbar(saveButton, clearButton), BorderLayout.SOUTH);

            formCard.add(fields, BorderLayout.CENTER);
            formCard.add(bottom, BorderLayout.SOUTH);

            JPanel tableCard = buildFormCard("Drive Calendar", "Monitor every placement drive and its current status.");
            JButton exportButton = new JButton("Export CSV");
            UiTheme.styleSecondaryButton(exportButton);
            exportButton.addActionListener(event -> exportTable(table, "drives.csv"));

            JButton refreshButton = new JButton("Refresh");
            UiTheme.styleSecondaryButton(refreshButton);
            refreshButton.addActionListener(event -> refreshSnapshot(true, "Drive data refreshed."));

            tableCard.add(createToolbar(createCaption("Search"), searchField, createCaption("Status"), statusFilter, refreshButton, exportButton), BorderLayout.NORTH);
            tableCard.add(createScrollPane(table), BorderLayout.CENTER);

            JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formCard, tableCard);
            splitPane.setResizeWeight(0.36);
            splitPane.setBorder(null);
            add(splitPane, BorderLayout.CENTER);
        }

        @Override
        public void accept(PlacementSnapshot snapshot) {
            IdLabelItem previous = (IdLabelItem) companyField.getSelectedItem();
            companyField.removeAllItems();
            snapshot.companies().forEach(company -> companyField.addItem(new IdLabelItem(
                    company.id(),
                    company.companyName() + " - " + company.jobRole()
            )));
            restoreSelection(companyField, previous);

            model.setRowCount(0);
            snapshot.drives().forEach(drive -> model.addRow(new Object[]{
                    drive.id(),
                    drive.title(),
                    drive.companyName(),
                    drive.driveDate(),
                    drive.mode(),
                    drive.venue(),
                    drive.durationDays(),
                    drive.status()
            }));
            updateRulesPreview();
        }

        private void updateRulesPreview() {
            if (snapshot == null || companyField.getSelectedItem() == null) {
                rulesPreview.setText("Select a company to view its eligibility rules.");
                return;
            }

            IdLabelItem selectedCompany = (IdLabelItem) companyField.getSelectedItem();
            Company company = snapshot.companies().stream()
                    .filter(item -> item.id() == selectedCompany.id())
                    .findFirst()
                    .orElse(null);

            if (company == null) {
                rulesPreview.setText("Company details unavailable.");
                return;
            }

            rulesPreview.setText("""
                    Recruiter: %s
                    Role: %s
                    Package: %s LPA
                    Minimum CGPA: %s
                    Maximum Backlogs: %d
                    Allowed Gender: %s
                    Current Status: %s
                    """.formatted(
                    company.companyName(),
                    company.jobRole(),
                    formatDecimal(company.packageLpa()),
                    formatDecimal(company.minCgpa()),
                    company.maxBacklogs(),
                    company.allowedGender(),
                    company.status()
            ));
        }

        private void saveDrive() {
            IdLabelItem selectedCompany = (IdLabelItem) companyField.getSelectedItem();
            if (selectedCompany == null) {
                JOptionPane.showMessageDialog(this, "Register a company first.", "CPMS", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (runMutation("Placement drive created successfully.", () -> dataService.createDrive(new DriveForm(
                    selectedCompany.id(),
                    text(titleField),
                    LocalDate.parse(text(dateField)),
                    parseInt(durationField, "Duration"),
                    Objects.requireNonNull(modeField.getSelectedItem()).toString(),
                    text(venueField),
                    Objects.requireNonNull(statusField.getSelectedItem()).toString()
            )))) {
                clearDriveForm();
            }
        }

        private void clearDriveForm() {
            titleField.setText("");
            dateField.setText(LocalDate.now().plusDays(7).toString());
            durationField.setText("1");
            modeField.setSelectedIndex(0);
            venueField.setText("");
            statusField.setSelectedIndex(0);
        }
    }

    private class ApplicationsPanel extends JPanel implements SnapshotConsumer {
        private final DefaultTableModel model = createModel("ID", "Student", "Company", "Drive", "Applied On", "Status", "Round", "Notes");
        private final JTable table = createTable(model);
        private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        private final JTextField searchField = new JTextField(18);
        private final JComboBox<String> statusFilter = new JComboBox<>(new String[]{"All", "Applied", "Shortlisted", "Selected", "Rejected"});
        private final JLabel modeLabel = createCaption("Create mode");
        private final JComboBox<IdLabelItem> studentField = new JComboBox<>();
        private final JComboBox<IdLabelItem> driveField = new JComboBox<>();
        private final JComboBox<String> statusField = new JComboBox<>(new String[]{"Applied", "Shortlisted", "Selected", "Rejected"});
        private final JTextField roundField = new JTextField("Screening");
        private final JTextArea notesField = new JTextArea();
        private final JTextArea previewArea = new JTextArea();
        private Long selectedApplicationId;

        private ApplicationsPanel() {
            setOpaque(false);
            setLayout(new BorderLayout(0, 14));

            UiTheme.styleField(searchField);
            UiTheme.styleCombo(statusFilter);
            configureTableFilter(sorter, searchField, statusFilter, 5);
            table.setRowSorter(sorter);
            table.getSelectionModel().addListSelectionListener(event -> {
                if (!event.getValueIsAdjusting()) {
                    loadSelectedApplicationIntoForm();
                }
            });

            JPanel formCard = buildFormCard("Record Application", "Track student progress from application to selection.");
            JPanel fields = createFieldGrid();
            GridBagConstraints constraints = new GridBagConstraints();
            constraints.insets = new Insets(0, 0, 10, 10);

            UiTheme.styleCombo(studentField);
            UiTheme.styleCombo(driveField);
            UiTheme.styleCombo(statusField);
            UiTheme.styleField(roundField);
            UiTheme.styleArea(notesField);
            UiTheme.styleArea(previewArea);
            notesField.setRows(3);
            previewArea.setRows(8);
            notesField.setBackground(Color.WHITE);
            previewArea.setBackground(Color.WHITE);
            previewArea.setEditable(false);

            driveField.addActionListener(event -> updateEligibilityPreview());

            addField(fields, constraints, 0, "Student", studentField);
            addField(fields, constraints, 1, "Placement Drive", driveField);
            addField(fields, constraints, 2, "Status", statusField);
            addField(fields, constraints, 3, "Current Round", roundField);

            JButton suggestButton = new JButton("Pick Best Match");
            UiTheme.styleSecondaryButton(suggestButton);
            suggestButton.addActionListener(event -> suggestBestCandidate());

            JButton saveButton = new JButton("Save Application");
            UiTheme.stylePrimaryButton(saveButton);
            saveButton.addActionListener(event -> saveApplication());

            JButton updateButton = new JButton("Update Selected");
            UiTheme.styleSecondaryButton(updateButton);
            updateButton.addActionListener(event -> updateApplication());

            JButton clearButton = new JButton("Clear");
            UiTheme.styleSecondaryButton(clearButton);
            clearButton.addActionListener(event -> clearApplicationForm());

            JPanel details = new JPanel(new BorderLayout(0, 10));
            details.setOpaque(false);
            details.add(createCaption("Result notes"), BorderLayout.NORTH);
            details.add(createScrollPane(notesField), BorderLayout.CENTER);

            JPanel previewPanel = new JPanel(new BorderLayout(0, 10));
            previewPanel.setOpaque(false);
            previewPanel.add(createCaption("Drive eligibility preview"), BorderLayout.NORTH);
            previewPanel.add(createScrollPane(previewArea), BorderLayout.CENTER);

            JPanel stacked = new JPanel(new GridLayout(2, 1, 0, 10));
            stacked.setOpaque(false);
            stacked.add(details);
            stacked.add(previewPanel);

            JPanel footer = new JPanel(new BorderLayout(0, 10));
            footer.setOpaque(false);
            footer.add(stacked, BorderLayout.CENTER);
            JPanel south = new JPanel(new BorderLayout(0, 8));
            south.setOpaque(false);
            south.add(modeLabel, BorderLayout.NORTH);
            south.add(createToolbar(suggestButton, saveButton, updateButton, clearButton), BorderLayout.SOUTH);
            footer.add(south, BorderLayout.SOUTH);

            formCard.add(fields, BorderLayout.NORTH);
            formCard.add(footer, BorderLayout.CENTER);

            JPanel tableCard = buildFormCard("Application Tracker", "Search status updates, rounds, and final outcomes.");
            JButton exportButton = new JButton("Export CSV");
            UiTheme.styleSecondaryButton(exportButton);
            exportButton.addActionListener(event -> exportTable(table, "applications.csv"));

            JButton refreshButton = new JButton("Refresh");
            UiTheme.styleSecondaryButton(refreshButton);
            refreshButton.addActionListener(event -> refreshSnapshot(true, "Application data refreshed."));

            tableCard.add(createToolbar(createCaption("Search"), searchField, createCaption("Status"), statusFilter, refreshButton, exportButton), BorderLayout.NORTH);
            tableCard.add(createScrollPane(table), BorderLayout.CENTER);

            JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formCard, tableCard);
            splitPane.setResizeWeight(0.38);
            splitPane.setBorder(null);
            add(splitPane, BorderLayout.CENTER);
        }

        @Override
        public void accept(PlacementSnapshot snapshot) {
            IdLabelItem previousStudent = (IdLabelItem) studentField.getSelectedItem();
            IdLabelItem previousDrive = (IdLabelItem) driveField.getSelectedItem();

            studentField.removeAllItems();
            snapshot.students().stream()
                    .sorted(Comparator.comparing(Student::fullName, String.CASE_INSENSITIVE_ORDER))
                    .forEach(student -> studentField.addItem(new IdLabelItem(student.id(), student.fullName() + " - " + student.registrationNo())));

            driveField.removeAllItems();
            snapshot.drives().forEach(drive -> driveField.addItem(new IdLabelItem(drive.id(), drive.title() + " - " + drive.companyName())));

            restoreSelection(studentField, previousStudent);
            restoreSelection(driveField, previousDrive);

            model.setRowCount(0);
            snapshot.applications().forEach(application -> model.addRow(new Object[]{
                    application.id(),
                    application.studentName(),
                    application.companyName(),
                    application.driveTitle(),
                    application.appliedOn(),
                    application.status(),
                    application.interviewRound(),
                    application.resultNotes()
            }));

            updateEligibilityPreview();
        }

        private void updateEligibilityPreview() {
            if (snapshot == null || driveField.getSelectedItem() == null) {
                previewArea.setText("Select a drive to preview eligible students.");
                return;
            }

            IdLabelItem selectedDrive = (IdLabelItem) driveField.getSelectedItem();
            try {
                List<StudentEligibility> preview = dataService.buildEligibilityPreview(snapshot, selectedDrive.id());
                long eligibleCount = preview.stream().filter(StudentEligibility::eligible).count();

                StringBuilder builder = new StringBuilder();
                builder.append("Eligible: ").append(eligibleCount).append(" / ").append(preview.size()).append("\n\n");
                preview.stream().limit(12).forEach(item -> builder.append(item.eligible() ? "Eligible" : "Blocked")
                        .append(" - ")
                        .append(item.student().fullName())
                        .append(" | ")
                        .append(item.message())
                        .append('\n'));

                previewArea.setText(builder.toString());
                previewArea.setCaretPosition(0);
            } catch (Exception exception) {
                previewArea.setText(exception.getMessage());
            }
        }

        private void suggestBestCandidate() {
            if (snapshot == null || driveField.getSelectedItem() == null) {
                return;
            }

            IdLabelItem selectedDrive = (IdLabelItem) driveField.getSelectedItem();
            Student best;
            try {
                best = dataService.buildEligibilityPreview(snapshot, selectedDrive.id()).stream()
                        .filter(StudentEligibility::eligible)
                        .map(StudentEligibility::student)
                        .max(Comparator.comparingDouble(Student::cgpa))
                        .orElse(null);
            } catch (Exception exception) {
                showError(exception);
                return;
            }

            if (best == null) {
                JOptionPane.showMessageDialog(this, "No eligible students found for this drive.", "CPMS", JOptionPane.WARNING_MESSAGE);
                return;
            }

            selectComboItem(studentField, best.id());
            JOptionPane.showMessageDialog(this, "Suggested best match: " + best.fullName(), "CPMS", JOptionPane.INFORMATION_MESSAGE);
        }

        private void saveApplication() {
            IdLabelItem selectedStudent = (IdLabelItem) studentField.getSelectedItem();
            IdLabelItem selectedDrive = (IdLabelItem) driveField.getSelectedItem();
            if (selectedStudent == null || selectedDrive == null) {
                JOptionPane.showMessageDialog(this, "Select both a student and a drive first.", "CPMS", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (runMutation("Application recorded successfully.", () -> dataService.createApplication(new ApplicationForm(
                    selectedStudent.id(),
                    selectedDrive.id(),
                    Objects.requireNonNull(statusField.getSelectedItem()).toString(),
                    text(roundField),
                    notesField.getText().trim()
            )))) {
                clearApplicationForm();
            }
        }

        private void updateApplication() {
            if (selectedApplicationId == null) {
                JOptionPane.showMessageDialog(this, "Select an application row first to update it.", "CPMS", JOptionPane.WARNING_MESSAGE);
                return;
            }

            IdLabelItem selectedStudent = (IdLabelItem) studentField.getSelectedItem();
            IdLabelItem selectedDrive = (IdLabelItem) driveField.getSelectedItem();
            if (selectedStudent == null || selectedDrive == null) {
                JOptionPane.showMessageDialog(this, "Select both a student and a drive first.", "CPMS", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (runMutation("Application updated successfully.", () -> dataService.updateApplication(selectedApplicationId, new ApplicationForm(
                    selectedStudent.id(),
                    selectedDrive.id(),
                    Objects.requireNonNull(statusField.getSelectedItem()).toString(),
                    text(roundField),
                    notesField.getText().trim()
            )))) {
                clearApplicationForm();
            }
        }

        private void loadSelectedApplicationIntoForm() {
            int selectedRow = table.getSelectedRow();
            if (selectedRow < 0 || snapshot == null) {
                return;
            }

            int modelRow = table.convertRowIndexToModel(selectedRow);
            long applicationId = Long.parseLong(model.getValueAt(modelRow, 0).toString());
            ApplicationRecord application = snapshot.applications().stream()
                    .filter(item -> item.id() == applicationId)
                    .findFirst()
                    .orElse(null);
            if (application == null) {
                return;
            }

            selectedApplicationId = application.id();
            selectComboItem(studentField, application.studentId());
            selectComboItem(driveField, application.driveId());
            statusField.setSelectedItem(application.status());
            roundField.setText(application.interviewRound());
            notesField.setText(application.resultNotes());
            modeLabel.setText("Edit mode: " + application.studentName() + " -> " + application.companyName());
            updateEligibilityPreview();
        }

        private void clearApplicationForm() {
            selectedApplicationId = null;
            statusField.setSelectedIndex(0);
            roundField.setText("Screening");
            notesField.setText("");
            modeLabel.setText("Create mode");
            table.clearSelection();
        }
    }

}
