package university.model;

import java.util.Arrays;
import java.util.List;

/**
 * External auditor who sits in on courses for no credit. Billed a flat fee per audited course and receives a campus pass instead of an exam clearance.
 */
public class ExternalAuditor extends UniversityMember {

    private static final double FEE_PER_COURSE = 2000.0;

    private final String organization;
    private double discountRate = 0.0;

    public ExternalAuditor(String id, String fullName, String organization) {
        super(id, fullName);
        this.organization = requireText(organization, "Organization");
    }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] External Auditor " + getFullName() + " from " + organization);
    }

    /** Auditors sit in on courses for no credit, so units are ignored. */
    @Override
    public void enrollCourse(String courseCode, int units) {
        if (!isValidCode(courseCode)) {
            System.out.println("[ERROR] Course code must not be empty.");
            return;
        }
        addEnrollment(new Enrollment(courseCode, 0));
        System.out.println("[AUDIT] Added " + courseCode.trim() + " to audit list.");
    }

    @Override
    public void applyScholarshipOrGrant(double rate) {
        discountRate = requireRate(rate);
        System.out.println("[BILLING] Corporate partner discount of " + percent(rate) + " applied.");
    }

    @Override
    protected double computeCharges() {
        double gross = enrollmentCount() * FEE_PER_COURSE;
        return gross - gross * discountRate;
    }

    @Override
    protected String describeEnrollment(Enrollment e) {
        return e.getCourseCode() + " [AUDIT]";
    }

    /** Auditors get a campus pass rather than an exam clearance. */
    @Override
    public void approveClearance() {
        System.out.println("[CLEARANCE] Library/Campus pass "
                + (getBalance() <= 0 ? "ACTIVE" : "SUSPENDED"));
    }

    @Override
    protected String roleTag() { return "AUDITOR"; }

    @Override
    protected String summaryDetail() { return organization; }

    @Override
    protected String recordTitle() { return "CERTIFICATE OF ATTENDANCE (NO CREDIT)"; }

    @Override
    protected List<String> recordLines() {
        return Arrays.asList("Audited Courses: " + courseDescriptions());
    }
}
