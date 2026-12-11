package model;

import java.util.EnumSet;
import java.util.Set;

public class Employee extends Person {
    public Employee(int id, String name) { super(id, name); }

    @Override
    public String getRole() { return "Employee"; }

    @Override
    public Set<Zone> defaultZones() {
        return EnumSet.of(Zone.ENTRANCE, Zone.OFFICE, Zone.MEETING_ROOM);
    }
}
