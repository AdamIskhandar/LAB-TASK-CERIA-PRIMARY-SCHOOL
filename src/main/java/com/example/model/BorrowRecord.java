package com.example.model;

import javafx.beans.property.*;
import java.time.LocalDate;

public class BorrowRecord {

    private final IntegerProperty id;
    private final StringProperty studentName;
    private final StringProperty studentId;
    private final StringProperty bookTitle;
    private final ObjectProperty<LocalDate> borrowDate;
    private final ObjectProperty<LocalDate> returnDate;
    private final StringProperty fineStatus;  
    private final DoubleProperty fineAmount;
    private final StringProperty status;      

    // Constructor for creating NEW records 
    public BorrowRecord(String studentName, String studentId, String bookTitle,
                        LocalDate borrowDate, LocalDate returnDate,
                        String fineStatus, double fineAmount) {
        this.id            = new SimpleIntegerProperty(0);
        this.studentName   = new SimpleStringProperty(studentName);
        this.studentId     = new SimpleStringProperty(studentId);
        this.bookTitle     = new SimpleStringProperty(bookTitle);
        this.borrowDate    = new SimpleObjectProperty<>(borrowDate);
        this.returnDate    = new SimpleObjectProperty<>(returnDate);
        this.fineStatus    = new SimpleStringProperty(fineStatus);
        this.fineAmount    = new SimpleDoubleProperty(fineAmount);
        this.status        = new SimpleStringProperty("ACTIVE");
    }

    // Constructor for loading FROM database (has id)
    public BorrowRecord(int id, String studentName, String studentId, String bookTitle,
                        LocalDate borrowDate, LocalDate returnDate,
                        String fineStatus, double fineAmount, String status) {
        this.id            = new SimpleIntegerProperty(id);
        this.studentName   = new SimpleStringProperty(studentName);
        this.studentId     = new SimpleStringProperty(studentId);
        this.bookTitle     = new SimpleStringProperty(bookTitle);
        this.borrowDate    = new SimpleObjectProperty<>(borrowDate);
        this.returnDate    = new SimpleObjectProperty<>(returnDate);
        this.fineStatus    = new SimpleStringProperty(fineStatus);
        this.fineAmount    = new SimpleDoubleProperty(fineAmount);
        this.status        = new SimpleStringProperty(status);
    }

    // ── Getters ──────────────────────────────────────
    public int getId()              { return id.get(); }
    public String getStudentName()  { return studentName.get(); }
    public String getStudentId()    { return studentId.get(); }
    public String getBookTitle()    { return bookTitle.get(); }
    public LocalDate getBorrowDate(){ return borrowDate.get(); }
    public LocalDate getReturnDate(){ return returnDate.get(); }
    public String getFineStatus()   { return fineStatus.get(); }
    public double getFineAmount()   { return fineAmount.get(); }
    public String getStatus()       { return status.get(); }

    // ── Setters ──────────────────────────────────────
    public void setId(int v)              { id.set(v); }
    public void setStudentName(String v)  { studentName.set(v); }
    public void setStudentId(String v)    { studentId.set(v); }
    public void setBookTitle(String v)    { bookTitle.set(v); }
    public void setBorrowDate(LocalDate v){ borrowDate.set(v); }
    public void setReturnDate(LocalDate v){ returnDate.set(v); }
    public void setFineStatus(String v)   { fineStatus.set(v); }
    public void setFineAmount(double v)   { fineAmount.set(v); }
    public void setStatus(String v)       { status.set(v); }

    // ── Property Getters (for TableView binding) ─────
    public IntegerProperty idProperty()              { return id; }
    public StringProperty studentNameProperty()      { return studentName; }
    public StringProperty studentIdProperty()        { return studentId; }
    public StringProperty bookTitleProperty()        { return bookTitle; }
    public ObjectProperty<LocalDate> borrowDateProperty() { return borrowDate; }
    public ObjectProperty<LocalDate> returnDateProperty() { return returnDate; }
    public StringProperty fineStatusProperty()       { return fineStatus; }
    public DoubleProperty fineAmountProperty()       { return fineAmount; }
    public StringProperty statusProperty()           { return status; }

    // ── Helper Methods ───────────────────────────────
    public boolean isOverdue() {
        if ("RETURNED".equals(getStatus())) return false;
        return getReturnDate() != null && LocalDate.now().isAfter(getReturnDate());
    }

    public long getDaysLate() {
        if (!isOverdue()) return 0;
        return java.time.temporal.ChronoUnit.DAYS.between(getReturnDate(), LocalDate.now());
    }

    public double calculateFine() {
        return getDaysLate() * 0.20;
    }
}