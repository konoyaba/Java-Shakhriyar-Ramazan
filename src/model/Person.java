package model;

import java.util.Set;

public abstract class Person implements Comparable<Person> {
    private final int id;
    private final String name;

    protected Person(int id, String name) {
        if (id <= 0 || name == null || name.isBlank() || name.contains("|") || name.contains("\n") || name.contains("\r")) {
            throw new IllegalArgumentException("Invalid person ID or name.");
        }
        this.id = id;
        this.name = name.trim();
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public abstract String getRole();
    public abstract Set<Zone> defaultZones();

    @Override
    public int compareTo(Person other) {
        int result = name.compareToIgnoreCase(other.name);
        return result == 0 ? Integer.compare(id, other.id) : result;
    }

    @Override
    public String toString() { return id + " | " + name + " | " + getRole(); }
}
