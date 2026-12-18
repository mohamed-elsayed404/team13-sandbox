package grading.core;
import java.time.LocalDate;
import java.util.ArrayList;

public class Course {
    private static final int DEFAULT_DEADLINE_DAYS = 30;
    private String code;
    private String title;
    private Instructor instructor;
    private ArrayList<Assessment> assessments;
    private LocalDate withdrawDeadline;

    // Constructor 1 (without explicit deadline - defaults to 30 days from today)
    public Course(String code, String title) {
        this(code, title, LocalDate.now().plusDays(DEFAULT_DEADLINE_DAYS));
    }

    // Constructor 2 (with explicit withdrawal deadline)
    public Course(String code, String title, LocalDate withdrawDeadline) {
        this.code = Person.normalizeId(Person.required(code, "Course code"));
        this.title = Person.required(title, "Course title");
        this.assessments = new ArrayList<>();
        this.withdrawDeadline = withdrawDeadline;
    }

    // Getters
    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public ArrayList<Assessment> getAssessments() {
        return new ArrayList<>(assessments);
    }

    public LocalDate getWithdrawDeadline() {
        return withdrawDeadline;
    }

    // Setters
    void setInstructor(Instructor instructor) {
        this.instructor = instructor;
    }

    public void setTitle(String title) {
        this.title = Person.required(title, "Course title");
    }

    public void setWithdrawDeadline(LocalDate withdrawDeadline) {
        this.withdrawDeadline = withdrawDeadline;
    }

    // Instructor & Course State Helpers
    public boolean hasInstructor() {
        return instructor != null;
    }

    public boolean isTaughtBy(String instructorId) {
        return instructor != null && instructor.getId().equals(Person.normalizeId(instructorId));
    }

    public boolean hasAssessments() {
        return !assessments.isEmpty();
    }

    // Assessment management
    public void addAssessment(Assessment assessment) {
        if (assessment == null) throw new IllegalArgumentException("Assessment is required.");
        if (assessment.getName() == null || assessment.getName().trim().isEmpty())
            throw new IllegalArgumentException("Assessment name is required.");
        if (getAssessment(assessment.getName()) != null)
            throw new IllegalArgumentException("Assessment already exists.");
        if (assessment.getWeight() <= 0 || assessment.getWeight() > 100)
            throw new IllegalArgumentException("Assessment weight must be between 0 and 100.");
        if (getTotalWeight() + assessment.getWeight() > 100.000001)
            throw new IllegalArgumentException("Assessment weights cannot exceed 100%.");
        assessments.add(assessment);
    }

    public Assessment getAssessment(String name) {
        for (Assessment a : assessments) {
            if (name != null && a.getName().equalsIgnoreCase(name.trim())) {
                return a;
            }
        }
        return null;
    }

    public double getTotalWeight() {
        double total = 0.0;
        for (Assessment a : assessments) {
            total += a.getWeight();
        }
        return total;
    }

    // Check if today is on or before the withdrawal deadline
    public boolean canWithdraw() {
        if (withdrawDeadline == null) {
            return true;
        }
        return !LocalDate.now().isAfter(withdrawDeadline);
    }

    public CourseStatistics calculateStatistics(ArrayList<Enrollment> enrollments) {
        return StatisticsManager.calculate(this, enrollments);
    }

    @Override
    public String toString() {
        String instructorName = (instructor != null) ? instructor.getName() : "Unassigned";
        return code + " - " + title + " (Instructor: " + instructorName + ")";
    }
}
