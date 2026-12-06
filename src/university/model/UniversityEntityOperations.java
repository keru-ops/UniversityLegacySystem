package university.model;

/**
 * Contract every person type in the university system must fulfil.
 */
public interface UniversityEntityOperations {

    void registerToSystem();

    void enrollCourse(String courseCode, int units);

    void dropCourse(String courseCode);

    double calculateTuitionOrStipend();

    void processPayment(double amount);

    void applyScholarshipOrGrant(double value);

    void issueTranscriptOrRecord();

    void approveClearance();

    /**
     * Text shown to the user when asking for the grant/discount value, because
     * the meaning of that value differs per person type (rate vs. flat amount).
     */
    default String grantPrompt() {
        return "Enter discount rate (e.g., 0.20 for 20%): ";
    }
}
