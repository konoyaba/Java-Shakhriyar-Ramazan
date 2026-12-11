package ui;

import model.*;
import repository.*;
import service.*;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Repository<Person> people = new MemoryRepository<>();
        Repository<AccessCard> cards = new MemoryRepository<>();
        Repository<Door> doors = new MemoryRepository<>();
        List<AccessLog> logs = new ArrayList<>();
        FileStorage storage = new FileStorage(Path.of(args.length == 0 ? "data/building.txt" : args[0]));
        try {
            if (!storage.load(people, cards, doors, logs)) {
                seedDemo(people, cards, doors);
                storage.save(people, cards, doors, logs);
                System.out.println("Demo data created.");
            }
        } catch (IOException e) {
            System.out.println("Cannot initialize data: " + e.getMessage());
            System.out.println("Check the data file. Existing data was not overwritten.");
            return;
        }
        AccessService access = new AccessService(cards, doors);
        access.addListener(new LogListener(logs));
        access.addListener(new GuardAlertListener());
        try (Scanner scanner = new Scanner(System.in)) {
            new ConsoleMenu(scanner, people, cards, doors, logs, storage, access).run();
        }
    }

    private static void seedDemo(Repository<Person> people, Repository<AccessCard> cards, Repository<Door> doors) {
        people.add(1, new Employee(1, "Alex Smith"));
        people.add(2, new Visitor(2, "Dana Lee"));
        people.add(3, new Guard(3, "Sam Brown"));
        for (Person person : people.findAll()) {
            int id = 1000 + person.getId();
            cards.add(id, new AccessCard(id, person, true, person.defaultZones()));
        }
        for (Zone zone : Zone.values()) {
            int id = zone.ordinal() + 1;
            doors.add(id, new Door(id, zone));
        }
    }
}
