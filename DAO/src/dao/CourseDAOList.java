package dao;

import model.Course;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** מימוש באמצעות אוסף בזיכרון. Singleton. */
public class CourseDAOList implements CourseDAO {
    private static final CourseDAOList INSTANCE = new CourseDAOList();
    private final Map<Long, Course> courses = new ConcurrentHashMap<>();

    private CourseDAOList() { }

    public static CourseDAOList getInstance() { return INSTANCE; }

    @Override
    public Optional<Course> findById(long id) { return Optional.ofNullable(courses.get(id)); }

    @Override
    public List<Course> getAll() { return filter(c -> true); }

    @Override
    public void add(Course c) throws DaoException {
        if (courses.putIfAbsent(c.getId(), c) != null)
            throw new DaoException("Course already exists: " + c.getId());
    }

    @Override
    public void update(Course c) throws DaoException {
        if (courses.replace(c.getId(), c) == null)
            throw new DaoException("Course not found: " + c.getId());
    }

    @Override
    public void delete(long id) throws DaoException {
        if (courses.remove(id) == null) throw new DaoException("Course not found: " + id);
    }

    @Override
    public boolean isExistById(long id) { return courses.containsKey(id); }

    @Override
    public List<Course> findByDay(DayOfWeek day) { return filter(c -> c.getDay() == day); }

    @Override
    public List<Course> findStartedBefore(LocalDate date) {
        return filter(c -> c.getStartDate().isBefore(date));
    }

    private List<Course> filter(Predicate<Course> condition) {
        return courses.values().stream().filter(condition).sorted().collect(Collectors.toList());
    }
}
