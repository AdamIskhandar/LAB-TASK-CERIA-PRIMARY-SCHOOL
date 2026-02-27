package com.example.dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.example.model.BorrowRecord;
import com.example.util.DBUtil;

public class BorrowRecordDAO {

    // ─────────────────────────────────────────────────────────
    // HELPER 
    // ─────────────────────────────────────────────────────────
    private BorrowRecord mapRow(ResultSet rs) throws SQLException {
        return new BorrowRecord(
            rs.getInt("id"),
            rs.getString("student_name"),
            rs.getString("student_id"),
            rs.getString("book_title"),
            LocalDate.parse(rs.getString("borrow_date")),
            LocalDate.parse(rs.getString("return_date")),
            rs.getString("fine_status"),
            rs.getDouble("fine_amount"),
            rs.getString("status")
        );
    }

    // ─────────────────────────────────────────────────────────
    // 1️⃣  ADD RECORD
    // ─────────────────────────────────────────────────────────
    public boolean addRecord(BorrowRecord record) {

    String sql = "INSERT INTO borrow_record " +
             "(student_id, student_name, book_title, " +
             "borrow_date, return_date, " +
             "fine_status, fine_amount, status) " +
             "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, record.getStudentId());
            stmt.setString(2, record.getStudentName());
            stmt.setString(3, record.getBookTitle());
            stmt.setString(4, record.getBorrowDate().toString());   // LocalDate → "yyyy-MM-dd"
            stmt.setString(5, record.getReturnDate().toString());
            stmt.setString(6, record.getFineStatus());
            stmt.setDouble(7, record.getFineAmount());
            stmt.setString(8, record.getStatus());

            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("addRecord error: " + e.getMessage());
            return false;
        }
    }

    // ─────────────────────────────────────────────────────────
    // 2️⃣  UPDATE RECORD  uses id
    // ─────────────────────────────────────────────────────────
    public boolean updateRecord(BorrowRecord record) {

    String sql = "UPDATE borrow_record " +
             "SET student_name = ?, " +
             "    student_id   = ?, " +
             "    book_title   = ?, " +
             "    borrow_date  = ?, " +
             "    return_date  = ?, " +
             "    fine_status  = ?, " +
             "    fine_amount  = ?, " +
             "    status       = ? " +
             "WHERE id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, record.getStudentName());
            stmt.setString(2, record.getStudentId());
            stmt.setString(3, record.getBookTitle());
            stmt.setString(4, record.getBorrowDate().toString());
            stmt.setString(5, record.getReturnDate().toString());
            stmt.setString(6, record.getFineStatus());
            stmt.setDouble(7, record.getFineAmount());
            stmt.setString(8, record.getStatus());
            stmt.setInt(9, record.getId());             // ✅ target by unique id

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("updateRecord error: " + e.getMessage());
            return false;
        }
    }

    // ─────────────────────────────────────────────────────────
    // 3️⃣  DELETE RECORD
    // ─────────────────────────────────────────────────────────
    public boolean deleteRecord(int id) {

        String sql = "DELETE FROM borrow_record WHERE id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("deleteRecord error: " + e.getMessage());
            return false;
        }
    }

    // ─────────────────────────────────────────────────────────
    // 4️⃣  DELETE ALL RECORDS
    // ─────────────────────────────────────────────────────────
    public boolean deleteAllRecords() {

        String sql = "DELETE FROM borrow_record";

        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate(sql);
            return true;

        } catch (SQLException e) {
            System.err.println("deleteAllRecords error: " + e.getMessage());
            return false;
        }
    }

    // ─────────────────────────────────────────────────────────
    // 5️⃣  GET ALL RECORDS
    // ─────────────────────────────────────────────────────────
    public List<BorrowRecord> getAllRecords() {

        List<BorrowRecord> list = new ArrayList<>();
        String sql = "SELECT * FROM borrow_record ORDER BY id DESC";

        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapRow(rs));  
            }

        } catch (SQLException e) {
            System.err.println("getAllRecords error: " + e.getMessage());
        }

        return list;
    }

    // ─────────────────────────────────────────────────────────
    // 6️⃣  SEARCH BY STUDENT ID
    // ─────────────────────────────────────────────────────────
    public List<BorrowRecord> searchByStudentId(String studentId) {

        List<BorrowRecord> list = new ArrayList<>();
        String sql = "SELECT * FROM borrow_record WHERE student_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, studentId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                list.add(mapRow(rs));
            }

        } catch (SQLException e) {
            System.err.println("searchByStudentId error: " + e.getMessage());
        }

        return list;
    }

    // ─────────────────────────────────────────────────────────
    // 7️⃣  SEARCH BY STUDENT NAME 
    // ─────────────────────────────────────────────────────────
    public List<BorrowRecord> searchByStudentName(String name) {

        List<BorrowRecord> list = new ArrayList<>();
        String sql = "SELECT * FROM borrow_record WHERE student_name LIKE ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + name + "%");    // partial match
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                list.add(mapRow(rs));
            }

        } catch (SQLException e) {
            System.err.println("searchByStudentName error: " + e.getMessage());
        }

        return list;
    }

    // ─────────────────────────────────────────────────────────
    // 8️⃣  GET RECORDS BY STATUS  (ACTIVE / RETURNED / OVERDUE)
    // ─────────────────────────────────────────────────────────
    public List<BorrowRecord> getRecordsByStatus(String status) {

        List<BorrowRecord> list = new ArrayList<>();
        String sql = "SELECT * FROM borrow_record WHERE status = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                list.add(mapRow(rs));
            }

        } catch (SQLException e) {
            System.err.println("getRecordsByStatus error: " + e.getMessage());
        }

        return list;
    }

    // ─────────────────────────────────────────────────────────
    // 9️⃣  GET RECORD BY ID  (used for edit dialog pre-fill)
    // ─────────────────────────────────────────────────────────
    public BorrowRecord getRecordById(int id) {

        String sql = "SELECT * FROM borrow_record WHERE id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapRow(rs);
            }

        } catch (SQLException e) {
            System.err.println("getRecordById error: " + e.getMessage());
        }

        return null;    // not found
    }

    // ─────────────────────────────────────────────────────────
    // 🔟  COUNT HELPERS  (for dashboard statistics)
    // ─────────────────────────────────────────────────────────
    public int countAll() {
        return countWhere("SELECT COUNT(*) FROM borrow_record", null);
    }

    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM borrow_record WHERE status = ?";
        return countWhere(sql, status);
    }

    public int countPendingFines() {
        String sql = "SELECT COUNT(*) FROM borrow_record WHERE fine_status = 'PENDING'";
        return countWhere(sql, null);
    }

    // Shared count helper — avoids duplicating try/catch blocks
    private int countWhere(String sql, String param) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (param != null) stmt.setString(1, param);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);

        } catch (SQLException e) {
            System.err.println("countWhere error: " + e.getMessage());
        }
        return 0;
    }
}