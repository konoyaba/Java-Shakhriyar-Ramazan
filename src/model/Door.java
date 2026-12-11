package model;

public class Door {
    private final int id;
    private final Zone zone;

    public Door(int id, Zone zone) {
        if (id <= 0 || zone == null) throw new IllegalArgumentException("Invalid door.");
        this.id = id;
        this.zone = zone;
    }

    public int getId() { return id; }
    public Zone getZone() { return zone; }

    @Override
    public String toString() { return id + " | " + zone; }
}
