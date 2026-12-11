package service;

import model.AccessLog;

public interface AccessEventListener {
    void onAccess(AccessLog event);
}
