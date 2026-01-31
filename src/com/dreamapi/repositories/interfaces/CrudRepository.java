package com.dreamapi.repositories.interfaces;

import com.dreamapi.exceptions.DatabaseOperationException;
import com.dreamapi.exceptions.ResourceNotFoundException;

import java.util.List;

public interface CrudRepository<T, ID> {
    void create(T entity) throws DatabaseOperationException;

    List<T> getAll() throws DatabaseOperationException;

    T getById(ID id) throws DatabaseOperationException, ResourceNotFoundException;

    void update(ID id, T entity) throws DatabaseOperationException, ResourceNotFoundException;

    void delete(ID id) throws DatabaseOperationException, ResourceNotFoundException;
}
