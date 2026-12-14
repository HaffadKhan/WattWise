package com.wattwise.data;

import java.util.List;

/**
 * Generic repository interface for CRUD operations.
 * Using generics provides compile-time type safety for all entities.
 * This abstraction also allows swapping SQLite with Firebase later.
 *
 * @param <T> the entity type managed by this repository
 */
public interface Repository<T> {

    long insert(T entity);

    int update(T entity);

    int delete(long id);

    T findById(long id);

    List<T> findAll(long userId);
}