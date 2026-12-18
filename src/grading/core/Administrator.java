package grading.core;
import grading.exceptions.StudentNotFoundException;
import grading.exceptions.CourseNotFoundException;
import grading.exceptions.InstructorNotFoundException;
import grading.exceptions.EnrollmentException;
import java.io.IOException;
import java.util.ArrayList;

public class Administrator extends Person {
    public Administrator(String id, String name, String email, String phone) {
        super(id, name, email, phone);
    }

    @Override
    public Role getRole() { return Role.ADMIN; }

    // ---------- Course Administration ----------
    public void addCourse(GradingSystem system, Course course) {
        system.addCourse(course);
    }

    public void editCourse(GradingSystem system, String code, String title) throws CourseNotFoundException {
        system.editCourse(code, title);
    }

    public void deleteCourse(GradingSystem system, String code) throws CourseNotFoundException {
        system.deleteCourse(code);
    }

    public void assignInstructor(GradingSystem system, String instructorId, String courseCode)
            throws InstructorNotFoundException, CourseNotFoundException {
        system.assignInstructor(instructorId, courseCode);
    }

    public void addAssessment(GradingSystem system, String courseCode, Assessment assessment)
            throws CourseNotFoundException {
        system.addAssessment(courseCode, assessment);
    }

    public String getAllCoursesInfo(GradingSystem system) {
        return system.getAllCoursesInfo();
    }

    // ---------- Student & Instructor Administration ----------
    public void addStudent(GradingSystem system, Student student) {
        system.addStudent(student);
    }

    public void editStudent(GradingSystem system, String id, String name, String email, String phone)
            throws StudentNotFoundException {
        system.editStudent(id, name, email, phone);
    }

    public void addInstructor(GradingSystem system, Instructor instructor) {
        system.addInstructor(instructor);
    }

    public void editInstructor(GradingSystem system, String id, String name, String email, String phone,
                               AcademicTitle title, String department) throws InstructorNotFoundException {
        system.editInstructor(id, name, email, phone, title, department);
    }

    public void registerStudentInCourse(GradingSystem system, String studentId, String courseCode)
            throws StudentNotFoundException, CourseNotFoundException, EnrollmentException {
        system.enrollStudentByAdmin(studentId, courseCode);
    }

    // ---------- Reporting & System Data Management ----------
    public ArrayList<Student> getStudentsAtRisk(GradingSystem system) {
        return system.getStudentsAtRisk();
    }

    public ArrayList<Student> getStudentsSortedByName(GradingSystem system) {
        return system.getStudentsSortedByName();
    }

    public ArrayList<Student> getStudentsSortedByAverage(GradingSystem system) {
        return system.getStudentsSortedByAverage();
    }

    public ArrayList<Student> getAllStudents(GradingSystem system) {
        return system.getAllStudents();
    }

    public ArrayList<Instructor> getAllInstructors(GradingSystem system) {
        return system.getAllInstructors();
    }

    public ArrayList<Course> getAllCourses(GradingSystem system) {
        return system.getAllCourses();
    }

    public void saveData(GradingSystem system, String path) throws IOException {
        system.saveToFile(path);
    }

    public void loadData(GradingSystem system, String path) throws IOException {
        system.loadFromFile(path);
    }
}
