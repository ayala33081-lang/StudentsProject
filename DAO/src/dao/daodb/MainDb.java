package dao.daodb;

import dao.*;
import model.*;
import java.time.*;

/** בדיקה מול מסד הנתונים. יש להריץ קודם את schema.sql. */
public class MainDb {
    public static void main(String[] args) throws DaoException {
        CourseDAO courses = CourseDAODB.getInstance();
        StudentDAO students = StudentDAODB.getInstance();

        Course java = new Course(1, "Java", DayOfWeek.SUNDAY, LocalTime.of(9, 0),
                LocalTime.of(12, 0), LocalDate.now(), 60, 1500);
        Student s = new Student.Builder().id(1).name("David").address("Jerusalem")
                .credentials("david1", "1234").birthDate(LocalDate.of(2005, 3, 15)).build();
        s.addCourse(java);
        s.addGrade(java, 95);

        // מאפשר להריץ את הבדיקה שוב ושוב
        if (students.isExistById(1)) students.delete(1);
        if (courses.isExistById(1)) courses.delete(1);

        courses.add(java);
        students.add(s);
        s.setAddress("Bnei Brak");
        students.update(s);
        System.out.println(courses.getAll());
        System.out.println(students.findByLogin("david1", "1234"));
        ConnectionPool.getInstance().closeAll();
    }
}
