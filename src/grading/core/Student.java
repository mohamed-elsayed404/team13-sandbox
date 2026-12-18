package grading.core;
import grading.exceptions.StudentNotFoundException;
import grading.exceptions.CourseNotFoundException;
import grading.exceptions.EnrollmentException;
import java.util.ArrayList;

public class Student extends Person {
    public static final int MAX_REGISTERED_COURSES = 7;
    public static final int MIN_COURSES_FOR_WITHDRAWAL = 5;
    public static final int MAX_WITHDRAWALS = 1;

    private ArrayList<String> registeredCourses;
    private ArrayList<String> withdrawnCourses;
    private int withdrawalCount;

    public Student(String id, String name, String email, String phone) {
        super(id, name, email, phone);
        this.registeredCourses = new ArrayList<>();
        this.withdrawnCourses = new ArrayList<>();
        this.withdrawalCount = 0;
    }

    @Override
    public Role getRole() { return Role.STUDENT; }

    public ArrayList<String> getRegisteredCourses() { return new ArrayList<>(registeredCourses); }

    void addCourse(String code) {
        if (!registeredCourses.contains(code)) registeredCourses.add(code);
        withdrawnCourses.remove(code);
    }

    void removeCourse(String code) { registeredCourses.remove(code); }

    void withdrawCourse(String code) {
        removeCourse(code);
        if (!withdrawnCourses.contains(code)) {
            withdrawnCourses.add(code);
            withdrawalCount++;
        }
    }

    // Restore a saved count without forgetting withdrawals already loaded.
    void setWithdrawalCount(int count) {
        if (count < 0 || count > MAX_WITHDRAWALS)
            throw new IllegalArgumentException("Invalid withdrawal count.");
        withdrawalCount = Math.max(withdrawalCount, count);
    }

    void forgetDeletedCourse(String code) {
        removeCourse(code);
        if (withdrawnCourses.remove(code) && withdrawalCount > 0) withdrawalCount--;
    }
    public boolean hasWithdrawn(String code) { return withdrawnCourses.contains(Person.normalizeId(code)); }
    public ArrayList<String> getWithdrawnCourses() { return new ArrayList<>(withdrawnCourses); }
    public int getWithdrawalCount() { return withdrawalCount; }
    public boolean isRegisteredIn(String code) { return registeredCourses.contains(Person.normalizeId(code)); }

    public boolean canRegisterMoreCourses() {
        return registeredCourses.size() < MAX_REGISTERED_COURSES;
    }

    public boolean canWithdrawMoreCourses() {
        return registeredCourses.size() >= MIN_COURSES_FOR_WITHDRAWAL && withdrawalCount < MAX_WITHDRAWALS;
    }

    // ---------- Student Academic Operations ----------
    public void registerCourse(GradingSystem system, String courseCode)
            throws StudentNotFoundException, CourseNotFoundException, EnrollmentException {
        system.enrollStudent(getId(), courseCode);
    }

    public void withdrawFromCourse(GradingSystem system, String courseCode)
            throws StudentNotFoundException, CourseNotFoundException, EnrollmentException {
        system.withdrawStudent(getId(), courseCode);
    }

    public double getCourseGrade(GradingSystem system, String courseCode)
            throws StudentNotFoundException, CourseNotFoundException, EnrollmentException {
        return system.getCourseGrade(getId(), courseCode);
    }

    public double getTotalGrades(GradingSystem system) throws StudentNotFoundException {
        return system.getTotalGrades(getId());
    }

    public double getAverageGrade(GradingSystem system) throws StudentNotFoundException {
        return system.getAverageGrade(getId());
    }

    public double getGPA(GradingSystem system) throws StudentNotFoundException {
        return system.getGPA(getId());
    }

    public ArrayList<Course> getCourses(GradingSystem system) throws StudentNotFoundException {
        return system.getStudentCourses(getId());
    }

    public ArrayList<Enrollment> getEnrollments(GradingSystem system) throws StudentNotFoundException {
        return system.getStudentEnrollments(getId());
    }

    public String getTranscript(GradingSystem system) throws StudentNotFoundException {
        return system.getStudentTranscript(getId());
    }
}
