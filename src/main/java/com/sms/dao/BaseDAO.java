package com.sms.dao;

import java.util.List;

/**
 * Generic Base Data Access Object interface.
 * Demonstrates OOP Abstraction and Generics.
 *
 * @param <T>  Entity type
 * @param <ID> Primary key identifier type
 */
public interface BaseDAO<T, ID> {
    T save(T entity);
    T update(T entity);
    boolean deleteById(ID id);
    T findById(ID id);
    List<T> findAll();
}
