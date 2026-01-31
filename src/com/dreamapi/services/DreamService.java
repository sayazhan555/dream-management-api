package com.dreamapi.services;

import com.dreamapi.models.DreamBase;
import com.dreamapi.models.DreamCharacter;
import com.dreamapi.repositories.DreamRepository;
import com.dreamapi.repositories.DreamCharacterRepository;
import com.dreamapi.exceptions.*;

import java.util.List;
import com.dreamapi.services.interfaces.DreamServiceInterface;
import com.dreamapi.repositories.interfaces.DreamRepositoryInterface;
import com.dreamapi.repositories.interfaces.DreamCharacterRepositoryInterface;

public class DreamService implements DreamServiceInterface {

    private final DreamRepositoryInterface dreamRepository;
    private final DreamCharacterRepositoryInterface characterRepository;

    public DreamService() {
        this.dreamRepository = new com.dreamapi.repositories.DreamRepository();
        this.characterRepository = new com.dreamapi.repositories.DreamCharacterRepository();
    }

    @Override
    // CREATE - with validation
    public void createDream(DreamBase dream) throws InvalidInputException, DatabaseOperationException {

        dream.validate();

        // Business rule: Check for duplicate title on same date
        try {
            List<DreamBase> allDreams = dreamRepository.getAll();
            for (DreamBase existing : allDreams) {
                if (existing.getTitle().equalsIgnoreCase(dream.getTitle()) &&
                        existing.getDreamDate().toLocalDate().equals(dream.getDreamDate().toLocalDate())) {
                    throw new DuplicateResourceException(
                            "Dream with title '" + dream.getTitle() + "' already exists on this date");
                }
            }
        } catch (DatabaseOperationException e) {
            throw e;
        }

        // Save to database
        dreamRepository.create(dream);

        if (dream.getCharacters() != null && !dream.getCharacters().isEmpty()) {
            for (DreamCharacter character : dream.getCharacters()) {
                character.setDreamId(dream.getId()); // ← теперь у сна есть ID

                if (!character.isValid()) {
                    throw new InvalidInputException(character.getValidationError());
                }

                // Save directly to avoid issues
                characterRepository.create(character);
            }
        }

    }

    @Override
    // CREATE CHARACTER - with validation
    public void createCharacter(DreamCharacter character) throws InvalidInputException, DatabaseOperationException {
        //Validation
        if (!character.isValid()) {
            throw new InvalidInputException(character.getValidationError());
        }

        // Save to database
        characterRepository.create(character);
    }


    @Override
    // GET ALL DREAMS
    public List<DreamBase> getAllDreams() throws DatabaseOperationException {
        return dreamRepository.getAll();
    }


    @Override
    // GET DREAM BY ID
    public DreamBase getDreamById(int id) throws DatabaseOperationException, ResourceNotFoundException {
        DreamBase dream = dreamRepository.getById(id);

        // Load characters for this dream
        List<DreamCharacter> characters = characterRepository.getAllByDreamId(id);
        dream.setCharacters(characters);

        return dream;
    }

    @Override
    // UPDATE DREAM - with validation
    public void updateDream(int id, DreamBase dream) throws InvalidInputException, DatabaseOperationException, ResourceNotFoundException {
        // Validation
        if (!dream.isValid()) {
            throw new InvalidInputException(dream.getValidationError());
        }

        // Check if dream exists
        dreamRepository.getById(id);

        // Update
        dreamRepository.update(id, dream);
    }


    @Override
    // DELETE DREAM
    public void deleteDream(int id) throws DatabaseOperationException, ResourceNotFoundException {
        // Check if dream exists
        dreamRepository.getById(id);

        // Delete (CASCADE will delete characters automatically)
        dreamRepository.delete(id);
    }

    @Override
    // GET CHARACTERS FOR DREAM
    public List<DreamCharacter> getCharactersForDream(int dreamId) throws DatabaseOperationException {
        return characterRepository.getAllByDreamId(dreamId);
    }

    @Override
    // Business Logic: Get dreams by type
    public List<DreamBase> getDreamsByType(String type) throws DatabaseOperationException {
        List<DreamBase> allDreams = dreamRepository.getAll();
        allDreams.removeIf(dream -> !dream.getDreamType().equals(type));
        return allDreams;
    }

}


    
