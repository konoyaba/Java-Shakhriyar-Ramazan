package model;

import java.util.EnumSet;
import java.util.Set;

public class Visitor extends Person {
    public Visitor(int id, String name) { super(id, name); }

    @Override
    public String getRole() { return "Visitor"; }

    @Override
    public Set<Zone> defaultZones() {
        return EnumSet.of(Zone.ENTRANCE, Zone.MEETING_ROOM);
    }
}
