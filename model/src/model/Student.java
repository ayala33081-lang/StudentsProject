package model;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** תלמיד. נוצר רק בעזרת ה-Builder. */
public class Student implements Comparable<Student> {
    private final long id;
    private String name;
    private String address;
    private Credentials credentials;
    private final LocalDate birthDate;
    /** קורס -> רשימת ציונים. המפתח מונע כפילות של קורסים. */
    private final HashMap<Course, ArrayList<Integer>> courses = new HashMap<>();

    private Student(Builder builder) {
        if (builder.id <= 0) throw new InvalidDataException("Student id must be positive");
        if (builder.birthDate == null || builder.birthDate.isAfter(LocalDate.now()))
            throw new InvalidDataException("Invalid birth date");
        if (builder.credentials == null) throw new InvalidDataException("Credentials are missing");
        id = builder.id;
        birthDate = builder.birthDate;
        credentials = builder.credentials;
        setName(builder.name);
        setAddress(builder.address);
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public Credentials getCredentials() { return credentials; }
    public LocalDate getBirthDate() { return birthDate; }

    public int getAge() {
        return Period.between(birthDate, LocalDate.now()).getYears();
    }

    /** מחזירה תצוגה לקריאה בלבד של הקורסים והציונים. */
    public Map<Course, List<Integer>> getCourses() {
        Map<Course, List<Integer>> copy = new HashMap<>();
        courses.forEach((course, grades) -> copy.put(course, Collections.unmodifiableList(grades)));
        return Collections.unmodifiableMap(copy);
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty())
            throw new InvalidDataException("Student name is empty");
        this.name = name.trim();
    }

    public void setAddress(String address) {
        if (address == null || address.trim().isEmpty())
            throw new InvalidDataException("Address is empty");
        this.address = address.trim();
    }

    public void setCredentials(Credentials credentials) {
        if (credentials == null) throw new InvalidDataException("Credentials are missing");
        this.credentials = credentials;
    }

    /** מוסיפה קורס. מחזירה false אם הקורס כבר קיים. */
    public boolean addCourse(Course course) {
        if (course == null) throw new InvalidDataException("Course is missing");
        return courses.putIfAbsent(course, new ArrayList<>()) == null;
    }

    public boolean removeCourse(Course course) {
        return courses.remove(course) != null;
    }

    public void addGrade(Course course, int grade) {
        if (grade < 0 || grade > 100) throw new InvalidDataException("Grade must be 0-100");
        ArrayList<Integer> grades = courses.get(course);
        if (grades == null) throw new InvalidDataException("Student is not registered to this course");
        grades.add(grade);
    }

    public double getAverage(Course course) {
        List<Integer> grades = courses.getOrDefault(course, new ArrayList<>());
        return grades.stream().mapToInt(Integer::intValue).average().orElse(0);
    }

    @Override
    public int compareTo(Student other) {
        return Long.compare(id, other.id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        return o instanceof Student && id == ((Student) o).id;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Student{id=").append(id)
          .append(", name='").append(name).append('\'')
          .append(", address='").append(address).append('\'')
          .append(", birthDate=").append(birthDate)
          .append(", ").append(credentials)
          .append(", courses=[");
        courses.keySet().stream().sorted().forEach(c ->
                sb.append(c.getName()).append(courses.get(c)).append(' '));
        return sb.append("]}").toString();
    }

    /** תבנית Builder, ממומשת כמחלקה פנימית סטטית. */
    public static class Builder {
        private long id;
        private String name;
        private String address;
        private Credentials credentials;
        private LocalDate birthDate;

        public Builder id(long id) { this.id = id; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder address(String address) { this.address = address; return this; }
        public Builder credentials(String username, String password) {
            this.credentials = new Credentials(username, password);
            return this;
        }
        public Builder birthDate(LocalDate birthDate) { this.birthDate = birthDate; return this; }

        public Student build() { return new Student(this); }
    }
}
