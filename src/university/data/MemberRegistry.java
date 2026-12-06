package university.data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import university.model.UniversityMember;

/**
 * In-memory "database" of everyone registered in the system.
 */
public class MemberRegistry {

    private final List<UniversityMember> members = new ArrayList<UniversityMember>();

    /** @return false if a record with the same ID already exists */
    public boolean add(UniversityMember member) {
        if (findById(member.getId()) != null) {
            return false;
        }
        members.add(member);
        return true;
    }

    public UniversityMember get(int index) {
        if (index < 0 || index >= members.size()) {
            return null;
        }
        return members.get(index);
    }

    public UniversityMember findById(String id) {
        for (UniversityMember m : members) {
            if (m.getId().equalsIgnoreCase(id.trim())) {
                return m;
            }
        }
        return null;
    }

    public int size() {
        return members.size();
    }

    public boolean isEmpty() {
        return members.isEmpty();
    }

    public List<UniversityMember> all() {
        return Collections.unmodifiableList(members);
    }
}
