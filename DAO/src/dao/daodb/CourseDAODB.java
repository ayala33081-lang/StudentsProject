package dao.daodb;

import dao.CourseDAO;
import dao.DaoException;
import model.Course;
import java.sql.*;
import java.time.*;
import java.util.List;
import java.util.Optional;

/** מימוש CourseDAO מול מסד הנתונים. Singleton. */
public class CourseDAODB implements CourseDAO {
    private static final CourseDAODB INSTANCE = new CourseDAODB();

    private CourseDAODB() { }

    public static CourseDAODB getInstance() { return INSTANCE; }

    static Course map(ResultSet rs) throws SQLException {
        return new Course(rs.getLong("id"), rs.getString("name"),
                DayOfWeek.valueOf(rs.getString("day")),
                LocalTime.parse(rs.getString("start_time")),
                LocalTime.parse(rs.getString("end_time")),
                LocalDate.parse(rs.getString("start_date")),
                rs.getInt("sum_hours"), rs.getDouble("price"));
    }

    @Override
    public Optional<Course> findById(long id) throws DaoException {
        return Db.query("SELECT * FROM courses WHERE id = ?", CourseDAODB::map, id)
                .stream().findFirst();
    }

    @Override
    public List<Course> getAll() throws DaoException {
        return Db.query("SELECT * FROM courses ORDER BY id", CourseDAODB::map);
    }

    @Override
    public void add(Course c) throws DaoException {
        Db.update("INSERT INTO courses (id, name, day, start_time, end_time, start_date, sum_hours, price)"
                        + " VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                c.getId(), c.getName(), c.getDay().name(), c.getStartTime().toString(),
                c.getEndTime().toString(), c.getStartDate().toString(), c.getSumHours(), c.getPrice());
    }

    @Override
    public void update(Course c) throws DaoException {
        int rows = Db.update("UPDATE courses SET name = ?, day = ?, start_time = ?, end_time = ?,"
                        + " start_date = ?, sum_hours = ?, price = ? WHERE id = ?",
                c.getName(), c.getDay().name(), c.getStartTime().toString(), c.getEndTime().toString(),
                c.getStartDate().toString(), c.getSumHours(), c.getPrice(), c.getId());
        if (rows == 0) throw new DaoException("Course not found: " + c.getId());
    }

    @Override
    public void delete(long id) throws DaoException {
        if (Db.update("DELETE FROM courses WHERE id = ?", id) == 0)
            throw new DaoException("Course not found: " + id);
    }

    @Override
    public boolean isExistById(long id) throws DaoException {
        return findById(id).isPresent();
    }

    @Override
    public List<Course> findByDay(DayOfWeek day) throws DaoException {
        return Db.query("SELECT * FROM courses WHERE day = ?", CourseDAODB::map, day.name());
    }

    @Override
    public List<Course> findStartedBefore(LocalDate date) throws DaoException {
        return Db.query("SELECT * FROM courses WHERE start_date < ?", CourseDAODB::map, date.toString());
    }
}
