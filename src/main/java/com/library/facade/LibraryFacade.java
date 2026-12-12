package com.library.facade;

import com.library.builder.ReportBuilder;
import com.library.decorator.RareBookFeeDecorator;
import com.library.factory.Member;
import com.library.factory.MemberFactory;
import com.library.observer.LibraryEventManager;
import com.library.state.BookContext;
import com.library.strategy.FeeCalculationStrategy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LibraryFacade {
    private final Map<String, BookContext> catalog = new HashMap<>();
    private final Map<String, Member> members = new HashMap<>();
    private final Map<String, String> roomBookings = new HashMap<>();
    private final LibraryEventManager eventManager = new LibraryEventManager();

    public LibraryFacade() {
        eventManager.subscribe(new LibraryEventManager.EmailNotificationListener());
        eventManager.subscribe(new LibraryEventManager.SmsNotificationListener());
    }

    public void addBook(String isbn, String title, String author, String category) {
        catalog.put(isbn, new BookContext(isbn, title, author, category));
    }

    public void registerMember(String type, String id, String name, String contact, String channel) {
        members.put(id, MemberFactory.createMember(type, id, name, contact, channel));
    }

    public void addStudyRoom(String roomId) {
        roomBookings.putIfAbsent(roomId, null);
    }

    public String borrowBook(String memberId, String isbn) {
        Member m = requireMember(memberId);
        BookContext b = requireBook(isbn);
        b.borrow(m);
        eventManager.notifyAll(m, "Borrowed book: " + b.getTitle());
        return "SUCCESS: Borrowed " + b.getTitle();
    }

    public double returnBook(String isbn, int daysKept) {
        BookContext b = requireBook(isbn);
        Member m = b.getBorrower();
        if (m == null) {
            throw new IllegalStateException("Book is not currently borrowed");
        }
        FeeCalculationStrategy strategy = m.getFeeStrategy();
        if ("RARE".equalsIgnoreCase(b.getCategory())) {
            strategy = new RareBookFeeDecorator(strategy);
        }
        double fee = strategy.calculateFee(daysKept);
        b.returnBook();
        eventManager.notifyAll(m, "Returned " + b.getTitle() + " | Fee: $" + String.format("%.2f", fee));
        return fee;
    }

    public String bookStudyRoom(String memberId, String roomId, String slot) {
        Member m = requireMember(memberId);
        if (!roomBookings.containsKey(roomId)) throw new IllegalArgumentException("Room not found");
        if (!m.canBookStudyRoom()) throw new IllegalStateException("Member type cannot book study rooms");
        if (roomBookings.get(roomId) != null) throw new IllegalStateException("Room already booked");

        roomBookings.put(roomId, m.getId() + "@" + slot);
        eventManager.notifyAll(m, "Booked room " + roomId + " for " + slot);
        return "SUCCESS: Room " + roomId + " booked for " + slot;
    }

    public String generateReport(String format) {
        return new ReportBuilder()
                .withTitle("CAMPUS LIBRARY INVENTORY")
                .withFormat(format)
                .addBooks(new ArrayList<>(catalog.values()))
                .build();
    }

    public BookContext getBook(String isbn) { return catalog.get(isbn); }
    public List<String> getNotificationAuditLog() { return eventManager.getAuditLog(); }

    private Member requireMember(String id) {
        Member m = members.get(id);
        if (m == null) throw new IllegalArgumentException("Member not found: " + id);
        return m;
    }

    private BookContext requireBook(String isbn) {
        BookContext b = catalog.get(isbn);
        if (b == null) throw new IllegalArgumentException("Book not found: " + isbn);
        return b;
    }
}

