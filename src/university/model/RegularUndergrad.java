package university.model;

import java.util.Arrays;
import java.util.List;

/**
 * Regular undergraduate student: max 24 units, PHP 1,500 per unit plus a PHP 4,500 miscellaneous fee, optional percentage discount.
 */
public class RegularUndergrad extends UniversityMember {

    private static final int MAX_UNITS = 24;
    private static final double RATE_PER_UNIT = 1500.0;
    private static final double MISC_FEE = 4500.0;

    private final String program;
    private double discountRate = 0.0;

    public RegularUndergrad(String id, String fullName, String program) {
        super(id, fullName);
        this.program = requireText(program, "Program");
    }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] Undergrad " + getFullName() + " (" + getId()
                + ") registered under " + program);
    }

    @Override
    public void applyScholarshipOrGrant(double rate) {
        discountRate = requireRate(rate);
        System.out.println("[GRANT] Applied " + percent(rate) + " discount to " + getFullName());
    }

    @Override
    protected double computeCharges() {
        double gross = getTotalUnits() * RATE_PER_UNIT + MISC_FEE;
        return gross - gross * discountRate;
    }

    @Override
    protected String validateEnrollment(int units) {
        if (getTotalUnits() + units > MAX_UNITS) {
            return "Max unit load (" + MAX_UNITS + ") exceeded for " + getFullName();
        }
        return null;
    }

    @Override
    protected String roleTag() { return "UNDERGRAD"; }

    @Override
    protected String summaryDetail() { return program; }

    @Override
    protected String recordTitle() { return "OFFICIAL RECORD"; }

    @Override
    protected List<String> recordLines() {
        return Arrays.asList(
                "Program: " + program + " | Units: " + getTotalUnits(),
                "Courses: " + courseDescriptions(),
                "Current Balance: " + money(getBalance()));
    }
}
