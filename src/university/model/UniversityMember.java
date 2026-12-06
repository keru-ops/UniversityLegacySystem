package university.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/**
 * Shared state and behaviour for every person in the system.
 * Subclasses only supply what is genuinely different (fees, limits, labels).
 */
public abstract class UniversityMember implements UniversityEntityOperations {

    private final String id;
    private final String fullName;
    private final List<Enrollment> enrollments = new ArrayList<Enrollment>();
    private double totalPaid = 0.0;
    private double balance = 0.0;
    private boolean cleared = false;

    protected UniversityMember(String id, String fullName) {
        this.id = requireText(id, "ID");
        this.fullName = requireText(fullName, "Full name");
    }

    // ------------------------------------------------------------------
    // Hooks that subclasses implement
    // ------------------------------------------------------------------

    /** Short label for listings, e.g. "UNDERGRAD". */
    protected abstract String roleTag();

    /** Text in parentheses in the listing, e.g. the program or thesis topic. */
    protected abstract String summaryDetail();

    /** Heading of the printed record, e.g. "OFFICIAL RECORD". */
    protected abstract String recordTitle();

    /** Body lines of the printed record. */
    protected abstract List<String> recordLines();

    /** Gross amount owed before any payments are subtracted. */
    protected abstract double computeCharges();

    /** @return an error message if enrolling is not allowed, otherwise null */
    protected String validateEnrollment(int units) {
        return null;
    }

    /** @return the reason clearance is on hold, or null if clear */
    protected String holdReason() {
        return balance <= 0 ? null : fullName + " still owes " + money(balance);
    }

    protected String describeEnrollment(Enrollment e) {
        return e.toString();
    }

    // ------------------------------------------------------------------
    // Accessors
    // ------------------------------------------------------------------

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public double getBalance() {
        return balance;
    }

    public boolean isCleared() {
        return cleared;
    }

    public int getTotalUnits() {
        int total = 0;
        for (Enrollment e : enrollments) {
            total += e.getUnits();
        }
        return total;
    }

    public List<Enrollment> getEnrollments() {
        return Collections.unmodifiableList(enrollments);
    }

    public String describe() {
        return "[" + roleTag() + "] " + id + " - " + fullName + " (" + summaryDetail() + ")";
    }

    // ------------------------------------------------------------------
    // UniversityEntityOperations (common behaviour)
    // ------------------------------------------------------------------

    @Override
    public void enrollCourse(String courseCode, int units) {
        if (!isValidCode(courseCode)) {
            System.out.println("[ERROR] Course code must not be empty.");
            return;
        }
        if (units <= 0) {
            System.out.println("[ERROR] Units must be greater than zero.");
            return;
        }
        String problem = validateEnrollment(units);
        if (problem != null) {
            System.out.println("[ERROR] " + problem);
            return;
        }
        addEnrollment(new Enrollment(courseCode, units));
        System.out.println("[ENROLL] Added " + courseCode.trim() + " to " + fullName);
    }

    @Override
    public void dropCourse(String courseCode) {
        if (isValidCode(courseCode)) {
            Iterator<Enrollment> it = enrollments.iterator();
            while (it.hasNext()) {
                if (it.next().matches(courseCode)) {
                    it.remove();
                    System.out.println("[DROP] Dropped " + courseCode.trim() + " for " + fullName);
                    return;
                }
            }
        }
        System.out.println("[WARN] Course not found.");
    }

    /** Recomputes the balance: charges minus everything already paid. */
    @Override
    public double calculateTuitionOrStipend() {
        balance = computeCharges() - totalPaid;
        return balance;
    }

    @Override
    public void processPayment(double amount) {
        if (amount <= 0) {
            System.out.println("[ERROR] Invalid payment amount.");
            return;
        }
        totalPaid += amount;
        balance -= amount;
        System.out.println("[BILLING] Payment of " + money(amount)
                + " received. Remaining balance: " + money(balance));
    }

    @Override
    public void issueTranscriptOrRecord() {
        System.out.println("=== " + recordTitle() + ": " + fullName + " [" + id + "] ===");
        for (String line : recordLines()) {
            System.out.println(line);
        }
    }

    @Override
    public void approveClearance() {
        String hold = holdReason();
        cleared = (hold == null);
        if (cleared) {
            System.out.println("[CLEARANCE] " + fullName + " is CLEARED.");
        } else {
            System.out.println("[CLEARANCE] HOLD: " + hold);
        }
    }

    // ------------------------------------------------------------------
    // Helpers for subclasses
    // ------------------------------------------------------------------

    protected void addEnrollment(Enrollment e) {
        enrollments.add(e);
    }

    protected List<String> courseDescriptions() {
        List<String> result = new ArrayList<String>();
        for (Enrollment e : enrollments) {
            result.add(describeEnrollment(e));
        }
        return result;
    }

    protected int enrollmentCount() {
        return enrollments.size();
    }

    protected static boolean isValidCode(String code) {
        return code != null && !code.trim().isEmpty();
    }

    protected static String requireText(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " must not be empty.");
        }
        return value.trim();
    }

    protected static double requireRate(double rate) {
        if (rate < 0 || rate > 1) {
            throw new IllegalArgumentException("Rate must be between 0 and 1 (e.g., 0.20 for 20%).");
        }
        return rate;
    }

    protected static double requireNonNegative(double value, String label) {
        if (value < 0) {
            throw new IllegalArgumentException(label + " must not be negative.");
        }
        return value;
    }

    public static String money(double amount) {
        return String.format(Locale.US, "PHP %,.2f", amount);
    }

    protected static String percent(double rate) {
        return String.format(Locale.US, "%.1f%%", rate * 100);
    }
}
