package repository;

import model.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class FileStorage {
    private final Path path;

    public FileStorage(Path path) { this.path = path; }

    public boolean load(Repository<Person> people, Repository<AccessCard> cards,
                        Repository<Door> doors, List<AccessLog> logs) throws IOException {
        if (Files.notExists(path)) return false;
        int lineNumber = 0;
        try {
            List<String> lines = Files.readAllLines(path);
            if (lines.isEmpty() || !lines.get(0).equals("ACCESS_CONTROL_V1")) {
                throw new IllegalArgumentException("Missing file header");
            }
            lineNumber = 1;
            for (String line : lines.subList(1, lines.size())) {
                lineNumber++;
                String[] p = line.split("\\|", -1);
                int expected = switch (p[0]) {
                    case "PERSON" -> 4;
                    case "DOOR" -> 3;
                    case "CARD" -> 5;
                    case "LOG" -> 8;
                    default -> 0;
                };
                if (p.length != expected) throw new IllegalArgumentException("Invalid record format");
                switch (p[0]) {
                    case "PERSON":
                        int id = Integer.parseInt(p[1]);
                        Person person;
                        switch (p[2]) {
                            case "Employee": person = new Employee(id, p[3]); break;
                            case "Visitor": person = new Visitor(id, p[3]); break;
                            case "Guard": person = new Guard(id, p[3]); break;
                            default: throw new IllegalArgumentException("Unknown role");
                        }
                        people.add(id, person);
                        break;
                    case "DOOR":
                        int doorId = Integer.parseInt(p[1]);
                        doors.add(doorId, new Door(doorId, Zone.valueOf(p[2])));
                        break;
                    case "CARD":
                        int cardId = Integer.parseInt(p[1]);
                        Set<Zone> zones = EnumSet.noneOf(Zone.class);
                        if (!p[4].isEmpty()) {
                            for (String zone : p[4].split(",")) zones.add(Zone.valueOf(zone));
                        }
                        cards.add(cardId, new AccessCard(cardId, people.find(Integer.parseInt(p[2])), parseBoolean(p[3]), zones));
                        break;
                    case "LOG":
                        logs.add(new AccessLog(LocalDateTime.parse(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]),
                                Integer.parseInt(p[4]), p[5].isEmpty() ? null : Zone.valueOf(p[5]), parseBoolean(p[6]), p[7]));
                        break;
                    default: throw new IllegalArgumentException("Unknown record type");
                }
            }
        } catch (RuntimeException e) {
            throw new IOException("Invalid data at line " + lineNumber + ": " + e.getMessage(), e);
        }
        return true;
    }

    private boolean parseBoolean(String value) {
        if (!value.equals("true") && !value.equals("false")) throw new IllegalArgumentException("Invalid boolean");
        return Boolean.parseBoolean(value);
    }

    public void save(Repository<Person> people, Repository<AccessCard> cards,
                     Repository<Door> doors, List<AccessLog> logs) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("ACCESS_CONTROL_V1");
        for (Person person : people.findAll()) {
            lines.add("PERSON|" + person.getId() + "|" + person.getRole() + "|" + person.getName());
        }
        for (Door door : doors.findAll()) lines.add("DOOR|" + door.getId() + "|" + door.getZone());
        for (AccessCard card : cards.findAll()) {
            String zones = card.getZones().stream().map(Zone::name).sorted().collect(Collectors.joining(","));
            lines.add("CARD|" + card.getId() + "|" + card.getOwner().getId() + "|" + card.isActive() + "|" + zones);
        }
        for (AccessLog log : logs) {
            lines.add("LOG|" + log.getTime() + "|" + log.getCardId() + "|" + log.getPersonId() + "|" + log.getDoorId()
                    + "|" + (log.getZone() == null ? "" : log.getZone()) + "|" + log.isGranted() + "|" + log.getReason());
        }
        Path parent = path.toAbsolutePath().getParent();
        Files.createDirectories(parent);
        Path temp = Files.createTempFile(parent, "access-", ".tmp");
        try {
            Files.write(temp, lines);
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
