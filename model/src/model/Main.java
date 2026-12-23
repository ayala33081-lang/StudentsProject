package model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** בדיקת מחלקות המודל. */
public class Main {
    public static void main(String[] args) {
        Course java = new Course(1, "Java", DayOfWeek.SUNDAY, LocalTime.of(9, 0),
                LocalTime.of(12, 0), LocalDate.now(), 60, 1500);
        Course sql = new Course(2, "SQL", DayOfWeek.TUESDAY, LocalTime.of(10, 0),
                LocalTime.of(12, 0), LocalDate.now(), 40, 900);

        Student david = new Student.Builder()
                .id(2).name("David").address("Jerusalem")
                .credentials("david1", "1234")
                .birthDate(LocalDate.of(2005, 3, 15))
                .build();
        Student moshe = new Student.Builder()
                .id(1).name("Moshe").address("Bnei Brak")
                .credentials("moshe1", "abcd")
                .birthDate(LocalDate.of(2004, 7, 1))
                .build();

        david.addCourse(java);
        david.addCourse(sql);
        System.out.println("Added twice? " + david.addCourse(java));
        david.addGrade(java, 90);
        david.addGrade(java, 100);
        System.out.println("Average: " + david.getAverage(java));
        System.out.println("Age: " + david.getAge());

        List<Student> students = new ArrayList<>();
        students.add(david);
        students.add(moshe);
        Collections.sort(students);
        students.forEach(System.out::println);
        System.out.println(java);

        try {
            david.addGrade(java, 120);
        } catch (InvalidDataException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
