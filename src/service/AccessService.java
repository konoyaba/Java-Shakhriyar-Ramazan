package service;

import exception.AccessDeniedException;
import exception.InvalidCardException;
import model.*;
import repository.Repository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AccessService {
    private final Repository<AccessCard> cards;
    private final Repository<Door> doors;
    private final List<AccessEventListener> listeners = new ArrayList<>();

    public AccessService(Repository<AccessCard> cards, Repository<Door> doors) {
        this.cards = cards;
        this.doors = doors;
    }

    public void addListener(AccessEventListener listener) { listeners.add(listener); }

    private void validate(AccessCard card, Door door) throws InvalidCardException, AccessDeniedException {
        if (card == null) throw new InvalidCardException("Card not found");
        if (!card.isActive()) throw new InvalidCardException("Card is blocked");
        if (door == null) throw new AccessDeniedException("Door not found");
        if (!card.allows(door.getZone())) throw new AccessDeniedException("Insufficient zone permissions");
    }

    public AccessLog attempt(int cardId, int doorId) {
        AccessCard card = cards.find(cardId);
        Door door = doors.find(doorId);
        boolean granted = false;
        String reason;
        try {
            validate(card, door);
            granted = true;
            reason = "Door opened";
        } catch (InvalidCardException | AccessDeniedException e) {
            reason = e.getMessage();
        }
        AccessLog event = new AccessLog(LocalDateTime.now(), cardId, card == null ? 0 : card.getOwner().getId(),
                doorId, door == null ? null : door.getZone(), granted, reason);
        for (AccessEventListener listener : listeners) listener.onAccess(event);
        return event;
    }
}
