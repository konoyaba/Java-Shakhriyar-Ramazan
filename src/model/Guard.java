package model;

import java.util.EnumSet;
import java.util.Set;

public class Guard extends Employee {
    public Guard(int id, String name) { super(id, name); }

    @Override
    public String getRole() { return "Guard"; }

    @Override
    public Set<Zone> defaultZones() { return EnumSet.allOf(Zone.class); }
}
