package com.example.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import com.example.model.BorrowRecord;
import com.example.dao.BorrowRecordDAO;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class CrudController {

    // ═══════════════════════════════════════════════════
    // FXML FIELDS — Add Tab
    // (TextField for dates REPLACED with DatePicker)
    // (TextField for fine status REPLACED with ComboBox)
    // ═══════════════════════════════════════════════════
    @FXML private TextField        txtStudentName;
    @FXML private TextField        txtStudentId;
    @FXML private TextField        txtBookTitle;
    @FXML private DatePicker       dpBorrowDate;    
    @FXML private DatePicker       dpReturnDate;      
    @FXML private ComboBox<String> cmbFineStatus;    
    @FXML private TextField        txtFineAmount;
    @FXML private Label            lblMessage;

    // ═══════════════════════════════════════════════════
    // FXML FIELDS — View Tab
    // ═══════════════════════════════════════════════════
    @FXML private TextField    txtSearch;
    @FXML private TableView<BorrowRecord>           tableView;
    @FXML private TableColumn<BorrowRecord, String> colStudentName;
    @FXML private TableColumn<BorrowRecord, String> colStudentId;
    @FXML private TableColumn<BorrowRecord, String> colBookTitle;
    @FXML private TableColumn<BorrowRecord, String> colBorrowDate;
    @FXML private TableColumn<BorrowRecord, String> colReturnDate;
    @FXML private TableColumn<BorrowRecord, String> colFineStatus;
    @FXML private TableColumn<BorrowRecord, String> colFineAmount;
    @FXML private TableColumn<BorrowRecord, String> colStatus;
    @FXML private Label        lblRecordCount;        // NEW

    // ═══════════════════════════════════════════════════
    // FXML FIELDS — Search Tab (NEW)
    // ═══════════════════════════════════════════════════
    @FXML private TextField        txtSearchName;
    @FXML private TextField        txtSearchId;
    @FXML private ComboBox<String> cmbSearchFineStatus;
    @FXML private DatePicker       dpSearchBorrowDate;
    @FXML private Label            lblSearchMessage;
    @FXML private Label            lblSearchCount;
    @FXML private VBox             editPane;
    @FXML private TableView<BorrowRecord>           searchResultTable;
    @FXML private TableColumn<BorrowRecord, String> srColStudentName;
    @FXML private TableColumn<BorrowRecord, String> srColStudentId;
    @FXML private TableColumn<BorrowRecord, String> srColBookTitle;
    @FXML private TableColumn<BorrowRecord, String> srColBorrowDate;
    @FXML private TableColumn<BorrowRecord, String> srColReturnDate;
    @FXML private TableColumn<BorrowRecord, String> srColFineStatus;
    



    // ═══════════════════════════════════════════════════
    // STATE
    // ═══════════════════════════════════════════════════
    private final BorrowRecordDAO dao = new BorrowRecordDAO();
    private ObservableList<BorrowRecord> recordList;
    private BorrowRecord selectedRecord = null;

    private static final double FINE_RATE = 0.20;

    // ═══════════════════════════════════════════════════
    // INITIALIZE 
    // ═══════════════════════════════════════════════════
    @FXML
    public void initialize() {
        setupComboBoxes();
        setupColumns();
        setupSearchColumns();
        setupAutoFineCalculation();
        setupRowClickListener();
        loadTable();
    }

    // ─────────────────────────────────────────────────
    // SETUP — ComboBoxes
    // ─────────────────────────────────────────────────
    private void setupComboBoxes() {
        cmbFineStatus.setItems(FXCollections.observableArrayList(
                "NONE", "PENDING", "PAID"
        ));
        cmbFineStatus.setValue("NONE");

        cmbSearchFineStatus.setItems(FXCollections.observableArrayList(
                "ALL", "NONE", "PENDING", "PAID"
        ));
        cmbSearchFineStatus.setValue("ALL");
    }

    // ─────────────────────────────────────────────────
    // SETUP — Main table columns
    // ─────────────────────────────────────────────────
    private void setupColumns() {

        colStudentName.setCellValueFactory(data ->
                data.getValue().studentNameProperty());
        colStudentId.setCellValueFactory(data ->
                data.getValue().studentIdProperty());
        colBookTitle.setCellValueFactory(data ->
                data.getValue().bookTitleProperty());
        colStatus.setCellValueFactory(data ->
                data.getValue().statusProperty());

        // Fine amount — Number to String (kept from your original)
        colFineAmount.setCellValueFactory(data ->
                new SimpleStringProperty(
                        String.format("%.2f", data.getValue().getFineAmount())
                ));

        // LocalDate → String (kept from your original)
        colBorrowDate.setCellValueFactory(data -> {
            LocalDate date = data.getValue().getBorrowDate();
            return new SimpleStringProperty(
                    date != null ? date.toString() : "-");
        });

        colReturnDate.setCellValueFactory(data -> {
            LocalDate date = data.getValue().getReturnDate();
            return new SimpleStringProperty(
                    date != null ? date.toString() : "-");
        });

        // Fine status with color (NEW — uses explicit type, no diamond)
        colFineStatus.setCellValueFactory(data ->
                data.getValue().fineStatusProperty());
        colFineStatus.setCellFactory(col ->
                new TableCell<BorrowRecord, String>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setText(null); setStyle(""); return;
                        }
                        setText(item);
                        switch (item) {
                            case "PENDING":
                                setStyle("-fx-text-fill:#E53E3E; -fx-font-weight:bold;");
                                break;
                            case "PAID":
                                setStyle("-fx-text-fill:#38A169; -fx-font-weight:bold;");
                                break;
                            default:
                                setStyle("-fx-text-fill:#718096;");
                                break;
                        }
                    }
                });

        // Status with color 
        colStatus.setCellFactory(col ->
                new TableCell<BorrowRecord, String>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setText(null); setStyle(""); return;
                        }
                        setText(item);
                        switch (item) {
                            case "OVERDUE":
                                setStyle("-fx-text-fill:#E53E3E; -fx-font-weight:bold;");
                                break;
                            case "RETURNED":
                                setStyle("-fx-text-fill:#38A169; -fx-font-weight:bold;");
                                break;
                            default:
                                setStyle("-fx-text-fill:#3182CE; -fx-font-weight:bold;");
                                break;
                        }
                    }
                });
    }

    // ─────────────────────────────────────────────────
    // SETUP — Search tab columns
    // ─────────────────────────────────────────────────
    private void setupSearchColumns() {
        srColStudentName.setCellValueFactory(data ->
                data.getValue().studentNameProperty());
        srColStudentId.setCellValueFactory(data ->
                data.getValue().studentIdProperty());
        srColBookTitle.setCellValueFactory(data ->
                data.getValue().bookTitleProperty());
        srColBorrowDate.setCellValueFactory(data -> {
            LocalDate date = data.getValue().getBorrowDate();
            return new SimpleStringProperty(
                    date != null ? date.toString() : "-");
        });
        srColReturnDate.setCellValueFactory(data -> {
            LocalDate date = data.getValue().getReturnDate();
            return new SimpleStringProperty(
                    date != null ? date.toString() : "-");
        });
        srColFineStatus.setCellValueFactory(data ->
                data.getValue().fineStatusProperty());
    }

    // ─────────────────────────────────────────────────
    // SETUP — Auto fine calculation
    // ─────────────────────────────────────────────────
    private void setupAutoFineCalculation() {
        dpReturnDate.valueProperty().addListener((obs, oldDate, newDate) -> {
            if (newDate != null && LocalDate.now().isAfter(newDate)) {
                long daysLate = ChronoUnit.DAYS.between(newDate, LocalDate.now());
                double fine   = daysLate * FINE_RATE;
                txtFineAmount.setText(String.format("%.2f", fine));
                cmbFineStatus.setValue("PENDING");
                showMessage("⚠️ Overdue by " + daysLate + " day(s). "
                        + "Fine: RM " + String.format("%.2f", fine), true);
            } else {
                txtFineAmount.setText("0.00");
                cmbFineStatus.setValue("NONE");
                lblMessage.setText("");
            }
        });
    }

    // ─────────────────────────────────────────────────
    // SETUP — Row click listener
    // ─────────────────────────────────────────────────
    private void setupRowClickListener() {
        tableView.setOnMouseClicked(event -> {
            BorrowRecord selected =
                    tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                selectedRecord = selected;
                fillFields(selected);
            }
        });
    }

    // ─────────────────────────────────────────────────
    // LOAD TABLE — count label
    // ─────────────────────────────────────────────────
    private void loadTable() {
        recordList = FXCollections.observableArrayList(dao.getAllRecords());
        tableView.setItems(recordList);
        updateRecordCount(recordList.size());
    }

    private void updateRecordCount(int count) {
        lblRecordCount.setText("Total: " + count + " record(s)");
    }

    // ═══════════════════════════════════════════════════
    // 1️⃣  HANDLE ADD — updated for DatePicker + ComboBox
    // ═══════════════════════════════════════════════════
    @FXML
    private void handleAdd() {

        if (!validateFields()) return;

        // DatePicker returns LocalDate directly — no parseDate needed
        LocalDate borrowDate = dpBorrowDate.getValue();
        LocalDate returnDate = dpReturnDate.getValue();

        if (returnDate.isBefore(borrowDate)) {
            showMessage("❌ Return date must be after borrow date.", true);
            return;
        }

        String status = LocalDate.now().isAfter(returnDate)
                ? "OVERDUE" : "ACTIVE";

        BorrowRecord record = new BorrowRecord(
                txtStudentName.getText().trim(),
                txtStudentId.getText().trim().toUpperCase(),
                txtBookTitle.getText().trim(),
                borrowDate,
                returnDate,
                cmbFineStatus.getValue(),       // was: txtFineStatus.getText()
                parseFineAmount(txtFineAmount.getText())
        );
        record.setStatus(status);

        boolean success = dao.addRecord(record);

        if (success) {
            showMessage("✅ Record added successfully.", false);
            loadTable();
            clearFields();
        } else {
            showMessage("❌ Failed to add record. Please try again.", true);
        }
    }
    

    // ═══════════════════════════════════════════════════
    // 2️⃣  HANDLE EDIT SELECTED — popup dialog
    // ═══════════════════════════════════════════════════
    @FXML
    private void handleEditSelected() {

        if (selectedRecord == null) {
            showAlert(Alert.AlertType.WARNING,
                    "No Record Selected",
                    "Please click on a record in the table first.");
            return;
        }

        Stage dialog = new Stage();
        dialog.setTitle("✏️ Edit Borrow Record");
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setResizable(false);

        // Pre-fill dialog fields from selectedRecord
        TextField editName  = styledField(selectedRecord.getStudentName());
        TextField editId    = styledField(selectedRecord.getStudentId());
        TextField editBook  = styledField(selectedRecord.getBookTitle());
        DatePicker editBorrow = new DatePicker(selectedRecord.getBorrowDate());
        DatePicker editReturn = new DatePicker(selectedRecord.getReturnDate());
        ComboBox<String> editFineStatus = new ComboBox<>(
                FXCollections.observableArrayList("NONE", "PENDING", "PAID"));
        editFineStatus.setValue(selectedRecord.getFineStatus());
        editFineStatus.setMaxWidth(Double.MAX_VALUE);
        TextField editAmount = styledField(
                String.format("%.2f", selectedRecord.getFineAmount()));
        Label dialogMsg = new Label("");
        dialogMsg.setStyle("-fx-font-size:12px; -fx-font-weight:bold;");

        // Auto fine in dialog
        editReturn.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && LocalDate.now().isAfter(newVal)) {
                long days = ChronoUnit.DAYS.between(newVal, LocalDate.now());
                double fine = days * FINE_RATE;
                editAmount.setText(String.format("%.2f", fine));
                editFineStatus.setValue("PENDING");
                dialogMsg.setText("⚠️ Overdue " + days
                        + " day(s). Fine: RM " + String.format("%.2f", fine));
                dialogMsg.setStyle("-fx-text-fill:#E53E3E; -fx-font-size:12px;");
            } else {
                editAmount.setText("0.00");
                editFineStatus.setValue("NONE");
                dialogMsg.setText("");
            }
        });

        Button btnSave   = new Button("💾  Save Changes");
        Button btnCancel = new Button("Cancel");

        btnSave.setStyle(
                "-fx-background-color:linear-gradient(to right,#6C63FF,#8B5CF6);" +
                "-fx-text-fill:white; -fx-font-weight:bold;" +
                "-fx-background-radius:8px; -fx-padding:9px 20px; -fx-cursor:hand;");
        btnCancel.setStyle(
                "-fx-background-color:#EDF2F7; -fx-text-fill:#4A5568;" +
                "-fx-font-weight:bold; -fx-background-radius:8px;" +
                "-fx-padding:9px 16px; -fx-cursor:hand;");

        btnSave.setOnAction(e -> {
            if (editName.getText().trim().isEmpty() ||
                editId.getText().trim().isEmpty()   ||
                editBook.getText().trim().isEmpty()  ||
                editBorrow.getValue() == null        ||
                editReturn.getValue() == null) {
                dialogMsg.setText("⚠️ Please fill in all required fields.");
                dialogMsg.setStyle("-fx-text-fill:#E53E3E; -fx-font-size:12px;");
                return;
            }
            if (editReturn.getValue().isBefore(editBorrow.getValue())) {
                dialogMsg.setText("❌ Return date must be after borrow date.");
                dialogMsg.setStyle("-fx-text-fill:#E53E3E; -fx-font-size:12px;");
                return;
            }

            // ✅ Update same object — keeps id intact
            selectedRecord.setStudentName(editName.getText().trim());
            selectedRecord.setStudentId(editId.getText().trim().toUpperCase());
            selectedRecord.setBookTitle(editBook.getText().trim());
            selectedRecord.setBorrowDate(editBorrow.getValue());
            selectedRecord.setReturnDate(editReturn.getValue());
            selectedRecord.setFineStatus(editFineStatus.getValue());
            selectedRecord.setFineAmount(parseFineAmount(editAmount.getText()));
            selectedRecord.setStatus(
                    LocalDate.now().isAfter(editReturn.getValue())
                            ? "OVERDUE" : "ACTIVE");

            boolean success = dao.updateRecord(selectedRecord);

            if (success) {
                loadTable();
                selectedRecord = null;
                dialog.close();
                showAlert(Alert.AlertType.INFORMATION,
                        "Success", "✅ Record updated successfully!");
            } else {
                dialogMsg.setText("❌ Failed to update. Please try again.");
                dialogMsg.setStyle("-fx-text-fill:#E53E3E; -fx-font-size:12px;");
            }
        });

        btnCancel.setOnAction(e -> dialog.close());

        // Dialog layout
        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(12);
        grid.setPadding(new Insets(24));
        grid.setStyle("-fx-background-color:white;");

        Label header = new Label("✏️ Edit Borrow Record");
        header.setStyle("-fx-font-size:16px; -fx-font-weight:bold; -fx-text-fill:#6C63FF;");
        grid.add(header,                       0, 0, 4, 1);
        grid.add(new Separator(),              0, 1, 4, 1);
        grid.add(fieldLabel("Student Name *"), 0, 2);
        grid.add(editName,                     1, 2);
        grid.add(fieldLabel("Student ID *"),   2, 2);
        grid.add(editId,                       3, 2);
        grid.add(fieldLabel("Book Title *"),   0, 3);
        grid.add(editBook,                     1, 3, 3, 1);
        grid.add(fieldLabel("Borrow Date *"),  0, 4);
        grid.add(editBorrow,                   1, 4);
        grid.add(fieldLabel("Return Date *"),  2, 4);
        grid.add(editReturn,                   3, 4);
        grid.add(fieldLabel("Fine Status"),    0, 5);
        grid.add(editFineStatus,               1, 5);
        grid.add(fieldLabel("Fine Amount"),    2, 5);
        grid.add(editAmount,                   3, 5);
        grid.add(dialogMsg,                    0, 6, 4, 1);

        HBox btnBox = new HBox(10, btnCancel, btnSave);
        btnBox.setAlignment(Pos.CENTER_RIGHT);
        grid.add(btnBox, 0, 7, 4, 1);

        for (int i = 0; i < 4; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(25);
            cc.setHgrow(Priority.ALWAYS);
            grid.getColumnConstraints().add(cc);
        }

        dialog.setScene(new Scene(grid, 680, 370));
        dialog.showAndWait();
    }

    // ═══════════════════════════════════════════════════
    // 3️⃣  HANDLE DELETE
    // ═══════════════════════════════════════════════════
    @FXML
    private void handleDelete() {

        if (selectedRecord == null) {
            showMessage("⚠️ Please select a record from the table first.", true);
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Record");
        confirm.setHeaderText("Delete this borrow record?");
        confirm.setContentText(
                "Student : " + selectedRecord.getStudentName() + "\n" +
                "ID      : " + selectedRecord.getStudentId()   + "\n" +
                "Book    : " + selectedRecord.getBookTitle()   + "\n\n" +
                "This action cannot be undone."
        );

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                boolean success = dao.deleteRecord(selectedRecord.getId());
                if (success) {
                    showMessage("✅ Record deleted successfully.", false);
                    loadTable();
                    clearFields();
                    selectedRecord = null;
                } else {
                    showMessage("❌ Failed to delete record.", true);
                }
            }
        });
    }

    // ═══════════════════════════════════════════════════
    // 4️⃣  HANDLE SEARCH
    // ═══════════════════════════════════════════════════
    @FXML
    private void handleSearch() {

        String query = txtSearch.getText().trim();

        if (query.isEmpty()) {
            showMessage("⚠️ Please enter a search term.", true);
            return;
        }

        List<BorrowRecord> results = dao.searchByStudentId(query);
        if (results.isEmpty()) {
            results = dao.searchByStudentName(query);
        }

        if (results.isEmpty()) {
            showMessage("🔍 No records found for: " + query, true);
        } else {
            showMessage("🔍 Found " + results.size() + " record(s).", false);
        }

        ObservableList<BorrowRecord> filtered =
                FXCollections.observableArrayList(results);
        tableView.setItems(filtered);
        updateRecordCount(filtered.size());
    }

    // ═══════════════════════════════════════════════════
    // 5️⃣  HANDLE RESET
    // ═══════════════════════════════════════════════════
    @FXML
    private void handleReset() {
        clearFields();
        txtSearch.clear();
        selectedRecord = null;
        loadTable();
        showMessage("🔄 Table reset.", false);
    }

    // ═══════════════════════════════════════════════════
    // 6️⃣  HANDLE RESET ALL
    // ═══════════════════════════════════════════════════
    @FXML
    private void handleResetAll() {

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Reset All Records");
        confirm.setHeaderText("⚠️ Delete ALL borrow records?");
        confirm.setContentText(
                "This will permanently delete every record.\n" +
                "This action cannot be undone!"
        );

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                boolean success = dao.deleteAllRecords();
                if (success) {
                    showMessage("✅ All records deleted.", false);
                    loadTable();
                    clearFields();
                    selectedRecord = null;
                } else {
                    showMessage("❌ Failed to reset records.", true);
                }
            }
        });
    }

    // ═══════════════════════════════════════════════════
    // 7️⃣  HANDLE ADVANCED SEARCH — Search Tab
    // ═══════════════════════════════════════════════════
    @FXML
    private void handleAdvancedSearch() {

        String name       = txtSearchName.getText().trim();
        String id         = txtSearchId.getText().trim();
        String fineStatus = cmbSearchFineStatus.getValue();
        LocalDate date    = dpSearchBorrowDate.getValue();

        if (name.isEmpty() && id.isEmpty() &&
            (fineStatus == null || fineStatus.equals("ALL")) && date == null) {
            showMessage(lblSearchMessage,
                    "⚠️ Please enter at least one search criteria.", true);
            return;
        }

        List<BorrowRecord> results = dao.getAllRecords().stream()
                .filter(r -> {
                    boolean matchName = name.isEmpty() ||
                            r.getStudentName().toLowerCase()
                             .contains(name.toLowerCase());
                    boolean matchId = id.isEmpty() ||
                            r.getStudentId().toLowerCase()
                             .contains(id.toLowerCase());
                    boolean matchFine = fineStatus == null ||
                            fineStatus.equals("ALL") ||
                            r.getFineStatus().equals(fineStatus);
                    boolean matchDate = date == null ||
                            (r.getBorrowDate() != null &&
                             r.getBorrowDate().equals(date));
                    return matchName && matchId && matchFine && matchDate;
                })
                .collect(java.util.stream.Collectors.toList());

        searchResultTable.setItems(
                FXCollections.observableArrayList(results));
        lblSearchCount.setText("(" + results.size() + " result(s))");

        if (results.isEmpty()) {
            showMessage(lblSearchMessage,
                    "🔍 No records found matching your search.", true);
        } else {
            showMessage(lblSearchMessage,
                    "✅ Found " + results.size() + " record(s).", false);
        }
    }

    // ═══════════════════════════════════════════════════
    // 8️⃣  HANDLE CLEAR SEARCH — Search Tab
    // ═══════════════════════════════════════════════════
    @FXML
    private void handleClearSearch() {
        txtSearchName.clear();
        txtSearchId.clear();
        cmbSearchFineStatus.setValue("ALL");
        dpSearchBorrowDate.setValue(null);
        searchResultTable.getItems().clear();
        lblSearchMessage.setText("");
        lblSearchCount.setText("(0 results)");
    }

    // ═══════════════════════════════════════════════════
    // 9️⃣  HANDLE CLEAR — Add Tab
    // ═══════════════════════════════════════════════════
    @FXML
    private void handleClear() {
        clearFields();
        lblMessage.setText("");
    }

    // ═══════════════════════════════════════════════════
    // 9️⃣  HANDLE CANCEL EDIT 
    // ═══════════════════════════════════════════════════
    @FXML
    private void handleCancelEdit() {
        editPane.setVisible(false);
        editPane.setManaged(false);
    }

    // ═══════════════════════════════════════════════════
    // HELPERS
    // ═══════════════════════════════════════════════════

    // Fill fields — updated to use DatePicker + ComboBox
    private void fillFields(BorrowRecord record) {
        txtStudentName.setText(record.getStudentName());
        txtStudentId  .setText(record.getStudentId());
        txtBookTitle  .setText(record.getBookTitle());
        dpBorrowDate  .setValue(record.getBorrowDate());   // was: setText
        dpReturnDate  .setValue(record.getReturnDate());   // was: setText
        cmbFineStatus .setValue(record.getFineStatus());   // was: setText
        txtFineAmount .setText(String.format("%.2f", record.getFineAmount()));
    }

    // Clear fields — updated to use DatePicker + ComboBox
    private void clearFields() {
        txtStudentName.clear();
        txtStudentId  .clear();
        txtBookTitle  .clear();
        dpBorrowDate  .setValue(null);       // was: clear()
        dpReturnDate  .setValue(null);       // was: clear()
        cmbFineStatus .setValue("NONE");     // was: clear()
        txtFineAmount .setText("0.00");
    }

    // Validate fields — updated for DatePicker
    private boolean validateFields() {
        if (txtStudentName.getText().trim().isEmpty()) {
            showMessage("⚠️ Student Name is required.", true);
            txtStudentName.requestFocus(); return false;
        }
        if (txtStudentId.getText().trim().isEmpty()) {
            showMessage("⚠️ Student ID is required.", true);
            txtStudentId.requestFocus(); return false;
        }
        if (txtBookTitle.getText().trim().isEmpty()) {
            showMessage("⚠️ Book Title is required.", true);
            txtBookTitle.requestFocus(); return false;
        }
        if (dpBorrowDate.getValue() == null) {   // was: isEmpty()
            showMessage("⚠️ Please select a Borrow Date.", true);
            dpBorrowDate.requestFocus(); return false;
        }
        if (dpReturnDate.getValue() == null) {   // was: isEmpty()
            showMessage("⚠️ Please select a Return Date.", true);
            dpReturnDate.requestFocus(); return false;
        }
        return true;
    }

    // Parse fine amount
    private double parseFineAmount(String text) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    // Show message on lblMessage
    private void showMessage(String message, boolean isError) {
        lblMessage.setText(message);
        lblMessage.setStyle(isError
                ? "-fx-text-fill:#E53E3E; -fx-font-size:13px; -fx-font-weight:bold;"
                : "-fx-text-fill:#38A169; -fx-font-size:13px; -fx-font-weight:bold;");
    }

    // Overloaded — show message on any label
    private void showMessage(Label label, String message, boolean isError) {
        label.setText(message);
        label.setStyle(isError
                ? "-fx-text-fill:#E53E3E; -fx-font-size:13px; -fx-font-weight:bold;"
                : "-fx-text-fill:#38A169; -fx-font-size:13px; -fx-font-weight:bold;");
    }

    // Show popup Alert 
    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    // Styled TextField for edit dialog 
    private TextField styledField(String value) {
        TextField tf = new TextField(value);
        tf.setStyle(
                "-fx-background-radius:7px; -fx-border-radius:7px;" +
                "-fx-border-color:#E2E8F0; -fx-border-width:1.5px;" +
                "-fx-padding:7px 10px; -fx-font-size:13px;");
        return tf;
    }

    // Styled Label for edit dialog grid
    private Label fieldLabel(String text) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-size:12px; -fx-font-weight:bold; -fx-text-fill:#4A5568;");
        return lbl;
    }
}