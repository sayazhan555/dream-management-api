package com.dreamapi.controller;

import com.dreamapi.models.DreamBase;
import com.dreamapi.services.DreamService;
import com.dreamapi.exceptions.*;
import java.util.List;

/**
 * Controller layer - handles user requests and delegates to service
 * Follows SRP: only handles input/output, no business logic
 */
public class DreamController {

    private final DreamService service;

    // Dependency Injection (DIP)
    public DreamController(DreamService service) {
        this.service = service;
    }

    // Delegates to service layer
    public void createDream(DreamBase dream) throws InvalidInputException, DatabaseOperationException {
        service.createDream(dream);
    }

    public List<DreamBase> getAllDreams() throws DatabaseOperationException {
        return service.getAllDreams();
    }

    public DreamBase getDreamById(int id) throws ResourceNotFoundException, DatabaseOperationException {
        return service.getDreamById(id);
    }

    public void updateDream(int id, DreamBase dream) throws InvalidInputException, ResourceNotFoundException, DatabaseOperationException {
        service.updateDream(id, dream);
    }

    public void deleteDream(int id) throws ResourceNotFoundException, DatabaseOperationException {
        service.deleteDream(id);
    }
}