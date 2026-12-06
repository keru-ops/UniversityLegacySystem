package university.ui;

import java.util.NoSuchElementException;
import java.util.Scanner;

import university.data.MemberRegistry;
import university.model.EditableAttribute;
import university.model.ExternalAuditor;
import university.model.GraduateStudent;
import university.model.InternationalExchangeStudent;
import university.model.RegularUndergrad;
import university.model.TeachingAssistant;
import university.model.UniversityMember;

/**
 * Text user interface. Contains no business rules: it only asks questions,
 * parses input safely and delegates to the member objects.
 */
public class ConsoleMenu {

    private final MemberRegistry registry;
    private final Scanner scanner;

    public ConsoleMenu(MemberRegistry registry, Scanner scanner) {
        this.registry = registry;
        this.scanner = scanner;
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            try {
                running = handle(ask("Select option: ").trim());
            } catch (NoSuchElementException endOfInput) {
                running = false;
            }
        }
        System.out.println("Shutting down University Legacy System...");
    }

    // ------------------------------------------------------------------
    // Menu
    // ------------------------------------------------------------------

    private void printMenu() {
        System.out.println("\n=======================================================");
        System.out.println("   UNIVERSITY ENROLLMENT & BILLING SYSTEM (LEGACY v1)  ");
        System.out.println("=======================================================");
        System.out.println("1. List All Registered Records");
        System.out.println("2. Register New Person");
        System.out.println("3. Enroll Course");
        System.out.println("4. Assess Tuition / Billing & Apply Grant");
        System.out.println("5. Process Payment");
        System.out.println("6. View Official Record & Check Clearance");
        System.out.println("7. Special Administrative Update");
        System.out.println("0. Exit System");
    }

    /** @return false when the user chose to exit */
    private boolean handle(String choice) {
        switch (choice) {
            case "1": listRecords();      break;
            case "2": registerNewPerson(); break;
            case "3": enrollCourse();     break;
            case "4": assessBilling();    break;
            case "5": processPayment();   break;
            case "6": viewRecord();       break;
            case "7": specialUpdate();    break;
            case "0": return false;
            default:  System.out.println("Invalid option.");
        }
        return true;
    }

    // ------------------------------------------------------------------
    // Menu actions
    // ------------------------------------------------------------------

    private void listRecords() {
        if (registry.isEmpty()) {
            System.out.println("[INFO] No records registered.");
            return;
        }
        for (int i = 0; i < registry.size(); i++) {
            System.out.println(i + ": " + registry.get(i).describe());
        }
    }

    private void registerNewPerson() {
        String type = ask("Type (1=Undergrad, 2=Grad, 3=Exchange, 4=TA, 5=Auditor): ").trim();
        if (type.length() != 1 || "12345".indexOf(type) < 0) {
            System.out.println("[ERROR] Unknown type.");
            return;
        }
        String id = ask("Enter ID: ");
        String name = ask("Enter Full Name: ");

        try {
            UniversityMember member = createMember(type, id, name);
            if (!registry.add(member)) {
                System.out.println("[ERROR] A record with ID " + id.trim() + " already exists.");
                return;
            }
            member.registerToSystem();
        } catch (IllegalArgumentException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    private UniversityMember createMember(String type, String id, String name) {
        switch (type) {
            case "1":
                return new RegularUndergrad(id, name, ask("Enter Degree Program: "));
            case "2":
                return new GraduateStudent(id, name, ask("Enter Thesis Topic: "));
            case "3":
                String uni = ask("Enter Home University: ");
                String visa = ask("Enter Visa Status (ACTIVE/EXPIRED): ");
                return new InternationalExchangeStudent(id, name, uni, visa);
            case "4":
                return new TeachingAssistant(id, name, ask("Enter Assigned Course to Assist: "));
            default:
                return new ExternalAuditor(id, name, ask("Enter External Organization: "));
        }
    }

    private void enrollCourse() {
        UniversityMember member = selectMember();
        if (member == null) return;

        String code = ask("Course Code (e.g., IT202): ");
        Integer units = readInt("Units: ");
        if (units == null) return;
        member.enrollCourse(code, units);
    }

    private void assessBilling() {
        UniversityMember member = selectMember();
        if (member == null) return;

        double initialDue = member.calculateTuitionOrStipend();
        System.out.println("[ASSESSMENT] Initial Computed Amount: " + UniversityMember.money(initialDue));

        if (!ask("Apply Grant/Discount? (y/n): ").trim().equalsIgnoreCase("y")) return;

        Double value = readDouble(member.grantPrompt());
        if (value == null) return;
        try {
            member.applyScholarshipOrGrant(value);
        } catch (IllegalArgumentException e) {
            System.out.println("[ERROR] " + e.getMessage());
            return;
        }
        System.out.println("[ASSESSMENT] Updated Amount: "
                + UniversityMember.money(member.calculateTuitionOrStipend()));
    }

    private void processPayment() {
        UniversityMember member = selectMember();
        if (member == null) return;

        Double amount = readDouble("Enter Payment Amount (PHP): ");
        if (amount == null) return;
        member.processPayment(amount);
    }

    private void viewRecord() {
        UniversityMember member = selectMember();
        if (member == null) return;

        member.issueTranscriptOrRecord();
        member.approveClearance();
    }

    private void specialUpdate() {
        UniversityMember member = selectMember();
        if (member == null) return;

        if (!(member instanceof EditableAttribute)) {
            System.out.println("[ERROR] " + member.getFullName()
                    + " has no special attribute to update.");
            return;
        }
        EditableAttribute editable = (EditableAttribute) member;
        String newValue = ask(editable.attributePrompt());
        try {
            editable.updateAttribute(newValue);
            System.out.println("Updated successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Input helpers
    // ------------------------------------------------------------------

    private UniversityMember selectMember() {
        if (registry.isEmpty()) {
            System.out.println("[ERROR] No records registered yet.");
            return null;
        }
        Integer index = readInt("Enter Record Index (0 to " + (registry.size() - 1) + "): ");
        if (index == null) return null;

        UniversityMember member = registry.get(index);
        if (member == null) {
            System.out.println("[ERROR] Invalid index.");
        }
        return member;
    }

    private String ask(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private Integer readInt(String prompt) {
        try {
            return Integer.valueOf(ask(prompt).trim());
        } catch (NumberFormatException e) {
            System.out.println("[ERROR] Please enter a whole number.");
            return null;
        }
    }

    private Double readDouble(String prompt) {
        try {
            return Double.valueOf(ask(prompt).trim());
        } catch (NumberFormatException e) {
            System.out.println("[ERROR] Please enter a valid number.");
            return null;
        }
    }
}
