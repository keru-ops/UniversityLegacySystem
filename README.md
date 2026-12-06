# University Enrollment & Billing System

A console application (Java) that manages enrollment, tuition billing,
payments and clearance for different kinds of people in a university:
undergraduates, graduate students, exchange students, teaching assistants
and external auditors.

This project is a refactoring of a "legacy" single-file program
(`UniversityLegacySystem.java`) into an object-oriented design.

## Requirements

- JDK 17 or newer (JDK, not only the JRE: it must include `javac`)
- Visual Studio Code with the **Extension Pack for Java**

## Project structure

```
UniversitySystem/
├── src/university/
│   ├── UniversityLegacySystem.java   Entry point (main) + sample data
│   ├── model/                        Business rules (no input/output code)
│   │   ├── UniversityEntityOperations.java   Interface every person type implements
│   │   ├── EditableAttribute.java            Interface for the "special update" feature
│   │   ├── Enrollment.java                   One enrolled course (code + units)
│   │   ├── UniversityMember.java             Abstract base class (shared logic)
│   │   ├── RegularUndergrad.java
│   │   ├── GraduateStudent.java
│   │   ├── InternationalExchangeStudent.java
│   │   ├── TeachingAssistant.java
│   │   └── ExternalAuditor.java
│   ├── data/
│   │   └── MemberRegistry.java       In-memory list of all records
│   └── ui/
│       └── ConsoleMenu.java          Text menu, input parsing and validation
├── docs/api/                         Generated Javadoc (open index.html)
├── .vscode/                          VS Code settings and run configuration
├── bin/                              Compiled classes (generated, not committed)
└── README.md
```

## How to run

### In VS Code
1. **File > Open Folder…** and choose the `UniversitySystem` folder (the one that contains `src`).
2. Wait for the Java extension to finish loading (bottom-right status).
3. Open `src/university/UniversityLegacySystem.java` and click **Run** above `main`,
   or press **F5** and pick *Run University System*.
4. Type the menu numbers in the **Terminal** panel.

### From a terminal
```bash
# compile
javac -d bin $(find src -name "*.java")        # Windows PowerShell: javac -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
# run
java -cp bin university.UniversityLegacySystem
```

## Using the program

| Option | What it does |
|-------:|--------------|
| 1 | List all registered records |
| 2 | Register a new person (undergrad, grad, exchange, TA, auditor) |
| 3 | Enroll a person in a course |
| 4 | Assess tuition and optionally apply a grant/discount |
| 5 | Record a payment |
| 6 | Print the official record and check clearance |
| 7 | Update the type-specific attribute (thesis topic, visa status, TA stipend) |
| 0 | Exit |

Records are chosen by their index number shown in option 1.

## Billing rules

| Type | Max units | Charges | "Grant" means |
|------|-----------|---------|---------------|
| Undergrad | 24 | PHP 1,500 per unit + PHP 4,500 misc fee | Percentage discount (e.g. `0.20`) |
| Graduate | 12 | PHP 2,800 per unit + PHP 6,000 lab/library fee | Flat research grant in PHP |
| Exchange | none (visa must be ACTIVE) | PHP 5,000 admin + PHP 7,500 surcharge | Percentage discount on the surcharge |
| Teaching Assistant | none | PHP 2,800 per unit + PHP 6,000 fee, minus monthly stipend (default PHP 18,000) | Percentage raise of the stipend |
| External Auditor | none | PHP 2,000 per audited course | Percentage discount |

Balance = charges − total payments. A member is cleared when the balance is zero
or less (exchange students also need an ACTIVE visa; auditors get a campus pass).

## Design overview

```mermaid
classDiagram
    class UniversityEntityOperations {
        <<interface>>
        +registerToSystem()
        +enrollCourse(code, units)
        +dropCourse(code)
        +calculateTuitionOrStipend() double
        +processPayment(amount)
        +applyScholarshipOrGrant(value)
        +issueTranscriptOrRecord()
        +approveClearance()
        +grantPrompt() String
    }
    class EditableAttribute {
        <<interface>>
        +attributePrompt() String
        +updateAttribute(value)
    }
    class UniversityMember {
        <<abstract>>
        -id
        -fullName
        -balance
        -totalPaid
        -enrollments
        #computeCharges()*
        #validateEnrollment(units)
        #holdReason()
    }
    class Enrollment
    class RegularUndergrad
    class GraduateStudent
    class InternationalExchangeStudent
    class TeachingAssistant
    class ExternalAuditor
    class MemberRegistry
    class ConsoleMenu

    UniversityEntityOperations <|.. UniversityMember
    UniversityMember <|-- RegularUndergrad
    UniversityMember <|-- GraduateStudent
    UniversityMember <|-- InternationalExchangeStudent
    UniversityMember <|-- TeachingAssistant
    UniversityMember <|-- ExternalAuditor
    EditableAttribute <|.. GraduateStudent
    EditableAttribute <|.. InternationalExchangeStudent
    EditableAttribute <|.. TeachingAssistant
    UniversityMember "1" o-- "*" Enrollment
    MemberRegistry "1" o-- "*" UniversityMember
    ConsoleMenu --> MemberRegistry
    ConsoleMenu --> UniversityMember
```

Key ideas:

- **Inheritance and the template method pattern.** `UniversityMember` implements everything
  common (enroll, drop, pay, clearance, printing a record). Subclasses override small hooks
  such as `computeCharges()` and `validateEnrollment()`.
- **Polymorphism instead of `if/else` on type.** The menu calls the same methods on every
  member; each class decides how to behave.
- **Encapsulation.** All fields are private; invalid values throw
  `IllegalArgumentException`, which the menu reports as `[ERROR]`.
- **Separation of concerns.** `model` has the rules, `data` stores records, `ui` handles the console.

## Changes from the legacy version

- Duplicated code merged into `UniversityMember`; public fields made private.
- Dropping a course subtracts its real units (was a hardcoded 3) and matches the exact course code.
- Payments are no longer erased when tuition is re-assessed.
- Exchange and auditor discounts are kept when tuition is re-assessed.
- Payment amounts must be greater than zero for every type.
- Duplicate IDs are rejected; visa status must be ACTIVE or EXPIRED.
- Invalid numeric input shows an error instead of crashing.

## Regenerating the Javadoc

```bash
javadoc -private -d docs/api -sourcepath src -subpackages university
```
Then open `docs/api/index.html` in a browser.
