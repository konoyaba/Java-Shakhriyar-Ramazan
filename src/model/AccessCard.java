package model;

import java.util.EnumSet;
import java.util.Set;

public class AccessCard {
    private final int id;
    private final Person owner;
    private boolean active;
    private final Set<Zone> zones = EnumSet.noneOf(Zone.class);

    public AccessCard(int id, Person owner, boolean active, Set<Zone> zones) {
        if (id <= 0 || owner == null || zones == null) {
            throw new IllegalArgumentException("Invalid card data.");
        }
        this.id = id;
        this.owner = owner;
        this.active = active;
        this.zones.addAll(zones);
    }

    public int getId() { return id; }
    public Person getOwner() { return owner; }
    public boolean isActive() { return active; }
    public Set<Zone> getZones() { return Set.copyOf(zones); }
    public void setActive(boolean active) { this.active = active; }
    public void grant(Zone zone) { zones.add(zone); }
    public void revoke(Zone zone) { zones.remove(zone); }
    public boolean allows(Zone zone) { return zones.contains(zone); }

    @Override
    public String toString() {
        return id + " | " + owner.getName() + " | " + (active ? "ACTIVE" : "BLOCKED") + " | " + zones;
    }
}
