package university.model;

import java.util.Arrays;
import java.util.List;

/**
 * Exchange student: fixed admin fee plus foreign-student surcharge (discountable through a partner MOU). Enrollment requires an ACTIVE visa.
 */
public class InternationalExchangeStudent extends UniversityMember implements EditableAttribute {

    private static final String VISA_ACTIVE = "ACTIVE";
    private static final String VISA_EXPIRED = "EXPIRED";
    private static final double ADMIN_FEE = 5000.0;
    private static final double FOREIGN_SURCHARGE = 7500.0;

    private final String homeUniversity;
    private String visaStatus;
    private double discountRate = 0.0;    // partner MOU discount on the surcharge

    public InternationalExchangeStudent(String id, String fullName,
                                        String homeUniversity, String visaStatus) {
        super(id, fullName);
        this.homeUniversity = requireText(homeUniversity, "Home university");
        this.visaStatus = normalizeVisa(visaStatus);
    }

    private static String normalizeVisa(String status) {
        String s = requireText(status, "Visa status").toUpperCase();
        if (!s.equals(VISA_ACTIVE) && !s.equals(VISA_EXPIRED)) {
            throw new IllegalArgumentException("Visa status must be ACTIVE or EXPIRED.");
        }
        return s;
    }

    private boolean isVisaActive() {
        return VISA_ACTIVE.equals(visaStatus);
    }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] Exchange Student " + getFullName() + " from "
                + homeUniversity + " (Visa: " + visaStatus + ")");
    }

    @Override
    public String grantPrompt() {
        return "Enter partner MOU discount rate on surcharge (e.g., 0.20 for 20%): ";
    }

    @Override
    public void applyScholarshipOrGrant(double rate) {
        discountRate = requireRate(rate);
        System.out.println("[GRANT] Applied partner MOU discount of " + percent(rate)
                + " to surcharge.");
    }

    @Override
    protected double computeCharges() {
        return ADMIN_FEE + FOREIGN_SURCHARGE * (1 - discountRate);
    }

    @Override
    protected String validateEnrollment(int units) {
        return isVisaActive() ? null : "Cannot enroll. Visa is not ACTIVE.";
    }

    @Override
    protected String holdReason() {
        return (getBalance() <= 0 && isVisaActive()) ? null : "Check balance or visa status.";
    }

    @Override
    public String attributePrompt() { return "New Visa Status (ACTIVE/EXPIRED): "; }

    @Override
    public void updateAttribute(String newValue) {
        visaStatus = normalizeVisa(newValue);
    }

    @Override
    protected String roleTag() { return "EXCHANGE"; }

    @Override
    protected String summaryDetail() { return homeUniversity; }

    @Override
    protected String recordTitle() { return "EXCHANGE RECORD"; }

    @Override
    protected List<String> recordLines() {
        return Arrays.asList(
                "From: " + homeUniversity + " | Visa: " + visaStatus,
                "Courses: " + courseDescriptions(),
                "Due: " + money(getBalance()));
    }
}
