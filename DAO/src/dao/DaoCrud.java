package dao;

import java.util.List;
import java.util.Optional;

/** פעולות CRUD בסיסיות. */
public interface DaoCrud<T> {
    Optional<T> findById(long id) throws DaoException;
    List<T> getAll() throws DaoException;
    void add(T t) throws DaoException;
    void update(T t) throws DaoException;
    void delete(long id) throws DaoException;
    boolean isExistById(long id) throws DaoException;
}
