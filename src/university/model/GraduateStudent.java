package university.model;

import java.util.Arrays;
import java.util.List;

/**
 * Graduate student: max 12 units, PHP 2,800 per unit plus a PHP 6,000 lab/library fee, optional flat research grant.
 */
public class GraduateStudent extends UniversityMember implements EditableAttribute {

    private static final int MAX_UNITS = 12;
    private static final double RATE_PER_UNIT = 2800.0;
    private static final double LAB_AND_LIBRARY_FEE = 6000.0;

    private String thesisTopic;
    private double researchGrant = 0.0;   // flat PHP amount, not a rate

    public GraduateStudent(String id, String fullName, String thesisTopic) {
        super(id, fullName);
        this.thesisTopic = requireText(thesisTopic, "Thesis topic");
    }

    public String getThesisTopic() {
        return thesisTopic;
    }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] Grad Student " + getFullName() + " (" + getId()
                + ") | Thesis: " + thesisTopic);
    }

    @Override
    public String grantPrompt() {
        return "Enter flat research grant in PHP: ";
    }

    @Override
    public void applyScholarshipOrGrant(double flatAmount) {
        researchGrant = requireNonNegative(flatAmount, "Research grant");
        System.out.println("[GRANT] Applied research grant of " + money(flatAmount)
                + " to " + getFullName());
    }

    @Override
    protected double computeCharges() {
        double gross = getTotalUnits() * RATE_PER_UNIT + LAB_AND_LIBRARY_FEE;
        return Math.max(0, gross - researchGrant);
    }

    @Override
    protected String validateEnrollment(int units) {
        if (getTotalUnits() + units > MAX_UNITS) {
            return "Grad max unit load (" + MAX_UNITS + ") exceeded for " + getFullName();
        }
        return null;
    }

    @Override
    public String attributePrompt() { return "New Thesis Topic: "; }

    @Override
    public void updateAttribute(String newValue) {
        thesisTopic = requireText(newValue, "Thesis topic");
    }

    @Override
    protected String roleTag() { return "GRAD"; }

    @Override
    protected String summaryDetail() { return "Thesis: " + thesisTopic; }

    @Override
    protected String recordTitle() { return "GRADUATE RECORD"; }

    @Override
    protected List<String> recordLines() {
        return Arrays.asList(
                "Thesis: " + thesisTopic + " | Units: " + getTotalUnits(),
                "Courses: " + courseDescriptions(),
                "Current Balance: " + money(getBalance()));
    }
}
