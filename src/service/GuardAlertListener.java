package service;

import model.AccessLog;

public class GuardAlertListener implements AccessEventListener {
    @Override
    public void onAccess(AccessLog event) {
        if (!event.isGranted()) {
            System.out.println("[SECURITY ALERT] Card " + event.getCardId() + ", door " + event.getDoorId() + ": " + event.getReason());
        }
    }
}
