package ui;

import model.*;
import repository.*;
import service.*;
import java.io.IOException;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {
    private final Scanner scanner;
    private final Repository<Person> people;
    private final Repository<AccessCard> cards;
    private final Repository<Door> doors;
    private final List<AccessLog> logs;
    private final FileStorage storage;
    private final AccessService access;
    private final ReportService reports;

    public ConsoleMenu(Scanner scanner, Repository<Person> people, Repository<AccessCard> cards,
                       Repository<Door> doors, List<AccessLog> logs, FileStorage storage, AccessService access) {
        this.scanner = scanner;
        this.people = people;
        this.cards = cards;
        this.doors = doors;
        this.logs = logs;
        this.storage = storage;
        this.access = access;
        this.reports = new ReportService(logs);
    }

    public void run() {
        while (true) {
            printMenu();
            try {
                if (!scanner.hasNextLine()) { save(); return; }
                switch (number("Choice: ")) {
                    case 1: register(); save(); break;
                    case 2: showPeople(); break;
                    case 3: issueCard(); save(); break;
                    case 4: printItems(cards.findAll()); break;
                    case 5: changePermission(); save(); break;
                    case 6: changeStatus(); save(); break;
                    case 7: printItems(doors.findAll()); break;
                    case 8: attempt(); save(); break;
                    case 9: showLogs(); break;
                    case 10: printItems(reports.deniedAttempts()); break;
                    case 11: statistics(); break;
                    case 0: save(); System.out.println("Goodbye."); return;
                    default: System.out.println("Unknown menu option.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Input error: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("Save failed: " + e.getMessage() + ". Data is still in memory; retry before exiting.");
                if (!scanner.hasNextLine()) return;
            } catch (java.util.NoSuchElementException e) {
                System.out.println("Input ended.");
                try { save(); } catch (IOException error) { System.out.println("Save failed: " + error.getMessage()); }
                return;
            }
        }
    }

    private void printMenu() {
        System.out.println("\n=== BUILDING ACCESS CONTROL ===");
        System.out.println("1. Register person\n2. View people\n3. Issue card\n4. View cards\n5. Change zone permission\n6. Block / unblock card\n7. View doors\n8. Attempt access\n9. Access logs\n10. Security alerts\n11. Reports\n0. Save and exit");
    }

    private String input(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int number(String prompt) {
        try { return Integer.parseInt(input(prompt)); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Enter a whole number."); }
    }

    private void register() {
        int id = number("Person ID: ");
        String name = input("Name: ");
        int role = number("Role (1 Employee, 2 Visitor, 3 Guard): ");
        Person person;
        switch (role) {
            case 1: person = new Employee(id, name); break;
            case 2: person = new Visitor(id, name); break;
            case 3: person = new Guard(id, name); break;
            default: throw new IllegalArgumentException("Unknown role.");
        }
        people.add(id, person);
        System.out.println("Person registered.");
    }

    private void showPeople() {
        List<Person> list = people.findAll();
        Collections.sort(list);
        printItems(list);
    }

    private void issueCard() {
        int id = number("New card ID: ");
        Person owner = people.find(number("Owner ID: "));
        if (owner == null) throw new IllegalArgumentException("Person not found.");
        cards.add(id, new AccessCard(id, owner, true, owner.defaultZones()));
        System.out.println("Card issued: " + cards.find(id));
    }

    private AccessCard selectCard() {
        AccessCard card = cards.find(number("Card ID: "));
        if (card == null) throw new IllegalArgumentException("Card not found.");
        return card;
    }

    private void changePermission() {
        AccessCard card = selectCard();
        for (Zone zone : Zone.values()) System.out.println((zone.ordinal() + 1) + ". " + zone);
        int index = number("Zone number: ") - 1;
        if (index < 0 || index >= Zone.values().length) throw new IllegalArgumentException("Unknown zone.");
        Zone zone = Zone.values()[index];
        int action = number("1 Grant, 2 Revoke: ");
        if (action == 1) card.grant(zone);
        else if (action == 2) card.revoke(zone);
        else throw new IllegalArgumentException("Unknown action.");
        System.out.println("Permissions updated.");
    }

    private void changeStatus() {
        AccessCard card = selectCard();
        int action = number("1 Block, 2 Unblock: ");
        if (action != 1 && action != 2) throw new IllegalArgumentException("Unknown action.");
        card.setActive(action == 2);
        System.out.println("Card status updated.");
    }

    private void attempt() {
        int cardId = number("Card ID: ");
        int doorId = number("Door ID: ");
        AccessLog result = access.attempt(cardId, doorId);
        System.out.println((result.isGranted() ? "ACCESS GRANTED: " : "ACCESS DENIED: ") + result.getReason());
    }

    private void showLogs() {
        List<AccessLog> sorted = new java.util.ArrayList<>(logs);
        sorted.sort(Comparator.comparing(AccessLog::getTime).reversed());
        printItems(sorted);
    }

    private void statistics() {
        int choice = number("1 Person history, 2 Successful entries by zone: ");
        if (choice == 1) {
            int id = number("Person ID: ");
            if (people.find(id) == null) throw new IllegalArgumentException("Person not found.");
            printItems(reports.personHistory(id));
        } else if (choice == 2) {
            var counts = reports.successfulByZone();
            for (Zone zone : Zone.values()) System.out.println(zone + ": " + counts.getOrDefault(zone, 0L));
        } else throw new IllegalArgumentException("Unknown report.");
    }

    private void printItems(List<?> items) {
        if (items.isEmpty()) System.out.println("No records.");
        for (Object item : items) System.out.println(item);
    }

    private void save() throws IOException { storage.save(people, cards, doors, logs); }
}
