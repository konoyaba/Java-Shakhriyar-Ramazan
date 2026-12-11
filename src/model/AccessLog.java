package model;

import java.time.LocalDateTime;

public class AccessLog {
    private final LocalDateTime time;
    private final int cardId;
    private final int personId;
    private final int doorId;
    private final Zone zone;
    private final boolean granted;
    private final String reason;

    public AccessLog(LocalDateTime time, int cardId, int personId, int doorId, Zone zone, boolean granted, String reason) {
        this.time = time;
        this.cardId = cardId;
        this.personId = personId;
        this.doorId = doorId;
        this.zone = zone;
        this.granted = granted;
        this.reason = reason;
    }

    public LocalDateTime getTime() { return time; }
    public int getCardId() { return cardId; }
    public int getPersonId() { return personId; }
    public int getDoorId() { return doorId; }
    public Zone getZone() { return zone; }
    public boolean isGranted() { return granted; }
    public String getReason() { return reason; }

    @Override
    public String toString() {
        return time + " | card=" + cardId + " | person=" + (personId == 0 ? "unknown" : personId)
                + " | door=" + doorId + " | " + (zone == null ? "UNKNOWN_ZONE" : zone)
                + " | " + (granted ? "GRANTED" : "DENIED") + " | " + reason;
    }
}
