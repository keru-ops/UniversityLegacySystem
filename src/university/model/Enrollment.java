package university.model;

/**
 * One course a member is enrolled in. Keeping the units here (instead of
 * parsing them back out of a string) makes dropping a course accurate.
 */
public final class Enrollment {

    private final String courseCode;
    private final int units;

    public Enrollment(String courseCode, int units) {
        this.courseCode = courseCode.trim();
        this.units = units;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public int getUnits() {
        return units;
    }

    public boolean matches(String code) {
        return courseCode.equalsIgnoreCase(code.trim());
    }

    @Override
    public String toString() {
        return courseCode + " (" + units + "u)";
    }
}
