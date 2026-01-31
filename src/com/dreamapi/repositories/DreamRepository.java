package com.dreamapi.repositories;

import com.dreamapi.repositories.interfaces.DreamRepositoryInterface;

import com.dreamapi.exceptions.DatabaseOperationException;
import com.dreamapi.exceptions.ResourceNotFoundException;
import com.dreamapi.models.DreamBase;
import com.dreamapi.models.LucidDream;
import com.dreamapi.models.Nightmare;
import com.dreamapi.utils.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DreamRepository implements DreamRepositoryInterface {
    // Repository for Dream CRUD operations using JDBC


    @Override
    //Create - insert new dream into database
    public void create(DreamBase dream) throws DatabaseOperationException {
        String sql = "INSERT INTO dreams (dream_type, title, description, dream_date, " +
                "duration_minutes, mood_score, fear_level, control_level, awareness_level) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING dream_id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, dream.getDreamType());
            pstmt.setString(2, dream.getTitle());
            pstmt.setString(3, dream.getDescription());
            pstmt.setTimestamp(4, Timestamp.valueOf(dream.getDreamDate()));
            pstmt.setInt(5, dream.getDurationMinutes());
            pstmt.setInt(6, dream.getMoodScore());

            if (dream instanceof Nightmare) {
                pstmt.setInt(7, ((Nightmare) dream).getFearLevel());
                pstmt.setNull(8, Types.INTEGER);
                pstmt.setNull(9, Types.INTEGER);
            } else if (dream instanceof LucidDream) {
                pstmt.setNull(7, Types.INTEGER);
                pstmt.setInt(8, ((LucidDream) dream).getControlLevel());
                pstmt.setInt(9, ((LucidDream) dream).getAwarenessLevel());
            } else {
                pstmt.setNull(7, Types.INTEGER);
                pstmt.setNull(8, Types.INTEGER);
                pstmt.setNull(9, Types.INTEGER);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    dream.setId(rs.getInt("dream_id"));
                }
            }

        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to create dream: " + e.getMessage(), e);
        }
    }
    @Override
    //READ ALL - Getting all dreams from database
    public List<DreamBase> getAll() throws DatabaseOperationException {
        List<DreamBase> dreams = new ArrayList<>();
        String sql = "SELECT * FROM dreams ORDER BY dream_date ASC ";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                DreamBase dream = mapResultSetToDream(rs);
                dreams.add(dream);
            }

        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to get all dreams: " + e.getMessage(), e);
        }

        return dreams;

    }


    @Override
    // READ BY ID - Get dream by ID
    public DreamBase getById(Integer id) throws DatabaseOperationException, ResourceNotFoundException {
        String sql = "SELECT * FROM dreams WHERE dream_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToDream(rs);
                } else {
                    throw new ResourceNotFoundException("Dream with ID " + id + " not found");
                }
            }

        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to get dream by ID: " + e.getMessage(), e);
        }
    }

    @Override
    //UPDATE - Update existing dream
    public void update(Integer id, DreamBase dream) throws DatabaseOperationException, ResourceNotFoundException {
        String sql = "Update dreams SET title = ? , description = ?, dream_date = ?," +
                "duration_minutes = ?, mood_score = ?, fear_level = ?," +
                "control_level = ?, awareness_level = ? WHERE dream_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, dream.getTitle());
            pstmt.setString(2, dream.getDescription());
            pstmt.setTimestamp(3, Timestamp.valueOf(dream.getDreamDate()));
            pstmt.setInt(4, dream.getDurationMinutes());
            pstmt.setInt(5, dream.getMoodScore());

            if (dream instanceof Nightmare) {
                Nightmare nightmare = (Nightmare) dream;
                pstmt.setInt(6, nightmare.getFearLevel());
                pstmt.setNull(7, Types.INTEGER);
                pstmt.setNull(8, Types.INTEGER);
            } else if (dream instanceof LucidDream) {
                LucidDream lucid = (LucidDream) dream;
                pstmt.setNull(6, Types.INTEGER);
                pstmt.setInt(7, lucid.getControlLevel());
                pstmt.setInt(8, lucid.getAwarenessLevel());
            } else {
                pstmt.setNull(6, Types.INTEGER);
                pstmt.setNull(7, Types.INTEGER);
                pstmt.setNull(8, Types.INTEGER);
            }

            pstmt.setInt(9, id);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected == 0) {
                throw new ResourceNotFoundException("Dream with ID " + id + " not found");
            }

        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to update dream: " + e.getMessage(), e);
        }

    }


    @Override
    //DELETE - Delete dream by ID
    public void delete(Integer id) throws DatabaseOperationException, ResourceNotFoundException {
        String sql = "DELETE FROM dreams WHERE dream_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {


            pstmt.setInt(1, id);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected == 0) {
                throw new ResourceNotFoundException("Dream with ID " + id + " not found");
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to delete dream: " + e.getMessage(), e);
        }
    }


    // Helper method - Map ResultSet to Dream object
    private DreamBase mapResultSetToDream(ResultSet rs) throws SQLException {
        String dreamType = rs.getString("dream_type");

        int id = rs.getInt("dream_id");
        String title = rs.getString("title");
        String description = rs.getString("description");
        LocalDateTime dreamDate = rs.getTimestamp("dream_date").toLocalDateTime();
        int durationMinutes = rs.getInt("duration_minutes");
        int moodScore = rs.getInt("mood_score");

        DreamBase dream;

        if ("NIGHTMARE".equals(dreamType)) {
            int fearLevel = rs.getInt("fear_level");
            dream = new Nightmare(title, description, dreamDate, durationMinutes, moodScore, fearLevel);
        } else {
            int controlLevel = rs.getInt("control_level");
            int awarenessLevel = rs.getInt("awareness_level");
            dream = new LucidDream(title, description, dreamDate, durationMinutes, moodScore, controlLevel, awarenessLevel);
        }

        dream.setId(id);
        return dream;
    }
}
