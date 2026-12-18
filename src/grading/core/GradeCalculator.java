package grading.core;
import grading.exceptions.InvalidMarkException;
import java.util.Map;
/**
 * Holds all grade rules: mark validation, final score calculation and
 * letter grade classification. It has only static methods and keeps no state.
 */
public final class GradeCalculator {
    // Grade limits
    public static final double MIN_GRADE = 0.0;
    public static final double MAX_GRADE = 100.0;
    // A displayed score strictly above 50 passes.
    public static final double PASS_MARK = 50.0;
    private GradeCalculator() { }   // utility class: no objects

    // Validation (Checks the part of the rule that needs no course)
    // Used by the full mark validation below.
    public static void validateMark(double mark) throws InvalidMarkException {
        if (!Double.isFinite(mark) || mark < 0) {
            throw new InvalidMarkException("Invalid mark " + mark + ": it must be finite and cannot be below 0.");
        }
    }

    // Full rule: 0 <= mark <= maxScore.
    public static void validateMark(double mark, double maxScore) throws InvalidMarkException {
        validateMark(mark);
        if (!Double.isFinite(maxScore) || maxScore <= 0 || mark > maxScore) {
            throw new InvalidMarkException(
                    "Invalid mark " + mark + ": it cannot exceed the maximum score " + maxScore + ".");
        }
    }

    /**
     * Full validation against a real course: the assessment must exist and
     * 0 <= mark <= its maxScore.
     */
    public static void validateMark(Course course, String assessmentName, double mark)
            throws InvalidMarkException {
        if (course == null) {
            throw new InvalidMarkException("Cannot validate the mark: course is null.");
        }
        Assessment a = (assessmentName == null) ? null : course.getAssessment(assessmentName);
        if (a == null) {
            throw new InvalidMarkException("Assessment '" + assessmentName
                    + "' does not exist in course " + course.getCode() + ".");
        }
        validateMark(mark, a.getMaxScore());
    }

    // Overall grade must be between 0 and 100 (inclusive).
    public static void validateOverallGrade(double grade) throws InvalidMarkException {
        if (!Double.isFinite(grade) || grade < MIN_GRADE || grade > MAX_GRADE) {
            throw new InvalidMarkException(
                    "Invalid overall grade " + grade + ": it must be between 0 and 100.");
        }
    }

    // Final score
    public static double calculateFinalScore(Course course, Map<String, Double> marks, Double overallGrade) {
        if (overallGrade != null) {
            return overallGrade;
        }
        if (course == null) {
            return 0.0;
        }
        double total = 0.0;
        for (Assessment a : course.getAssessments()) {
            Gradable component = a;
            Double mark = null;
            if (marks != null) {
                for (String name : marks.keySet()) {
                    if (name != null && name.trim().equalsIgnoreCase(a.getName())) {
                        mark = marks.get(name);
                        break;
                    }
                }
            }
            double m = (mark == null) ? 0.0 : mark;
            total += (m / component.getMaxScore()) * component.getWeight();
        }
        return total;
    }

    // Use the same two-decimal rounding as the console display.
    private static double roundedScore(double score) {
        return Double.parseDouble(String.format(java.util.Locale.US, "%.2f", score));
    }

    public static boolean isPassing(double score) {
        return roundedScore(score) >= PASS_MARK;
    }

    // GPA points use the existing letter grade thresholds.
    public static double calculateGradePoints(double score) {
        switch (calculateLetterGrade(score)) {
            case "A": return 4.0;
            case "B": return 3.0;
            case "C": return 2.0;
            case "D": return 1.0;
            default: return 0.0;
        }
    }

    // Letter grade
    // A: 89 or more , B: 76-88 , C: 67-75 , D: above 50 to below 67, F: 50 or below.
    public static String calculateLetterGrade(double score) {
        double rounded = roundedScore(score);
        if (rounded >= 89) return "A";
        if (rounded >= 76) return "B";
        if (rounded >= 67) return "C";
        if (isPassing(score)) return "D";
        return "F";
    }
}
