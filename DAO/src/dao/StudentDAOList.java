package dao;

import model.Student;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/** מימוש באמצעות אוסף בזיכרון. Singleton. */
public class StudentDAOList implements StudentDAO {
    private static final StudentDAOList INSTANCE = new StudentDAOList();
    private final Map<Long, Student> students = new ConcurrentHashMap<>();

    private StudentDAOList() { }

    public static StudentDAOList getInstance() { return INSTANCE; }

    @Override
    public Optional<Student> findById(long id) {
        return Optional.ofNullable(students.get(id));
    }

    @Override
    public List<Student> getAll() {
        return students.values().stream().sorted().collect(Collectors.toList());
    }

    @Override
    public void add(Student s) throws DaoException {
        boolean usernameTaken = students.values().stream().anyMatch(
                x -> x.getCredentials().getUsername().equals(s.getCredentials().getUsername()));
        if (usernameTaken) throw new DaoException("Username already exists");
        if (students.putIfAbsent(s.getId(), s) != null)
            throw new DaoException("Student already exists: " + s.getId());
    }

    @Override
    public void update(Student s) throws DaoException {
        if (students.replace(s.getId(), s) == null)
            throw new DaoException("Student not found: " + s.getId());
    }

    @Override
    public void delete(long id) throws DaoException {
        if (students.remove(id) == null) throw new DaoException("Student not found: " + id);
    }

    @Override
    public boolean isExistById(long id) { return students.containsKey(id); }

    @Override
    public boolean isExist(String username, String password) {
        return findByLogin(username, password).isPresent();
    }

    @Override
    public Optional<Student> findByLogin(String username, String password) {
        return students.values().stream()
                .filter(s -> s.getCredentials().getUsername().equals(username)
                        && s.getCredentials().getPassword().equals(password))
                .findFirst();
    }

    @Override
    public List<Student> findByBirthDate(LocalDate date) {
        return students.values().stream()
                .filter(s -> s.getBirthDate().equals(date))
                .sorted().collect(Collectors.toList());
    }
}
