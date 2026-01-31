package com.dreamapi.repositories;


import com.dreamapi.models.DreamCharacter;
import com.dreamapi.models.CharacterRole;
import com.dreamapi.exceptions.DatabaseOperationException;
import com.dreamapi.exceptions.ResourceNotFoundException;
import com.dreamapi.utils.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.dreamapi.repositories.interfaces.DreamCharacterRepositoryInterface;

public class DreamCharacterRepository implements DreamCharacterRepositoryInterface {

    @Override
    public void create(DreamCharacter character) throws DatabaseOperationException {
        String sql = "INSERT INTO dream_characters (dream_id, name, role, appearance_count, significance) " +
                "VALUES (?, ?, ?, ?, ?) RETURNING id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, character.getDreamId());
            pstmt.setString(2, character.getName());
            pstmt.setString(3, character.getRole().name());
            pstmt.setInt(4, character.getAppearanceCount());
            pstmt.setString(5, character.getSignificance());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    character.setId(rs.getInt("id"));
                }
            }

        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to create character: " + e.getMessage(), e);
        }
    }

    @Override
    //READ ALL BY DREAM ID - Get all characters for a specific dream
    public List<DreamCharacter> getAllByDreamId(int dreamId) throws DatabaseOperationException {
    List <DreamCharacter> characters = new ArrayList<>();
    String sql = "SELECT * FROM dream_characters WHERE dream_id = ?  ORDER BY id";


    try (Connection conn = DatabaseConnection.getConnection();
    PreparedStatement pstmt = conn.prepareStatement(sql)) {

        pstmt.setInt(1, dreamId);


        try (ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                DreamCharacter character = mapResultSetToCharacter(rs);
                characters.add(character);
            }
        }
    } catch (SQLException e) {
        throw new DatabaseOperationException("Failed to get characters :" + e.getMessage(), e);
    }
    return characters;

    }

    @Override
    public DreamCharacter getById(Integer id) throws DatabaseOperationException, ResourceNotFoundException {
    String sql = "SELECT * FROM dream_characters WHERE id = ?";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {

        pstmt.setInt(1, id);

        try (ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return mapResultSetToCharacter(rs);
            } else {
                throw new ResourceNotFoundException("Character with ID " + id + " not found");
            }
        }

    } catch (SQLException e) {
        throw new DatabaseOperationException("Failed to get character: " + e.getMessage(), e);
    }
}

@Override
public void update(Integer id, DreamCharacter character) throws DatabaseOperationException, ResourceNotFoundException {
    String sql = "UPDATE dream_characters SET name = ?, role = ?, " +
            "appearance_count = ?, significance = ? WHERE id = ?";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {

        pstmt.setString(1, character.getName());
        pstmt.setString(2, character.getRole().name());
        pstmt.setInt(3, character.getAppearanceCount());
        pstmt.setString(4, character.getSignificance());
        pstmt.setInt(5, id);

        int rowsAffected = pstmt.executeUpdate();

        if (rowsAffected == 0) {
            throw new ResourceNotFoundException("Character with ID " + id + " not found");
        }

    } catch (SQLException e) {
        throw new DatabaseOperationException("Failed to update character: " + e.getMessage(), e);
    }
}


public void delete(Integer id) throws DatabaseOperationException, ResourceNotFoundException {
    String sql = "DELETE FROM dream_characters WHERE id = ?";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {

        pstmt.setInt(1, id);

        int rowsAffected = pstmt.executeUpdate();

        if (rowsAffected == 0) {
            throw new ResourceNotFoundException("Character with ID " + id + " not found");
        }

    } catch (SQLException e) {
        throw new DatabaseOperationException("Failed to delete character: " + e.getMessage(), e);
    }
}

    @Override
    public List<DreamCharacter> getAll() throws DatabaseOperationException {
        List<DreamCharacter> characters = new ArrayList<>();
        String sql = "SELECT * FROM dream_characters ORDER BY id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                DreamCharacter character = mapResultSetToCharacter(rs);
                characters.add(character);
            }

        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to get all characters: " + e.getMessage(), e);
        }

        return characters;
    }


    //Helper method - Map ResultSet to DreamCharacter
    private DreamCharacter mapResultSetToCharacter(ResultSet rs) throws SQLException {
    int id = rs.getInt("id");
    int dreamId = rs.getInt("dream_id");
    String name = rs.getString("name");
    CharacterRole role = CharacterRole.valueOf(rs.getString("role"));
    String significance = rs.getString("significance");
    int appearanceCount = rs.getInt("appearance_count");

    DreamCharacter character = new DreamCharacter(dreamId, name, role, significance);
    character.setId(id);
    character.setAppearanceCount(appearanceCount);

    return character;
}
}