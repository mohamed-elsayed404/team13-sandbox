package grading.core;
import grading.exceptions.InvalidMarkException;
import java.time.LocalDate;
import java.util.HashMap;

// Grade rules are delegated to GradeCalculator.

public class Enrollment {
    private String studentId;
    private String courseCode;
    private HashMap<String, Double> marks;   // assessment name -> mark
    private Double overallGrade;             // null if not set directly
    private LocalDate enrollDate;

    // Creates an enrollment dated today with no marks.
    public Enrollment(String studentId, String courseCode) {
        if (studentId == null || studentId.trim().isEmpty()
                || courseCode == null || courseCode.trim().isEmpty()) {
            throw new IllegalArgumentException("studentId and courseCode must not be empty.");
        }
        this.studentId = Person.normalizeId(studentId);
        this.courseCode = Person.normalizeId(courseCode);
        this.marks = new HashMap<>();
        this.overallGrade = null;
        this.enrollDate = LocalDate.now();
    }

    /**
     * Stores the mark of one assessment.
     * Validates against the actual course before storing a canonical assessment name.
     */
    void setMark(Course course, String assessmentName, double mark) throws InvalidMarkException {
        checkCourse(course);
        GradeCalculator.validateMark(course, assessmentName, mark);
        marks.put(course.getAssessment(assessmentName).getName(), mark);
        overallGrade = null;
    }

    // Stores the direct course grade (0 to 100); throws InvalidMarkException otherwise.
    void setOverallGrade(double grade) throws InvalidMarkException {
        GradeCalculator.validateOverallGrade(grade);
        this.overallGrade = grade;
    }

    // Mark of one assessment, or null if none is recorded.
    public Double getMark(String assessmentName) {
        if (assessmentName == null) return null;
        Double mark = marks.get(assessmentName.trim());
        if (mark != null) return mark;
        for (String name : marks.keySet())
            if (name.equalsIgnoreCase(assessmentName.trim())) return marks.get(name);
        return null;
    }

    // A direct grade or a mark for every assessment is required.
    public boolean isGraded(Course course) {
        checkCourse(course);
        if (overallGrade != null) return true;
        if (!course.hasAssessments()) return false;
        for (Assessment assessment : course.getAssessments())
            if (getMark(assessment.getName()) == null) return false;
        return true;
    }

    private void checkCourse(Course course) {
        if (course == null || !belongsToCourse(course.getCode()))
            throw new IllegalArgumentException("Course does not match the enrollment.");
    }

    // OverallGrade if set, otherwise the sum of mark / maxScore x weight (missing = 0).
    public double getFinalScore(Course course) {
        checkCourse(course);
        return GradeCalculator.calculateFinalScore(course, marks, overallGrade);
    }

    // Letter grade (A to F) of the final score.
    public String getLetterGrade(Course course) {
        return GradeCalculator.calculateLetterGrade(getFinalScore(course));
    }

    public boolean matches(String studentId, String courseCode) {
        return belongsToStudent(studentId) && belongsToCourse(courseCode);
    }

    public boolean belongsToStudent(String studentId) {
        return this.studentId.equals(Person.normalizeId(studentId));
    }

    public boolean belongsToCourse(String courseCode) {
        return this.courseCode.equals(Person.normalizeId(courseCode));
    }

    public String getStudentId() { return studentId; }
    public String getCourseCode() { return courseCode; }
    public LocalDate getEnrollDate() { return enrollDate; }
    public void setEnrollDate(LocalDate date) { if (date != null) enrollDate = date; }
    public Double getOverallGrade() { return overallGrade; }
    public HashMap<String, Double> getMarks() { return new HashMap<>(marks); }
}
