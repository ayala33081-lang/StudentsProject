package dao;

import model.Course;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

public interface CourseDAO extends DaoCrud<Course> {
    List<Course> findByDay(DayOfWeek day) throws DaoException;
    List<Course> findStartedBefore(LocalDate date) throws DaoException;
}
