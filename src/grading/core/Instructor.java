package grading.core;
import grading.exceptions.StudentNotFoundException;
import grading.exceptions.CourseNotFoundException;
import grading.exceptions.InstructorNotFoundException;
import grading.exceptions.InvalidMarkException;
import grading.exceptions.EnrollmentException;
import java.util.ArrayList;

public class Instructor extends Person {
    private AcademicTitle title;
    private String department;
    private ArrayList<String> coursesTaught;

    public Instructor(String id, String name, String email, String phone, AcademicTitle title, String department) {
        super(id, name, email, phone);
        if (title == null) throw new IllegalArgumentException("Academic title is required.");
        this.title = title;
        this.department = Person.required(department, "Department");
        this.coursesTaught = new ArrayList<>();
    }

    @Override
    public Role getRole() { return Role.INSTRUCTOR; }

    public AcademicTitle getTitle() {
        return title;
    }

    public void setTitle(AcademicTitle title) {
        if (title == null) throw new IllegalArgumentException("Academic title is required.");
        this.title = title;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = Person.required(department, "Department");
    }

    public ArrayList<String> getCoursesTaught() {
        return new ArrayList<>(coursesTaught);
    }

    void addCourse(String code) {
        if (code != null && !coursesTaught.contains(code)) {
            coursesTaught.add(code);
        }
    }

    void removeCourse(String code) {
        coursesTaught.remove(code);
    }

    public boolean teachesCourse(String courseCode) {
        return courseCode != null && coursesTaught.contains(Person.normalizeId(courseCode));
    }

    // ---------- Instructor Teaching & Grading Operations ----------
    public boolean teachesCourse(GradingSystem system, String courseCode) {
        return system.isInstructorOf(getId(), courseCode);
    }

    public ArrayList<Course> getAssignedCourses(GradingSystem system) throws InstructorNotFoundException {
        return system.getCoursesOfInstructor(getId());
    }

    public ArrayList<Student> getStudentsInCourse(GradingSystem system, String courseCode)
            throws CourseNotFoundException {
        requireTeaching(system, courseCode);
        return system.getStudentsInCourse(courseCode);
    }

    public void setCourseGrade(GradingSystem system, String studentId, String courseCode, double mark)
            throws StudentNotFoundException, CourseNotFoundException, InvalidMarkException, EnrollmentException {
        if (!teachesCourse(system, courseCode)) throw new EnrollmentException("You do not teach " + courseCode + ".");
        system.recordMark(studentId, courseCode, mark);
    }

    public void recordAssessmentMark(GradingSystem system, String studentId, String courseCode,
                                     String assessmentName, double mark)
            throws StudentNotFoundException, CourseNotFoundException, InvalidMarkException, EnrollmentException {
        if (!teachesCourse(system, courseCode)) throw new EnrollmentException("You do not teach " + courseCode + ".");
        system.recordMark(studentId, courseCode, assessmentName, mark);
    }

    public CourseStatistics getCourseStatistics(GradingSystem system, String courseCode)
            throws CourseNotFoundException {
        requireTeaching(system, courseCode);
        return system.getCourseStatistics(courseCode);
    }

    public ArrayList<Student> getTopStudents(GradingSystem system, String courseCode, int n)
            throws CourseNotFoundException {
        requireTeaching(system, courseCode);
        return system.getTopStudents(courseCode, n);
    }

    private void requireTeaching(GradingSystem system, String courseCode) {
        if (!teachesCourse(system, courseCode))
            throw new IllegalArgumentException("You do not teach " + courseCode + ".");
    }

    @Override
    public String toString() {
        return super.toString() + " | Title: " + title + " | Department: " + department;
    }
}
