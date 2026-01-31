package com.dreamapi.repositories.interfaces;

import com.dreamapi.exceptions.DatabaseOperationException;
import com.dreamapi.models.DreamCharacter;

import java.util.List;

public interface DreamCharacterRepositoryInterface extends CrudRepository<DreamCharacter, Integer> {
    List<DreamCharacter> getAllByDreamId(int dreamId) throws DatabaseOperationException;
}
