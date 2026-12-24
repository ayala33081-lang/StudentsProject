package dao.daodb;

import dao.DaoException;
import dao.StudentDAO;
import model.Course;
import model.Student;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

/** מימוש StudentDAO מול מסד הנתונים. Singleton. */
public class StudentDAODB implements StudentDAO {
    private static final StudentDAODB INSTANCE = new StudentDAODB();

    private StudentDAODB() { }

    public static StudentDAODB getInstance() { return INSTANCE; }

    private static Student map(ResultSet rs) throws SQLException {
        return new Student.Builder()
                .id(rs.getLong("id"))
                .name(rs.getString("name"))
                .address(rs.getString("address"))
                .credentials(rs.getString("username"), rs.getString("password"))
                .birthDate(LocalDate.parse(rs.getString("birth_date")))
                .build();
    }

    private List<Student> select(String where, Object... params) throws DaoException {
        List<Student> students = Db.query("SELECT * FROM students " + where, StudentDAODB::map, params);
        for (Student s : students) loadCourses(s);
        return students;
    }

    private void loadCourses(Student s) throws DaoException {
        List<Course> courses = Db.query("SELECT c.* FROM courses c JOIN student_courses sc"
                + " ON c.id = sc.course_id WHERE sc.student_id = ?", CourseDAODB::map, s.getId());
        for (Course c : courses) {
            s.addCourse(c);
            Db.query("SELECT grade FROM grades WHERE student_id = ? AND course_id = ? ORDER BY id",
                            rs -> rs.getInt("grade"), s.getId(), c.getId())
                    .forEach(grade -> s.addGrade(c, grade));
        }
    }

    private void saveCourses(Student s) throws DaoException {
        for (Map.Entry<Course, List<Integer>> entry : s.getCourses().entrySet()) {
            long courseId = entry.getKey().getId();
            Db.update("INSERT INTO student_courses VALUES (?, ?)", s.getId(), courseId);
            for (int grade : entry.getValue())
                Db.update("INSERT INTO grades (student_id, course_id, grade) VALUES (?, ?, ?)",
                        s.getId(), courseId, grade);
        }
    }

    @Override
    public Optional<Student> findById(long id) throws DaoException {
        return select("WHERE id = ?", id).stream().findFirst();
    }

    @Override
    public List<Student> getAll() throws DaoException {
        return select("ORDER BY id");
    }

    @Override
    public void add(Student s) throws DaoException {
        Db.update("INSERT INTO students (id, name, address, username, password, birth_date)"
                        + " VALUES (?, ?, ?, ?, ?, ?)",
                s.getId(), s.getName(), s.getAddress(), s.getCredentials().getUsername(),
                s.getCredentials().getPassword(), s.getBirthDate().toString());
        saveCourses(s);
    }

    @Override
    public void update(Student s) throws DaoException {
        int rows = Db.update("UPDATE students SET name = ?, address = ?, username = ?, password = ?"
                        + " WHERE id = ?",
                s.getName(), s.getAddress(), s.getCredentials().getUsername(),
                s.getCredentials().getPassword(), s.getId());
        if (rows == 0) throw new DaoException("Student not found: " + s.getId());
        Db.update("DELETE FROM student_courses WHERE student_id = ?", s.getId());
        saveCourses(s);
    }

    @Override
    public void delete(long id) throws DaoException {
        if (Db.update("DELETE FROM students WHERE id = ?", id) == 0)
            throw new DaoException("Student not found: " + id);
    }

    @Override
    public boolean isExistById(long id) throws DaoException {
        return findById(id).isPresent();
    }

    @Override
    public boolean isExist(String username, String password) throws DaoException {
        return findByLogin(username, password).isPresent();
    }

    @Override
    public Optional<Student> findByLogin(String username, String password) throws DaoException {
        return select("WHERE BINARY username = ? AND BINARY password = ?", username, password)
                .stream().findFirst();
    }

    @Override
    public List<Student> findByBirthDate(LocalDate date) throws DaoException {
        return select("WHERE birth_date = ?", date.toString());
    }
}
