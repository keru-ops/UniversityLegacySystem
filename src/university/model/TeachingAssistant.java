package university.model;

import java.util.Arrays;
import java.util.List;

/**
 * Teaching assistant who may also enroll in courses. Tuition is offset by the monthly stipend; a "grant" is a stipend raise.
 */
public class TeachingAssistant extends UniversityMember implements EditableAttribute {

    private static final double RATE_PER_UNIT = 2800.0;
    private static final double LAB_AND_LIBRARY_FEE = 6000.0;

    private final String assignedCourse;
    private double monthlyStipend = 18000.0;

    public TeachingAssistant(String id, String fullName, String assignedCourse) {
        super(id, fullName);
        this.assignedCourse = requireText(assignedCourse, "Assigned course");
    }

    public double getMonthlyStipend() {
        return monthlyStipend;
    }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] Teaching Assistant " + getFullName()
                + " assigned to assist " + assignedCourse);
    }

    @Override
    public String grantPrompt() {
        return "Enter stipend increase rate (e.g., 0.10 for 10%): ";
    }

    /** For a TA the "grant" is a payroll raise, expressed as a rate. */
    @Override
    public void applyScholarshipOrGrant(double raiseRate) {
        monthlyStipend += monthlyStipend * requireNonNegative(raiseRate, "Raise rate");
        System.out.println("[PAYROLL] Increased TA stipend to " + money(monthlyStipend));
    }

    @Override
    protected double computeCharges() {
        double grossTuition = getTotalUnits() * RATE_PER_UNIT + LAB_AND_LIBRARY_FEE;
        return grossTuition - monthlyStipend;
    }

    @Override
    public String attributePrompt() { return "New Monthly Stipend: "; }

    @Override
    public void updateAttribute(String newValue) {
        double value = Double.parseDouble(newValue.trim());   // NumberFormatException is an IllegalArgumentException
        monthlyStipend = requireNonNegative(value, "Stipend");
    }

    @Override
    protected String roleTag() { return "TA"; }

    @Override
    protected String summaryDetail() { return "Assisting: " + assignedCourse; }

    @Override
    protected String recordTitle() { return "TA RECORD"; }

    @Override
    protected List<String> recordLines() {
        return Arrays.asList(
                "Assisting: " + assignedCourse,
                "Enrolled: " + courseDescriptions() + " | Net Ledger: " + money(getBalance()));
    }
}
