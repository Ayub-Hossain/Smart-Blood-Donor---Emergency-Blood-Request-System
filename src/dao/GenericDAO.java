package dao;

import java.util.List;

/**
 * GenericDAO – Generic CRUD interface for all Data Access Objects.
 *
 * Provides a common contract for basic persistence operations,
 * promoting consistency across all DAO implementations.
 *
 * Java features: interface generics, bounded type parameters.
 *
 * @param <T>  the entity type (e.g. User, Donor, BloodRequest)
 * @param <ID> the primary key type (e.g. Integer)
 */
public interface GenericDAO<T, ID> {

    /**
     * Finds an entity by its primary key.
     *
     * @param id  the primary key
     * @return    the entity, or null if not found
     */
    T findById(ID id) throws DAOException;

    /**
     * Returns all entities, ordered by creation date descending.
     *
     * @return  list of all entities (never null)
     */
    List<T> findAll() throws DAOException;

    /**
     * Persists a new entity and returns its generated primary key.
     *
     * @param entity  the entity to create
     * @return        the generated primary key
     */
    ID create(T entity) throws DAOException;

    /**
     * Updates an existing entity (identified by its primary key field).
     *
     * @param entity  the entity with updated values
     * @return        true if at least one row was affected
     */
    boolean update(T entity) throws DAOException;

    /**
     * Deletes an entity by its primary key.
     *
     * @param id  the primary key of the entity to delete
     * @return    true if the entity was deleted
     */
    boolean delete(ID id) throws DAOException;

    /**
     * Returns the total number of entities.
     *
     * @return  count of entities
     */
    int count() throws DAOException;
}
