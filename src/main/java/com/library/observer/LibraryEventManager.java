package com.library.observer;

import com.library.factory.Member;
import java.util.ArrayList;
import java.util.List;

public class LibraryEventManager {
    public interface LibraryEventListener {
        void onEvent(Member member, String message);
    }

    private final List<LibraryEventListener> listeners = new ArrayList<>();
    private final List<String> auditLog = new ArrayList<>();

    public void subscribe(LibraryEventListener listener) {
        listeners.add(listener);
    }

    public void notifyAll(Member member, String message) {
        for (LibraryEventListener listener : listeners) {
            listener.onEvent(member, message);
        }
        auditLog.add(member.getName() + ": " + message);
    }

    public List<String> getAuditLog() {
        return auditLog;
    }

    public static class EmailNotificationListener implements LibraryEventListener {
        @Override
        public void onEvent(Member member, String message) {
            if ("EMAIL".equalsIgnoreCase(member.getPreferredChannel())) {
                System.out.println("[EMAIL -> " + member.getContact() + "] " + message);
            }
        }
    }

    public static class SmsNotificationListener implements LibraryEventListener {
        @Override
        public void onEvent(Member member, String message) {
            if ("SMS".equalsIgnoreCase(member.getPreferredChannel())) {
                System.out.println("[SMS -> " + member.getContact() + "] " + message);
            }
        }
    }
}

