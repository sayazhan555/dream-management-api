package com.dreamapi.services.interfaces;
import com.dreamapi.models.DreamBase;
import com.dreamapi.models.DreamCharacter;
import com.dreamapi.exceptions.*;

import java.util.List;

public interface DreamServiceInterface {
    void createDream(DreamBase dream) throws InvalidInputException, DatabaseOperationException;
    void createCharacter(DreamCharacter character) throws InvalidInputException, DatabaseOperationException;

    List<DreamBase> getAllDreams() throws DatabaseOperationException;
    DreamBase getDreamById(int id) throws DatabaseOperationException, ResourceNotFoundException;

    void updateDream(int id, DreamBase dream) throws InvalidInputException, DatabaseOperationException, ResourceNotFoundException;
    void deleteDream(int id) throws DatabaseOperationException, ResourceNotFoundException;

    List<DreamCharacter> getCharactersForDream(int dreamId) throws DatabaseOperationException;
    List<DreamBase> getDreamsByType(String type) throws DatabaseOperationException;
}
