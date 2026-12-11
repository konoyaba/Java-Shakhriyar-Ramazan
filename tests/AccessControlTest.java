import model.*;
import repository.*;
import service.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.io.IOException;

public class AccessControlTest {
    private static int passed;

    private static void check(boolean condition, String name) {
        if (!condition) throw new AssertionError(name);
        passed++;
        System.out.println("PASS: " + name);
    }

    public static void main(String[] args) throws IOException {
        Repository<Person> people = new MemoryRepository<>();
        Repository<AccessCard> cards = new MemoryRepository<>();
        Repository<Door> doors = new MemoryRepository<>();
        List<AccessLog> logs = new ArrayList<>();
        Person employee = new Employee(1, "Alex");
        Person visitor = new Visitor(2, "Dana");
        Person guard = new Guard(3, "Sam");
        for (Person person : List.of(employee, visitor, guard)) {
            people.add(person.getId(), person);
            cards.add(100 + person.getId(), new AccessCard(100 + person.getId(), person, true, person.defaultZones()));
        }
        doors.add(1, new Door(1, Zone.OFFICE));
        doors.add(2, new Door(2, Zone.SERVER_ROOM));
        AccessService access = new AccessService(cards, doors);
        access.addListener(new LogListener(logs));
        List<AccessLog> alerts = new ArrayList<>();
        access.addListener(event -> { if (!event.isGranted()) alerts.add(event); });
        check(access.attempt(101, 1).isGranted(), "Employee enters office");
        check(!access.attempt(102, 2).isGranted(), "Visitor denied server room");
        check(access.attempt(103, 2).isGranted(), "Guard enters server room");
        cards.find(101).setActive(false);
        check(!access.attempt(101, 1).isGranted(), "Blocked card denied");
        check(!access.attempt(999, 1).isGranted(), "Unknown card denied");
        check(!access.attempt(103, 99).isGranted(), "Unknown door denied");
        cards.find(102).grant(Zone.OFFICE);
        check(access.attempt(102, 1).isGranted(), "Granted permission works");
        cards.find(102).revoke(Zone.OFFICE);
        check(!access.attempt(102, 1).isGranted(), "Revoked permission works");
        check(logs.size() == 8 && alerts.size() == 5, "All attempts logged; only denials alert");
        ReportService reports = new ReportService(logs);
        check(reports.deniedAttempts().size() == 5, "Denial report");
        check(reports.personHistory(2).size() == 3, "Person history");
        check(reports.successfulByZone().get(Zone.OFFICE) == 2L, "Zone report");
        Path file = Files.createTempDirectory("access-test").resolve("building.txt");
        FileStorage storage = new FileStorage(file);
        try {
            check(!storage.load(new MemoryRepository<>(), new MemoryRepository<>(), new MemoryRepository<>(), new ArrayList<>()), "Missing file handled");
            storage.save(people, cards, doors, logs);
            Repository<Person> p2 = new MemoryRepository<>();
            Repository<AccessCard> c2 = new MemoryRepository<>();
            Repository<Door> d2 = new MemoryRepository<>();
            List<AccessLog> l2 = new ArrayList<>();
            check(storage.load(p2, c2, d2, l2), "File reloaded");
            check(p2.find(3) instanceof Guard && !c2.find(101).isActive() && !c2.find(102).allows(Zone.OFFICE)
                    && d2.find(2).getZone() == Zone.SERVER_ROOM && l2.size() == 8, "Roles, cards, doors and logs preserved");
            Files.writeString(file, "broken file");
            boolean caught = false;
            try { storage.load(new MemoryRepository<>(), new MemoryRepository<>(), new MemoryRepository<>(), new ArrayList<>()); }
            catch (IOException e) { caught = true; }
            check(caught, "Corrupt data rejected");
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(file.getParent());
        }
        boolean duplicate = false;
        try { people.add(1, employee); } catch (IllegalArgumentException e) { duplicate = true; }
        check(duplicate, "Duplicate ID rejected");
        System.out.println("Passed " + passed + " checks.");
    }
}
