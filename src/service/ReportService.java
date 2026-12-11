package service;

import model.AccessLog;
import model.Zone;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ReportService {
    private final List<AccessLog> logs;

    public ReportService(List<AccessLog> logs) { this.logs = logs; }

    public List<AccessLog> deniedAttempts() {
        return logs.stream().filter(log -> !log.isGranted())
                .sorted(Comparator.comparing(AccessLog::getTime).reversed()).collect(Collectors.toList());
    }

    public List<AccessLog> personHistory(int personId) {
        return logs.stream().filter(log -> log.getPersonId() == personId)
                .sorted(Comparator.comparing(AccessLog::getTime).reversed()).collect(Collectors.toList());
    }

    public Map<Zone, Long> successfulByZone() {
        return logs.stream().filter(AccessLog::isGranted).filter(log -> log.getZone() != null)
                .collect(Collectors.groupingBy(AccessLog::getZone, Collectors.counting()));
    }
}
