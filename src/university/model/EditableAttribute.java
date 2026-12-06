package university.model;

/**
 * Implemented by members that have one type-specific attribute an
 * administrator may update (thesis topic, visa status, stipend...).
 */
public interface EditableAttribute {

    /** Prompt shown to the administrator, e.g. "New Thesis Topic: ". */
    String attributePrompt();

    /** @throws IllegalArgumentException if the value is invalid */
    void updateAttribute(String newValue);
}
