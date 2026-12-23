package model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

/** קורס. שני קורסים שווים אם יש להם אותו קוד. */
public class Course implements Comparable<Course> {
    private final long id; // final כי הקוד משמש למפתח ב-HashMap
    private String name;
    private DayOfWeek day;
    private LocalTime startTime;
    private LocalTime endTime;
    private LocalDate startDate;
    private int sumHours;
    private double price;

    public Course(long id, String name, DayOfWeek day, LocalTime startTime,
                  LocalTime endTime, LocalDate startDate, int sumHours, double price) {
        if (id <= 0) throw new InvalidDataException("Course id must be positive");
        this.id = id;
        setName(name);
        setDay(day);
        setTimes(startTime, endTime);
        setStartDate(startDate);
        setSumHours(sumHours);
        setPrice(price);
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public DayOfWeek getDay() { return day; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public LocalDate getStartDate() { return startDate; }
    public int getSumHours() { return sumHours; }
    public double getPrice() { return price; }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty())
            throw new InvalidDataException("Course name is empty");
        this.name = name.trim();
    }

    public void setDay(DayOfWeek day) {
        if (day == null) throw new InvalidDataException("Day is missing");
        this.day = day;
    }

    public void setTimes(LocalTime start, LocalTime end) {
        if (start == null || end == null || !end.isAfter(start))
            throw new InvalidDataException("End time must be after start time");
        this.startTime = start;
        this.endTime = end;
    }

    public void setStartDate(LocalDate startDate) {
        if (startDate == null) throw new InvalidDataException("Start date is missing");
        this.startDate = startDate;
    }

    public void setSumHours(int sumHours) {
        if (sumHours <= 0) throw new InvalidDataException("Hours must be positive");
        this.sumHours = sumHours;
    }

    public void setPrice(double price) {
        if (price < 0) throw new InvalidDataException("Price cannot be negative");
        this.price = price;
    }

    @Override
    public int compareTo(Course other) {
        return Long.compare(id, other.id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        return o instanceof Course && id == ((Course) o).id;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }

    @Override
    public String toString() {
        return "Course{id=" + id + ", name='" + name + "', day=" + day
                + ", time=" + startTime + "-" + endTime + ", startDate=" + startDate
                + ", hours=" + sumHours + ", price=" + price + "}";
    }
}
