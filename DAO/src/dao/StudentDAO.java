package dao;

import model.Student;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface StudentDAO extends DaoCrud<Student> {
    boolean isExist(String username, String password) throws DaoException;
    Optional<Student> findByLogin(String username, String password) throws DaoException;
    List<Student> findByBirthDate(LocalDate date) throws DaoException;
}
