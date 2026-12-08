package com.university.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * The CRUD operations every DAO must have, written once using generics.
 * T is the type the DAO works with (Student, Course, ...).
 */
public interface GenericDAO<T> {

    T save(T entity) throws SQLException;

    Optional<T> findById(int id) throws SQLException;

    List<T> findAll() throws SQLException;

    boolean update(T entity) throws SQLException;

    boolean delete(int id) throws SQLException;
}
