package university;

import java.util.Scanner;

import university.data.MemberRegistry;
import university.model.ExternalAuditor;
import university.model.GraduateStudent;
import university.model.InternationalExchangeStudent;
import university.model.RegularUndergrad;
import university.model.TeachingAssistant;
import university.ui.ConsoleMenu;

/**
 * Entry point: builds the sample data and starts the console menu.
 */
public class UniversityLegacySystem {

    public static void main(String[] args) {
        MemberRegistry registry = new MemberRegistry();
        loadSampleData(registry);

        try (Scanner scanner = new Scanner(System.in)) {
            new ConsoleMenu(registry, scanner).run();
        }
    }

    private static void loadSampleData(MemberRegistry registry) {
        registry.add(new RegularUndergrad("2026-001", "Maria Santos", "BS Information Technology"));
        registry.add(new GraduateStudent("2026-002", "Juan Dela Cruz", "AI in Distributed Systems"));
        registry.add(new InternationalExchangeStudent("2026-003", "Kenji Takahashi", "Tokyo Tech", "ACTIVE"));
        registry.add(new TeachingAssistant("2026-004", "Elena Reyes", "CS101 - Intro to Programming"));
        registry.add(new ExternalAuditor("2026-005", "Carlos Mendoza", "Department of Science and Tech"));
    }
}
