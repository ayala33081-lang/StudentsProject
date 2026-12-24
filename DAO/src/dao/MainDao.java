package dao;

import model.*;
import java.time.*;

/** בדיקת שכבת ה-DAO עם אוספים. */
public class MainDao {
    public static void main(String[] args) throws DaoException {
        CourseDAO courses = CourseDAOList.getInstance();
        StudentDAO students = StudentDAOList.getInstance();

        Course java = new Course(1, "Java", DayOfWeek.SUNDAY, LocalTime.of(9, 0),
                LocalTime.of(12, 0), LocalDate.now(), 60, 1500);
        courses.add(java);

        Student s = new Student.Builder().id(1).name("David").address("Jerusalem")
                .credentials("david1", "1234").birthDate(LocalDate.of(2005, 3, 15)).build();
        s.addCourse(java);
        s.addGrade(java, 95);
        students.add(s);

        System.out.println(courses.getAll());
        System.out.println(students.findByLogin("david1", "1234").isPresent());
        s.setAddress("Bnei Brak");
        students.update(s);
        System.out.println(students.getAll());
        students.delete(1);
        System.out.println(students.isExistById(1));
        try {
            students.delete(1);
        } catch (DaoException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
