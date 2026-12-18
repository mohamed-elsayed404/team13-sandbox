package grading.core;
public class Assessment implements Gradable {
    private String name;
    private AssessmentType type;
    private double maxScore;
    private double weight;
    public Assessment(String name, AssessmentType type, double maxScore, double weight) {
        this.name = Person.required(name, "Assessment name");
        if (type == null) throw new IllegalArgumentException("Assessment type is required.");
        if (!Double.isFinite(maxScore) || maxScore <= 0)
            throw new IllegalArgumentException("Maximum mark must be a positive finite number.");
        if (!Double.isFinite(weight) || weight <= 0 || weight > 100)
            throw new IllegalArgumentException("Assessment weight must be greater than 0 and at most 100.");
        this.type = type;
        this.maxScore = maxScore;
        this.weight = weight;
    }
    @Override
    public double getMaxScore() { return maxScore; }
    @Override
    public double getWeight() { return weight; }
    public String getName() { return name; }
    public AssessmentType getType() { return type; }
    @Override
    public String toString() {
        return name + " (" + type + ", max " + maxScore + ", weight " + weight + ")";
    }
}
