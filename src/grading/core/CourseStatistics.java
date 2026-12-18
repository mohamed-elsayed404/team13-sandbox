package grading.core;
import java.util.HashMap;
/*
 * Result object of getCourseStatistics().
 * It only HOLDS the numbers (it does not calculate them).
 * The calculation is done by StatisticsManager.java
 */
public class CourseStatistics {
    public static final java.util.List<String> GRADES = java.util.Collections.unmodifiableList(
            java.util.Arrays.asList("A", "B", "C", "D", "F"));
    private String courseCode;
    private double average;
    private double highest;
    private double lowest;
    private double passRate; // in percent, 0 to 100
    private HashMap<String, Integer> gradeDistribution;

    // Constructor: stores the values it receives.
    public CourseStatistics(String courseCode, double average, double highest,
                            double lowest, double passRate, HashMap<String, Integer> gradeDistribution) {
        this.courseCode = courseCode;
        this.average = average;
        this.highest = highest;
        this.lowest = lowest;
        this.passRate = passRate;
        if (gradeDistribution == null) {
            this.gradeDistribution = new HashMap<>();
        } else {
            this.gradeDistribution = new HashMap<>(gradeDistribution);
        }
    }

    // GETTERS
    public String getCourseCode() { return courseCode; }
    public double getAverage() { return average; }
    public double getHighest() { return highest; }
    public double getLowest() { return lowest; }
    public double getPassRate() { return passRate; }
    public HashMap<String, Integer> getGradeDistribution() {
        return new HashMap<>(gradeDistribution);   // a copy, for safety
    }

    // Count of one letter (0 if the letter is missing from the map)
    private int countOf(String grade) {
        Integer count = gradeDistribution.get(grade);
        if (count == null) {
            return 0;
        } else {
            return count;
        }
    }

    // Text histogram. One line per Grade, one '#' per student.
    public String getHistogram() {
        StringBuilder sb = new StringBuilder();
        sb.append("Grade distribution for ").append(courseCode).append(":\n");
        for (String grade : GRADES) {
            int count = countOf(grade);
            sb.append(grade).append(" | ");
            for (int i = 0; i < count; i++) {
                sb.append("#");
            }
            sb.append(" (").append(count).append(")\n");
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return String.format(java.util.Locale.US,
                "Course %s | Average: %.2f | Highest: %.2f | Lowest: %.2f | Pass rate: %.2f%% | "
                + "A=%d B=%d C=%d D=%d F=%d",
                courseCode, average, highest, lowest, passRate,
                countOf("A"), countOf("B"), countOf("C"), countOf("D"), countOf("F"));
    }
}
