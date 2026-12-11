package service;

import model.AccessLog;
import java.util.List;

public class LogListener implements AccessEventListener {
    private final List<AccessLog> logs;

    public LogListener(List<AccessLog> logs) { this.logs = logs; }

    @Override
    public void onAccess(AccessLog event) { logs.add(event); }
}
